package ofju.usuarios.client.processingorder;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import ofju.usuarios.client.TeamRequestHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.time.temporal.ChronoUnit;

@RegisterRestClient(configKey = "processing-order")
@RegisterProvider(TeamRequestHeaders.class)
@Path("/processing-orders")
public interface ProcessingOrderRestClient {

    @GET
    @Path("/retrieve")
    @Produces(MediaType.APPLICATION_JSON)
    @Timeout(value = 10, unit = ChronoUnit.SECONDS)
    @Retry(maxRetries = 2, delay = 200, delayUnit = ChronoUnit.MILLIS, jitter = 100,
            jitterDelayUnit = ChronoUnit.MILLIS, retryOn = ProcessingException.class)
    @CircuitBreaker(requestVolumeThreshold = 8, failureRatio = 0.5, delay = 15, delayUnit = ChronoUnit.SECONDS,
            successThreshold = 2)
    ProcessingOrderPage findOrders(@QueryParam("status") String status,
                                   @QueryParam("assigneeId") String assigneeId,
                                   @QueryParam("sort") String sort,
                                   @QueryParam("limit") int limit,
                                   @QueryParam("offset") int offset);
}
