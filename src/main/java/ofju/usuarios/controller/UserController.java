package ofju.usuarios.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import ofju.usuarios.api.CrUserApi;
import ofju.usuarios.constant.PaginationDefaults;
import ofju.usuarios.dto.UserDtos.RegisterUserInput;
import ofju.usuarios.dto.UserDtos.UpdateUserInput;
import ofju.usuarios.service.UserListCriteria;
import ofju.usuarios.service.UserService;

import java.time.OffsetDateTime;
import java.util.UUID;

public class UserController implements CrUserApi {

    @Inject
    UserService service;

    @Override
    public Response registerUser(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, RegisterUserInput body, String authorization) {
        return Response.status(201).entity(service.registerUser(body)).build();
    }

    @Override
    public Response listUsers(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String authorization, String role, String team, String search, Boolean activeIndicator, Boolean forDerivationIndicator, Integer limit, Integer offset) {
        UserListCriteria criteria = new UserListCriteria(role, team, search,
                activeIndicator == null || activeIndicator,
                Boolean.TRUE.equals(forDerivationIndicator),
                limit == null ? PaginationDefaults.LIMIT : limit,
                offset == null ? PaginationDefaults.OFFSET : offset);
        return Response.ok(service.listUsers(criteria)).build();
    }

    @Override
    public Response getUser(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String userId, String authorization) {
        return Response.ok(service.retrieveUser(userId)).build();
    }

    @Override
    public Response updateUser(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String userId, UpdateUserInput body, String authorization) {
        return Response.ok(service.updateUser(userId, body)).build();
    }
}
