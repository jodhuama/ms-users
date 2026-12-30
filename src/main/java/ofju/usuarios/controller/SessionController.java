package ofju.usuarios.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import ofju.usuarios.api.BqSessionApi;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.security.CurrentUser;
import ofju.usuarios.service.SessionService;

import java.time.OffsetDateTime;
import java.util.UUID;

public class SessionController implements BqSessionApi {

    @Inject
    SessionService service;
    @Inject
    CurrentUser currentUser;

    @Override
    public Response getCurrentUser(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String authorization) {
        String id = currentUser.idOrNull();
        if (id == null) {
            throw ApiException.unauthorized("Falta el usuario de la sesión (cabecera X-User-Id).");
        }
        return Response.ok(service.retrieveCurrentUser(id)).build();
    }
}
