package ofju.usuarios.client;

import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public class TeamRequestHeaders implements ClientRequestFilter {

    static final String APP_CODE = "APP-OJ";
    static final String CALLER_NAME = "api-oficios-judiciales";

    @Override
    public void filter(ClientRequestContext requestContext) throws IOException {
        requestContext.getHeaders().putSingle("Request-ID", UUID.randomUUID().toString());
        requestContext.getHeaders().putSingle("request-date", OffsetDateTime.now(ZoneOffset.UTC).toString());
        requestContext.getHeaders().putSingle("app-code", APP_CODE);
        requestContext.getHeaders().putSingle("caller-name", CALLER_NAME);
    }
}
