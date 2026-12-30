package ofju.usuarios.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import ofju.usuarios.client.informationprofile.CatalogItemPage;
import ofju.usuarios.client.informationprofile.CatalogItemPage.CatalogItem;
import ofju.usuarios.client.informationprofile.InformationProfileRestClient;
import ofju.usuarios.exception.ApiException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class OpenStatusCatalog {

    static final String CATALOG_TYPE = "ORDER_STATUS_OPEN";
    static final int MAX_ITEMS = 50;

    private static final Logger LOG = Logger.getLogger(OpenStatusCatalog.class);

    @ConfigProperty(name = "ofju.open-statuses.cache-ttl", defaultValue = "PT5M")
    Duration cacheTtl;

    @Inject
    @RestClient
    InformationProfileRestClient informationProfiles;

    private volatile Snapshot snapshot;

    public synchronized List<String> openStatuses() {
        Snapshot current = snapshot;
        if (current != null && current.loadedAt().plus(cacheTtl).isAfter(Instant.now())) {
            return current.codes();
        }
        try {
            List<String> codes = loadCodes();
            snapshot = new Snapshot(codes, Instant.now());
            return codes;
        } catch (ApiException e) {
            if (current == null) {
                throw e;
            }
            LOG.warnf("Catálogo %s no disponible, se usa la última lista conocida: %s", CATALOG_TYPE, e.getMessage());
            return current.codes();
        }
    }

    private List<String> loadCodes() {
        CatalogItemPage page = requestPage();
        if (page.data() == null || page.pagination() == null) {
            throw unavailable("respuesta incompleta");
        }
        if (page.pagination().totalItems() > page.data().size()) {
            throw unavailable("catálogo incompleto");
        }
        List<String> codes = page.data().stream()
                .filter(CatalogItem::activeIndicator)
                .map(CatalogItem::code)
                .toList();
        if (codes.isEmpty()) {
            throw unavailable("el catálogo no tiene estados activos");
        }
        return codes;
    }

    private CatalogItemPage requestPage() {
        try {
            return informationProfiles.findCatalogItems(CATALOG_TYPE, true, MAX_ITEMS, 0);
        } catch (WebApplicationException e) {
            throw unavailable("respondió " + e.getResponse().getStatus());
        } catch (ProcessingException e) {
            LOG.warnf(e, "Information Profile no respondió correctamente para el catálogo %s", CATALOG_TYPE);
            throw unavailable("sin conexión o respuesta no válida");
        } catch (CircuitBreakerOpenException e) {
            throw unavailable("servicio fuera de servicio temporalmente");
        } catch (TimeoutException e) {
            throw unavailable("tiempo de espera agotado");
        }
    }

    private static ApiException unavailable(String cause) {
        return new ApiException(504,
                "No se pudo consultar el catálogo " + CATALOG_TYPE + " en Information Profile: " + cause + ".", List.of());
    }

    private record Snapshot(List<String> codes, Instant loadedAt) {
    }
}
