package ofju.usuarios.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import ofju.usuarios.exception.ApiException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@ApplicationScoped
public class OpenCasesClient implements OpenCasesGateway {

    static final List<String> OPEN_STATUSES =
            List.of("BORRADOR", "OBSERVADO", "EN_PROCESO", "EN_ATENCION", "CARTA_ENVIADA");
    static final int PAGE_SIZE = 50;

    private static final Logger LOG = Logger.getLogger(OpenCasesClient.class);

    @ConfigProperty(name = "ofju.processing-order.url")
    Optional<String> baseUrl;

    @Inject
    ObjectMapper mapper;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @Override
    public List<OpenCase> openCasesOf(String userId) {
        return openOrders("&assigneeId=" + URLEncoder.encode(userId, StandardCharsets.UTF_8)).stream()
                .map(OpenCasesClient::toOpenCase)
                .toList();
    }

    @Override
    public int workloadOf(String userId) {
        try {
            return openCasesOf(userId).size();
        } catch (ApiException e) {
            LOG.warnf("Carga de trabajo no disponible, se informa 0: %s", e.getMessage());
            return 0;
        }
    }

    @Override
    public Map<String, Integer> workloadByUser() {
        Map<String, Integer> workload = new HashMap<>();
        try {
            openOrders("").forEach(order -> {
                String assigneeId = order.path("assigneeId").asString(null);
                if (assigneeId != null) {
                    workload.merge(assigneeId, 1, Integer::sum);
                }
            });
            return workload;
        } catch (ApiException e) {
            LOG.warnf("Carga de trabajo no disponible, se informa 0: %s", e.getMessage());
            return Map.of();
        }
    }

    private List<JsonNode> openOrders(String filter) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<List<JsonNode>>> searches = OPEN_STATUSES.stream()
                    .map(status -> CompletableFuture.supplyAsync(() -> ordersIn(status, filter), executor))
                    .toList();
            return searches.stream().flatMap(search -> search.join().stream()).toList();
        } catch (CompletionException e) {
            throw e.getCause() instanceof ApiException cause ? cause : e;
        }
    }

    private List<JsonNode> ordersIn(String status, String filter) {
        List<JsonNode> orders = new ArrayList<>();
        JsonNode data;
        do {
            data = fetch("status=" + status + filter + "&sort=receivedAt&limit=" + PAGE_SIZE + "&offset=" + orders.size());
            data.forEach(orders::add);
        } while (data.size() == PAGE_SIZE);
        return orders;
    }

    private JsonNode fetch(String query) {
        String base = baseUrl.filter(url -> !url.isBlank())
                .orElseThrow(() -> unavailable("falta configurar ofju.processing-order.url"));
        URI uri = URI.create(base.replaceAll("/+$", "") + "/processing-orders/retrieve?" + query);
        try {
            HttpResponse<String> response = http.send(
                    HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw unavailable("respondió " + response.statusCode());
            }
            JsonNode data = mapper.readTree(response.body()).path("data");
            if (!data.isArray()) {
                throw unavailable("respuesta sin datos");
            }
            return data;
        } catch (IOException e) {
            throw unavailable("sin conexión");
        } catch (JacksonException e) {
            throw unavailable("respuesta no válida");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable("consulta interrumpida");
        }
    }

    private static OpenCase toOpenCase(JsonNode order) {
        long id = order.path("processingOrderId").asLong();
        return new OpenCase(id, order.path("code").asString("orden " + id));
    }

    private static ApiException unavailable(String cause) {
        return new ApiException(504, "No se pudieron consultar los casos del usuario en Processing Order: " + cause + ".",
                List.of());
    }
}
