package ofju.usuarios.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ofju.usuarios.dto.PageResponse;
import ofju.usuarios.dto.UserDtos.CurrentUserView;
import ofju.usuarios.dto.UserDtos.RegisterUserRequest;
import ofju.usuarios.dto.UserDtos.UpdateUserRequest;
import ofju.usuarios.dto.UserDtos.UserView;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.security.CurrentUser;
import ofju.usuarios.service.UserService;
import ofju.usuarios.util.RowVersion;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Administración de Usuarios (propuesta)")
public class UserController {

    @Inject
    UserService service;
    @Inject
    CurrentUser user;

    @POST
    @Path("/register")
    @Operation(operationId = "API-32", summary = "Registrar usuario")
    public Response register(RegisterUserRequest body) {
        UserView created = service.register(body, user.id());
        return Response.status(201).entity(created).header("ETag", created.rowVersion()).build();
    }

    @GET
    @Path("/retrieve")
    @Operation(operationId = "API-33", summary = "Listar usuarios y destinos de derivación")
    public PageResponse<UserView> list(@QueryParam("role") String role,
                                       @QueryParam("team") String team,
                                       @QueryParam("active") @DefaultValue("true") boolean active,
                                       @QueryParam("forDerivation") @DefaultValue("false") boolean forDerivation,
                                       @QueryParam("page") Integer page,
                                       @QueryParam("pageSize") Integer pageSize) {
        return service.list(role, team, active, forDerivation, page, pageSize);
    }

    @GET
    @Path("/{userId}/retrieve")
    @Operation(operationId = "API-34", summary = "Obtener usuario")
    public Response get(@PathParam("userId") String userId) {
        UserView v = service.get(userId);
        return Response.ok(v).header("ETag", v.rowVersion()).build();
    }

    @PATCH
    @Path("/{userId}/update")
    @Operation(operationId = "API-35", summary = "Actualizar usuario, inactivarlo o registrar ausencias")
    public Response update(@PathParam("userId") String userId,
                           @HeaderParam("If-Match") String ifMatch,
                           UpdateUserRequest body) {
        UserView updated = service.update(userId, ifMatch, body, user.id());
        return Response.ok(updated).header("ETag", updated.rowVersion()).build();
    }

    @GET
    @Path("/me/retrieve")
    @Operation(operationId = "API-48", summary = "Obtener usuario actual con permisos y módulos")
    public CurrentUserView me() {
        String id = user.idOrNull();
        if (id == null) {
            throw ApiException.unauthorized("Falta el usuario de la sesión (cabecera X-User-Id).");
        }
        return service.me(id);
    }
}
