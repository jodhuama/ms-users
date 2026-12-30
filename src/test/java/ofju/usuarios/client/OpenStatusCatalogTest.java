package ofju.usuarios.client;

import ofju.usuarios.client.informationprofile.CatalogItemPage;
import ofju.usuarios.client.informationprofile.CatalogItemPage.CatalogItem;
import ofju.usuarios.client.informationprofile.CatalogItemPage.Pagination;
import ofju.usuarios.client.informationprofile.InformationProfileRestClient;
import ofju.usuarios.exception.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OpenStatusCatalogTest {

    private InformationProfileRestClient remote;
    private OpenStatusCatalog catalog;

    @BeforeEach
    void setUp() {
        remote = mock(InformationProfileRestClient.class);
        catalog = new OpenStatusCatalog();
        catalog.informationProfiles = remote;
        catalog.cacheTtl = Duration.ofMinutes(5);
    }

    private static CatalogItemPage page(long totalItems, CatalogItem... items) {
        return new CatalogItemPage(new Pagination(OpenStatusCatalog.MAX_ITEMS, 0, totalItems), List.of(items));
    }

    @Test
    void readsActiveCodesFromTheCatalogType() {
        when(remote.findCatalogItems(eq("ORDER_STATUS_OPEN"), anyBoolean(), anyInt(), anyInt()))
                .thenReturn(page(2, new CatalogItem("BORRADOR", true), new CatalogItem("EN_PROCESO", true)));

        assertEquals(List.of("BORRADOR", "EN_PROCESO"), catalog.openStatuses());
    }

    @Test
    void keepsOnlyActiveItemsFromASingleRequest() {
        when(remote.findCatalogItems(anyString(), anyBoolean(), anyInt(), eq(0)))
                .thenReturn(page(2, new CatalogItem("BORRADOR", true), new CatalogItem("INACTIVO", false),
                        new CatalogItem("EN_PROCESO", true)));

        assertEquals(List.of("BORRADOR", "EN_PROCESO"), catalog.openStatuses());
    }

    @Test
    void rejectsAnIncompleteCatalogInsteadOfTruncatingIt() {
        when(remote.findCatalogItems(anyString(), anyBoolean(), anyInt(), anyInt()))
                .thenReturn(new CatalogItemPage(new Pagination(1, 0, 3), List.of(new CatalogItem("BORRADOR", true))));

        assertThrows(ApiException.class, catalog::openStatuses);
    }

    @Test
    void cachesTheListUntilItExpires() {
        when(remote.findCatalogItems(anyString(), anyBoolean(), anyInt(), anyInt()))
                .thenReturn(page(1, new CatalogItem("BORRADOR", true)));

        catalog.openStatuses();
        catalog.openStatuses();

        verify(remote, times(1)).findCatalogItems(anyString(), anyBoolean(), anyInt(), anyInt());
    }

    @Test
    void failsWhenTheFirstLoadIsUnavailable() {
        when(remote.findCatalogItems(anyString(), anyBoolean(), anyInt(), anyInt()))
                .thenThrow(new jakarta.ws.rs.ProcessingException("sin conexión"));

        ApiException error = assertThrows(ApiException.class, catalog::openStatuses);
        assertEquals(504, error.status());
    }

    @Test
    void failsWhenTheCatalogHasNoActiveStatuses() {
        when(remote.findCatalogItems(anyString(), anyBoolean(), anyInt(), anyInt()))
                .thenReturn(page(0));

        assertThrows(ApiException.class, catalog::openStatuses);
    }

    @Test
    void keepsTheLastKnownListWhenAReloadFails() throws InterruptedException {
        catalog.cacheTtl = Duration.ZERO;
        when(remote.findCatalogItems(anyString(), anyBoolean(), anyInt(), anyInt()))
                .thenReturn(page(1, new CatalogItem("BORRADOR", true)))
                .thenThrow(new jakarta.ws.rs.ProcessingException("sin conexión"));

        assertEquals(List.of("BORRADOR"), catalog.openStatuses());
        assertEquals(List.of("BORRADOR"), catalog.openStatuses());
    }
}
