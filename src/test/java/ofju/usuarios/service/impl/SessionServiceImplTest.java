package ofju.usuarios.service.impl;

import ofju.usuarios.client.OpenCasesGateway;
import ofju.usuarios.constant.UserRole;
import ofju.usuarios.entity.User;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.mapper.UserMapper;
import ofju.usuarios.repository.RoleAccessRepository;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
        service.roleAccess = mock(RoleAccessRepository.class);
        service.openCases = mock(OpenCasesGateway.class);
        service.mapper = mock(UserMapper.class);
    }

    @Test
    void returnsTheAccessOfTheUserRole() {
        User user = new User();
        user.role = UserRole.ANALISTA;
        when(service.users.findByIdOptional("U1")).thenReturn(Optional.of(user));
        when(service.absences.listByUser("U1")).thenReturn(List.of());
        when(service.roleAccess.activeCodes("ANALISTA", "PERMISSION")).thenReturn(List.of("VER_CASOS_ASIGNADOS"));
        when(service.roleAccess.activeCodes("ANALISTA", "MODULE")).thenReturn(List.of("INICIO", "CARTAS"));

        service.retrieveCurrentUser("U1");

        verify(service.mapper).toCurrentView(eq(user), eq(0), any(),
                eq(List.of("VER_CASOS_ASIGNADOS")), eq(List.of("INICIO", "CARTAS")));
    }

    @Test
    void unknownUserIsNotFound() {
        when(service.users.findByIdOptional("U1")).thenReturn(Optional.empty());

        assertEquals(404, assertThrows(ApiException.class, () -> service.retrieveCurrentUser("U1")).status());
    }
}
