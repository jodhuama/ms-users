package ofju.usuarios.client;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import ofju.usuarios.client.processingorder.ProcessingOrderItem;
import ofju.usuarios.client.processingorder.ProcessingOrderPage;
import ofju.usuarios.client.processingorder.ProcessingOrderPage.Pagination;
import ofju.usuarios.client.processingorder.ProcessingOrderRestClient;
import ofju.usuarios.exception.ApiException;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OpenCasesClientTest {

    private static final List<String> OPEN = List.of("BORRADOR", "OBSERVADO", "EN_PROCESO", "EN_ATENCION", "CARTA_ENVIADA");

    private ProcessingOrderRestClient remote;
    private OpenStatusCatalog catalog;
    private OpenCasesClient client;

    @BeforeEach
    void setUp() {
        remote = mock(ProcessingOrderRestClient.class);
        catalog = mock(OpenStatusCatalog.class);
        when(catalog.openStatuses()).thenReturn(OPEN);
        client = new OpenCasesClient();
        client.processingOrders = remote;
        client.openStatuses = catalog;
    }

    private static ProcessingOrderPage page(int offset, long totalItems, ProcessingOrderItem... items) {
        return new ProcessingOrderPage(new Pagination(OpenCasesClient.PAGE_SIZE, offset, totalItems), List.of(items));
    }

    @Test
    void findOpenCasesReturnsOnlyTheUsersOpenOrdersAndNamesThoseWithoutCode() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt()))
                .thenReturn(page(0, 0));
        when(remote.findOrders(eq("EN_PROCESO"), eq("A1"), anyString(), anyInt(), eq(0)))
                .thenReturn(page(0, 1, new ProcessingOrderItem(7, "OJ-2026-000007", "A1")));
        when(remote.findOrders(eq("OBSERVADO"), eq("A1"), anyString(), anyInt(), eq(0)))
                .thenReturn(page(0, 1, new ProcessingOrderItem(8, null, "A1")));

        assertEquals(List.of(new OpenCase(8, "orden 8"), new OpenCase(7, "OJ-2026-000007")),
                client.findOpenCases("A1"));
        assertEquals(2, client.countOpenCasesOrZero("A1"));
    }

    @Test
    void requestsOnlyOpenStatusesSortedByReception() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt())).thenReturn(page(0, 0));

        client.findOpenCases("A1");

        for (String status : OPEN) {
            org.mockito.Mockito.verify(remote).findOrders(eq(status), eq("A1"), eq("receivedAt"), eq(50), eq(0));
        }
        org.mockito.Mockito.verify(remote, org.mockito.Mockito.never())
                .findOrders(eq("DESESTIMADO"), any(), anyString(), anyInt(), anyInt());
    }

    @Test
    void countByUserIgnoresUnassignedOrders() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt())).thenReturn(page(0, 0));
        when(remote.findOrders(eq("EN_PROCESO"), any(), anyString(), anyInt(), eq(0)))
                .thenReturn(page(0, 3, new ProcessingOrderItem(90, "C90", "A1"),
                        new ProcessingOrderItem(91, "C91", "A2"), new ProcessingOrderItem(92, "C92", null)));

        assertEquals(Map.of("A1", 1, "A2", 1), client.countOpenCasesByUserOrEmpty());
    }

    @Test
    void incompleteResultIsReportedInsteadOfCountingPartialData() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt())).thenReturn(page(0, 0));
        when(remote.findOrders(eq("EN_PROCESO"), any(), anyString(), anyInt(), eq(0)))
                .thenReturn(page(0, 60, new ProcessingOrderItem(90, "C90", "A1")));

        assertEquals(Map.of(), client.countOpenCasesByUserOrEmpty());
    }

    @Test
    void remoteErrorFailsTheLookupAndCountsFallBackExplicitly() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt()))
                .thenThrow(new WebApplicationException(Response.status(500).build()));

        assertEquals(504, assertThrows(ApiException.class, () -> client.findOpenCases("A1")).status());
        assertEquals(0, client.countOpenCasesOrZero("A1"));
        assertEquals(Map.of(), client.countOpenCasesByUserOrEmpty());
    }

    @Test
    void connectionFailureIsReportedAsUnavailable() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt()))
                .thenThrow(new ProcessingException("connection refused"));

        assertEquals(504, assertThrows(ApiException.class, () -> client.findOpenCases("A1")).status());
    }

    @Test
    void openCircuitIsReportedAsUnavailable() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt()))
                .thenThrow(new CircuitBreakerOpenException("abierto"));

        ApiException e = assertThrows(ApiException.class, () -> client.findOpenCases("A1"));
        assertEquals(504, e.status());
    }

    @Test
    void pageWithoutPaginationIsReportedAsUnavailable() {
        when(remote.findOrders(anyString(), any(), anyString(), anyInt(), anyInt()))
                .thenReturn(new ProcessingOrderPage(null, List.of(new ProcessingOrderItem(1, "OJ-1", "A1"))));

        assertEquals(504, assertThrows(ApiException.class, () -> client.findOpenCases("A1")).status());
    }
}
