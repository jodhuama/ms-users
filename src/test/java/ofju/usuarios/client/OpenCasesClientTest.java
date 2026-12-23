package ofju.usuarios.client;

import com.sun.net.httpserver.HttpServer;
import ofju.usuarios.exception.ApiException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenCasesClientTest {

    private HttpServer server;
    private OpenCasesClient client;
    private Function<String, String> responder;
    private int status;

    @BeforeEach
    void setUp() throws IOException {
        status = 200;
        responder = query -> page("");
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/base/processing-orders/retrieve", exchange -> {
            byte[] body = responder.apply(exchange.getRequestURI().getQuery()).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        client = new OpenCasesClient();
        client.mapper = JsonMapper.builder().build();
        client.baseUrl = Optional.of("http://localhost:" + server.getAddress().getPort() + "/base/");
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private static String page(String orders) {
        return "{\"data\":[" + orders + "]}";
    }

    private static String order(int id, String code, String assigneeId) {
        return "{\"processingOrderId\":" + id + ",\"code\":" + quoted(code) + ",\"assigneeId\":" + quoted(assigneeId) + "}";
    }

    private static String quoted(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    @Test
    void returnsOpenCasesOfUserAndNamesThoseWithoutCode() {
        responder = query -> {
            assertTrue(query.contains("assigneeId=A+1&"));
            return query.contains("status=EN_PROCESO") ? page(order(7, "OJ-2026-000007", "A 1"))
                    : query.contains("status=OBSERVADO") ? page(order(8, null, "A 1")) : page("");
        };

        assertEquals(List.of(new OpenCase(8, "orden 8"), new OpenCase(7, "OJ-2026-000007")), client.openCasesOf("A 1"));
        assertEquals(2, client.workloadOf("A 1"));
    }

    @Test
    void doesNotAskForClosedStatuses() {
        assertFalse(OpenCasesClient.OPEN_STATUSES.contains("DESESTIMADO"));
        assertFalse(OpenCasesClient.OPEN_STATUSES.contains("FINALIZADO"));
    }

    @Test
    void countsEveryPageByUserAndIgnoresUnassigned() {
        String fullPage = IntStream.range(0, OpenCasesClient.PAGE_SIZE)
                .mapToObj(i -> order(i, "C" + i, "A1")).collect(Collectors.joining(","));
        responder = query -> !query.contains("status=EN_PROCESO") ? page("")
                : query.endsWith("offset=0") ? page(fullPage)
                : page(order(90, "C90", "A1") + "," + order(91, "C91", "A2") + "," + order(92, "C92", null));

        assertEquals(Map.of("A1", OpenCasesClient.PAGE_SIZE + 1, "A2", 1), client.workloadByUser());
    }

    @Test
    void failureStopsCaseLookupButNotWorkload() {
        status = 500;
        assertEquals(504, assertThrows(ApiException.class, () -> client.openCasesOf("A1")).status());
        assertEquals(0, client.workloadOf("A1"));
        assertEquals(Map.of(), client.workloadByUser());
    }

    @Test
    void invalidBodyIsReportedAsUnavailable() {
        responder = query -> "<html>";
        assertEquals(504, assertThrows(ApiException.class, () -> client.openCasesOf("A1")).status());
    }

    @Test
    void missingUrlIsReportedAsUnavailable() {
        client.baseUrl = Optional.empty();
        assertEquals(504, assertThrows(ApiException.class, () -> client.openCasesOf("A1")).status());
    }
}
