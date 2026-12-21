package ofju.usuarios.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import ofju.usuarios.api.BqAbsenceApi;
import ofju.usuarios.dto.UserDtos.AbsenceControlInput;
import ofju.usuarios.dto.UserDtos.RegisterAbsenceInput;
import ofju.usuarios.service.UserAbsenceService;

import java.time.OffsetDateTime;
import java.util.UUID;

public class UserAbsenceController implements BqAbsenceApi {

    @Inject
    UserAbsenceService service;

    @Override
    public Response registerUserAbsence(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String userId, RegisterAbsenceInput body, String authorization) {
        return Response.status(201).entity(service.registerUserAbsence(userId, body)).build();
    }

    @Override
    public Response listUserAbsences(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String userId, String authorization) {
        return Response.ok(service.listUserAbsences(userId)).build();
    }

    @Override
    public Response controlUserAbsence(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String userId, Integer absenceId, AbsenceControlInput body, String authorization) {
        return Response.ok(service.controlUserAbsence(userId, absenceId, body)).build();
    }
}
