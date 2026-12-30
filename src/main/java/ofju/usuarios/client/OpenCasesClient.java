package ofju.usuarios.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import ofju.usuarios.client.processingorder.ProcessingOrderItem;
import ofju.usuarios.client.processingorder.ProcessingOrderPage;
import ofju.usuarios.client.processingorder.ProcessingOrderRestClient;
import ofju.usuarios.exception.ApiException;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@ApplicationScoped
public class OpenCasesClient implements OpenCasesGateway {

    static final int PAGE_SIZE = 50;
    static final String SORT_BY_RECEPTION = "receivedAt";

    private static final Logger LOG = Logger.getLogger(OpenCasesClient.class);

    @Inject
    @RestClient
    ProcessingOrderRestClient processingOrders;

    @Inject
    OpenStatusCatalog openStatuses;

    @Override
    public List<OpenCase> findOpenCases(String userId) {
        return findOpenOrders(userId).stream()
                .map(OpenCasesClient::toOpenCase)
                .toList();
    }

    @Override
    public int countOpenCasesOrZero(String userId) {
        try {
            return findOpenCases(userId).size();
        } catch (ApiException e) {
            LOG.warnf("Conteo de casos abiertos no disponible, se informa 0: %s", e.getMessage());
            return 0;
        }
    }

    @Override
    public Map<String, Integer> countOpenCasesByUserOrEmpty() {
        try {
            Map<String, Integer> openCasesByUser = new HashMap<>();
            for (ProcessingOrderItem order : findOpenOrders(null)) {
                if (order.assigneeId() != null) {
                    openCasesByUser.merge(order.assigneeId(), 1, Integer::sum);
                }
            }
            return openCasesByUser;
        } catch (ApiException e) {
            LOG.warnf("Conteo de casos abiertos por usuario no disponible, se informa vacío: %s", e.getMessage());
            return Map.of();
        }
    }

    private List<ProcessingOrderItem> findOpenOrders(String assigneeId) {
        List<String> statuses = openStatuses.openStatuses();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<List<ProcessingOrderItem>>> searches = statuses.stream()
                    .map(status -> CompletableFuture.supplyAsync(
                            () -> findOrdersWithStatus(status, assigneeId), executor))
                    .toList();
            return searches.stream()
                    .flatMap(search -> search.join().stream())
                    .toList();
        } catch (CompletionException e) {
            if (e.getCause() instanceof ApiException cause) {
                throw cause;
            }
            throw e;
        }
    }

    private List<ProcessingOrderItem> findOrdersWithStatus(String status, String assigneeId) {
        ProcessingOrderPage page = requestPage(status, assigneeId);
        if (page.data() == null || page.pagination() == null) {
            throw unavailable("respuesta incompleta");
        }
        if (page.pagination().totalItems() > page.data().size()) {
            throw unavailable("resultado incompleto");
        }
        return page.data();
    }

    private ProcessingOrderPage requestPage(String status, String assigneeId) {
        try {
            return processingOrders.findOrders(status, assigneeId, SORT_BY_RECEPTION, PAGE_SIZE, 0);
        } catch (WebApplicationException e) {
            throw unavailable("respondió " + e.getResponse().getStatus());
        } catch (ProcessingException e) {
            LOG.warnf(e, "Processing Order no respondió correctamente para el estado %s", status);
            throw unavailable("sin conexión o respuesta no válida");
        } catch (CircuitBreakerOpenException e) {
            throw unavailable("servicio fuera de servicio temporalmente");
        } catch (TimeoutException e) {
            throw unavailable("tiempo de espera agotado");
        }
    }

    private static OpenCase toOpenCase(ProcessingOrderItem order) {
        return new OpenCase(order.processingOrderId(),
                order.code() != null ? order.code() : "orden " + order.processingOrderId());
    }

    private static ApiException unavailable(String cause) {
        return new ApiException(504,
                "No se pudieron consultar los casos del usuario en Processing Order: " + cause + ".", List.of());
    }
}
