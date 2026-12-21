package ofju.usuarios.service.impl;

import ofju.usuarios.dto.UserDtos.AbsenceControlInput;
import ofju.usuarios.dto.UserDtos.AbsenceView;
import ofju.usuarios.dto.UserDtos.RegisterAbsenceInput;
import ofju.usuarios.entity.User;
import ofju.usuarios.entity.UserAbsence;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.mapper.UserMapperImpl;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import ofju.usuarios.validation.UserRules;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserAbsenceServiceImplTest {

    private UserRepository users;
    private UserAbsenceRepository absences;
    private UserAbsenceServiceImpl service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        absences = mock(UserAbsenceRepository.class);
        service = new UserAbsenceServiceImpl();
        service.users = users;
        service.absences = absences;
        service.mapper = new UserMapperImpl();
    }

    private static User user(boolean active) {
        User u = new User();
        u.userId = "A12345";
        u.fullName = "Nombre Apellido";
        u.email = "nombre.apellido@ejemplo.com";
        u.role = "ANALISTA";
        u.team = "Equipo Legal";
        u.activeIndicator = active;
        return u;
    }

    private static UserAbsence absence(long id, boolean active) {
        UserAbsence a = new UserAbsence();
        a.id = id;
        a.userId = "A12345";
        a.dateFrom = LocalDate.of(2027, 1, 10);
        a.dateTo = LocalDate.of(2027, 1, 20);
        a.reason = "Vacaciones";
        a.activeIndicator = active;
        return a;
    }

    @Test
    void registersAbsenceForActiveUser() {
        when(users.findByIdOptional("A12345")).thenReturn(Optional.of(user(true)));
        when(absences.findActiveOverlapping(anyString(), any(), any())).thenReturn(List.of());
        doAnswer(inv -> {
            ((UserAbsence) inv.getArgument(0)).id = 5L;
            return null;
        }).when(absences).persist(any(UserAbsence.class));

        AbsenceView view = service.registerUserAbsence("A12345",
                new RegisterAbsenceInput(LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 20), " Vacaciones "));

        verify(absences).persist(any(UserAbsence.class));
        assertEquals("Vacaciones", view.reason());
        assertEquals(true, view.activeIndicator());
    }

    @Test
    void rejectsAbsenceThatOverlapsActiveOne() {
        when(users.findByIdOptional("A12345")).thenReturn(Optional.of(user(true)));
        when(absences.findActiveOverlapping(anyString(), any(), any())).thenReturn(List.of(absence(1L, true)));

        ApiException e = assertThrows(ApiException.class, () -> service.registerUserAbsence("A12345",
                new RegisterAbsenceInput(LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 25), null)));

        assertEquals(409, e.status());
        assertEquals("AUSENCIA_SOLAPADA", e.exceptionDetails().get(0).code());
    }

    @Test
    void rejectsAbsenceForInactiveUser() {
        when(users.findByIdOptional("A12345")).thenReturn(Optional.of(user(false)));

        ApiException e = assertThrows(ApiException.class, () -> service.registerUserAbsence("A12345",
                new RegisterAbsenceInput(LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 20), null)));

        assertEquals(409, e.status());
        assertEquals("USUARIO_INACTIVO", e.exceptionDetails().get(0).code());
    }

    @Test
    void cancelsAbsenceWithoutDeletingIt() {
        UserAbsence a = absence(7L, true);
        when(users.findByIdOptional("A12345")).thenReturn(Optional.of(user(true)));
        when(absences.findByIdOptional(7L)).thenReturn(Optional.of(a));

        AbsenceView view = service.controlUserAbsence("A12345", 7, new AbsenceControlInput("CANCEL"));

        assertFalse(a.activeIndicator);
        assertFalse(view.activeIndicator());
        verify(absences, org.mockito.Mockito.never()).delete(any(UserAbsence.class));
    }

    @Test
    void rejectsCancelingAlreadyCanceledAbsence() {
        when(users.findByIdOptional("A12345")).thenReturn(Optional.of(user(true)));
        when(absences.findByIdOptional(7L)).thenReturn(Optional.of(absence(7L, false)));

        ApiException e = assertThrows(ApiException.class, () ->
                service.controlUserAbsence("A12345", 7, new AbsenceControlInput("CANCEL")));

        assertEquals(409, e.status());
        assertEquals("AUSENCIA_ANULADA", e.exceptionDetails().get(0).code());
    }

    @Test
    void rejectsAbsenceOfAnotherUser() {
        UserAbsence otra = absence(9L, true);
        otra.userId = "B99999";
        when(users.findByIdOptional("A12345")).thenReturn(Optional.of(user(true)));
        when(absences.findByIdOptional(9L)).thenReturn(Optional.of(otra));

        ApiException e = assertThrows(ApiException.class, () ->
                service.controlUserAbsence("A12345", 9, new AbsenceControlInput("CANCEL")));

        assertEquals(404, e.status());
    }

    @Test
    void rejectsAbsenceWithStartAfterEndBeforeLookingForOverlaps() {
        when(users.findByIdOptional("A12345")).thenReturn(Optional.of(user(true)));

        ApiException e = assertThrows(ApiException.class, () -> service.registerUserAbsence("A12345",
                new RegisterAbsenceInput(LocalDate.of(2027, 1, 20), LocalDate.of(2027, 1, 10), null)));

        assertEquals(400, e.status());
        assertEquals(UserRules.MSG_ABSENCE_ORDER, e.getMessage());
        verify(absences, org.mockito.Mockito.never()).persist(any(UserAbsence.class));
    }
}
