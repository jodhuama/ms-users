package ofju.usuarios.client.informationprofile;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import ofju.usuarios.client.TeamRequestHeaders;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.time.temporal.ChronoUnit;

@RegisterRestClient(configKey = "information-profile")
@RegisterProvider(TeamRequestHeaders.class)
@Path("/information-profiles")
public interface InformationProfileRestClient {

    @GET
    @Path("/retrieve")
    @Produces(MediaType.APPLICATION_JSON)
    @Timeout(value = 10, unit = ChronoUnit.SECONDS)
    @Retry(maxRetries = 2, delay = 200, delayUnit = ChronoUnit.MILLIS, jitter = 100,
            jitterDelayUnit = ChronoUnit.MILLIS, retryOn = ProcessingException.class)
    @CircuitBreaker(requestVolumeThreshold = 8, failureRatio = 0.5, delay = 15, delayUnit = ChronoUnit.SECONDS,
            successThreshold = 2)
    CatalogItemPage findCatalogItems(@QueryParam("catalogType") String catalogType,
                                     @QueryParam("activeIndicator") boolean activeIndicator,
                                     @QueryParam("limit") int limit,
                                     @QueryParam("offset") int offset);
}
