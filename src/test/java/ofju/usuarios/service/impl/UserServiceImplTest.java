package ofju.usuarios.service.impl;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import ofju.usuarios.client.OpenCase;
import ofju.usuarios.client.OpenCasesGateway;
import ofju.usuarios.dto.UserDtos.RegisterUserInput;
import ofju.usuarios.dto.UserDtos.UpdateUserInput;
import ofju.usuarios.dto.UserDtos.UserPage;
import ofju.usuarios.dto.UserDtos.UserView;
import ofju.usuarios.entity.User;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.mapper.UserMapperImpl;
import ofju.usuarios.repository.AppRoleRepository;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import ofju.usuarios.service.UserAbsenceService;
import ofju.usuarios.service.UserListCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    private UserRepository users;
    private UserAbsenceRepository absences;
    private OpenCasesGateway openCases;
    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        absences = mock(UserAbsenceRepository.class);
        openCases = mock(OpenCasesGateway.class);
        when(openCases.findOpenCases(anyString())).thenReturn(List.of());
        service = new UserServiceImpl();
        service.users = users;
        service.absences = absences;
        service.openCases = openCases;
        service.roles = mock(AppRoleRepository.class);
        when(service.roles.activeCodes()).thenReturn(List.of("SUPERVISOR", "ANALISTA"));
        service.mapper = new UserMapperImpl();
        service.userAbsences = mock(UserAbsenceService.class);
    }

    private static User activeUser() {
        User u = new User();
        u.userId = "A12345";
        u.fullName = "Nombre Apellido";
        u.email = "nombre.apellido@ejemplo.com";
        u.role = "ANALISTA";
        u.team = "Equipo Legal";
        u.activeIndicator = true;
        return u;
    }

    private static RegisterUserInput registration() {
        return new RegisterUserInput("  A12345 ", " Nombre Apellido ", "nombre.apellido@ejemplo.com", "ANALISTA",
                "Equipo Legal", null, null, null);
    }

    @Test
    void rejectsRoleOutsideCatalog() {
        when(users.findByIdOptional(anyString())).thenReturn(Optional.empty());
        RegisterUserInput input = new RegisterUserInput("A1", "Nombre", "nombre@ejemplo.com", "ADMINISTRADOR", "Equipo", null, null, null);

        ApiException e = assertThrows(ApiException.class, () -> service.registerUser(input));

        assertEquals(400, e.status());
        assertEquals("ROL_NO_VALIDO", e.exceptionDetails().get(0).code());
        assertTrue(e.getMessage().contains("SUPERVISOR, ANALISTA"));
    }

    @Test
    void rejectsDuplicateMatriculaWithConflict() {
        when(users.findByIdOptional(anyString())).thenReturn(Optional.of(activeUser()));

        ApiException e = assertThrows(ApiException.class, () -> service.registerUser(registration()));

        assertEquals(409, e.status());
        assertEquals("MATRICULA_DUPLICADA", e.exceptionDetails().get(0).code());
    }

    @Test
    void registersTrimmedUserAndReturnsView() {
        when(users.findByIdOptional(anyString())).thenReturn(Optional.empty());

        UserView view = service.registerUser(registration());

        verify(users).persist(any(User.class));
        assertEquals("A12345", view.userId());
        assertEquals("Nombre Apellido", view.fullName());
        assertTrue(view.activeIndicator());
        assertEquals(0, view.currentLoad());
    }

    @Test
    void refusesToInactivateUserWithOpenCases() {
        when(users.findByIdOptional(anyString())).thenReturn(Optional.of(activeUser()));
        when(openCases.findOpenCases(anyString())).thenReturn(List.of(new OpenCase(7L, "OJ-2026-000007")));

        ApiException e = assertThrows(ApiException.class, () -> service.updateUser("A12345",
                new UpdateUserInput(null, null, null, null, null, null, false)));

        assertEquals(409, e.status());
        assertEquals("CASO_EN_ATENCION", e.exceptionDetails().get(0).code());
    }

    @Test
    void keepsUserActiveWhenOpenCasesCannotBeChecked() {
        User u = activeUser();
        when(users.findByIdOptional(anyString())).thenReturn(Optional.of(u));
        when(openCases.findOpenCases(anyString())).thenThrow(new ApiException(504, "sin conexión", List.of()));

        ApiException e = assertThrows(ApiException.class, () -> service.updateUser("A12345",
                new UpdateUserInput(null, null, null, null, null, null, false)));

        assertEquals(504, e.status());
        assertTrue(u.activeIndicator);
    }

    @Test
    void inactivatesUserWithoutOpenCases() {
        User u = activeUser();
        when(users.findByIdOptional(anyString())).thenReturn(Optional.of(u));

        UserView view = service.updateUser("A12345",
                new UpdateUserInput(null, null, null, null, null, null, false));

        assertFalse(view.activeIndicator());
        assertFalse(u.activeIndicator);
    }

    @SuppressWarnings("unchecked")
    @Test
    void listReturnsPageWithTotalAndLimitOffset() {
        PanacheQuery<User> query = mock(PanacheQuery.class);
        when(users.findUsersMatching(any(), any())).thenReturn(query);
        when(query.count()).thenReturn(1L);
        when(query.range(0, 19)).thenReturn(query);
        when(query.list()).thenReturn(List.of(activeUser()));
        when(openCases.countOpenCasesByUserOrEmpty()).thenReturn(Map.of("A12345", 3));

        UserPage page = service.listUsers(new UserListCriteria(null, null, "A123", true, false, 20, 0));

        assertEquals(1L, page.pagination().totalItems());
        assertEquals(20, page.pagination().limit());
        assertEquals(0, page.pagination().offset());
        assertEquals("A12345", page.data().get(0).userId());
        assertEquals(3, page.data().get(0).currentLoad());
    }
}
