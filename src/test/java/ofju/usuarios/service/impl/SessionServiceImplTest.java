package ofju.usuarios.service.impl;

import ofju.usuarios.client.OpenCasesGateway;
import ofju.usuarios.constant.RoleAccess;
import ofju.usuarios.constant.UserRole;
import ofju.usuarios.entity.User;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.mapper.UserMapper;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SessionServiceImplTest {

    private SessionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SessionServiceImpl();
        service.users = mock(UserRepository.class);
        service.absences = mock(UserAbsenceRepository.class);
        service.openCases = mock(OpenCasesGateway.class);
        service.mapper = mock(UserMapper.class);
    }

    @Test
    void returnsTheAccessOfTheUserRole() {
        User user = new User();
        user.role = UserRole.ANALISTA;
        when(service.users.findByIdOptional("U1")).thenReturn(Optional.of(user));
        when(service.absences.listByUser("U1")).thenReturn(List.of());

        service.getCurrentUser("U1");

        RoleAccess access = RoleAccess.of(UserRole.ANALISTA);
        verify(service.mapper).toCurrentView(eq(user), eq(0), any(), eq(access.permissions()), eq(access.modules()));
    }

    @Test
    void unknownUserIsNotFound() {
        when(service.users.findByIdOptional("U1")).thenReturn(Optional.empty());

        assertEquals(404, assertThrows(ApiException.class, () -> service.getCurrentUser("U1")).status());
    }

    @Test
    void analystSeesOnlyAssignedCasesAndNoAdministration() {
        RoleAccess analyst = RoleAccess.of(UserRole.ANALISTA);

        assertTrue(analyst.permissions().contains("VER_CASOS_ASIGNADOS"));
        assertFalse(analyst.permissions().contains("VER_TODOS_LOS_CASOS"));
        assertFalse(analyst.permissions().contains("DERIVAR_ORDENES"));
        assertFalse(analyst.modules().contains("ADMINISTRACION"));
        assertFalse(analyst.modules().contains("CATALOGOS"));
    }

    @Test
    void rolesWithoutEquivalentHaveNoAccess() {
        for (String role : new String[]{UserRole.CONTROLLER, UserRole.ASISTENTE, UserRole.ADMINISTRADOR, "OTRO", null}) {
            assertTrue(RoleAccess.of(role).permissions().isEmpty());
            assertTrue(RoleAccess.of(role).modules().isEmpty());
        }
    }
}
