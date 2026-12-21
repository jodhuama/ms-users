package ofju.usuarios.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import ofju.usuarios.constant.UserRole;
import ofju.usuarios.dto.UserDtos.RegisterUserInput;
import ofju.usuarios.dto.UserDtos.UpdateUserInput;
import ofju.usuarios.service.UserListCriteria;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static RegisterUserInput valid() {
        return new RegisterUserInput("A12345", "Nombre Apellido", "nombre.apellido@ejemplo.com", UserRole.ANALISTA,
                "Equipo Legal", null, null, null);
    }

    private static Set<ConstraintViolation<RegisterUserInput>> violations(RegisterUserInput in) {
        return validator.validate(in);
    }

    @Test
    void acceptsValidRegistration() {
        assertTrue(violations(valid()).isEmpty());
    }

    @Test
    void rejectsBlankUserIdAndInvalidEmail() {
        RegisterUserInput in = new RegisterUserInput(" ", "Nombre", "sin-arroba", UserRole.ANALISTA,
                "Equipo", null, null, null);

        Set<ConstraintViolation<RegisterUserInput>> v = violations(in);

        assertTrue(v.stream().anyMatch(c -> c.getMessage().equals(UserRules.MSG_USER_ID)));
        assertTrue(v.stream().anyMatch(c -> c.getMessage().equals(UserRules.MSG_EMAIL)));
    }

    @Test
    void rejectsUnknownRole() {
        RegisterUserInput in = new RegisterUserInput("A12345", "Nombre", "nombre@ejemplo.com", "INVENTADO",
                "Equipo", null, null, null);

        assertTrue(violations(in).stream().anyMatch(c -> c.getMessage().equals(UserRules.MSG_ROLE)));
    }

    @Test
    void updateAcceptsNullFieldsButRejectsBlankText() {
        assertTrue(validator.validate(new UpdateUserInput(null, null, null, null, null, null, null)).isEmpty());

        Set<ConstraintViolation<UpdateUserInput>> v = validator.validate(
                new UpdateUserInput("   ", null, null, null, null, null, null));

        assertEquals(1, v.size());
    }

    @Test
    void listingRejectsLimitOutOfRange() {
        Set<ConstraintViolation<UserListCriteria>> v = validator.validate(
                new UserListCriteria(null, null, null, true, false, 51, 0));

        assertTrue(v.stream().anyMatch(c -> c.getMessage().equals(UserRules.MSG_LIMIT)));
    }

    @Test
    void listingRejectsSearchLongerThan100Characters() {
        Set<ConstraintViolation<UserListCriteria>> v = validator.validate(
                new UserListCriteria(null, null, "a".repeat(101), true, false, 20, 0));

        assertTrue(v.stream().anyMatch(c -> c.getMessage().equals(UserRules.MSG_SEARCH)));
    }
}
