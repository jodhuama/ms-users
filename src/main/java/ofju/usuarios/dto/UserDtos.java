package ofju.usuarios.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

import static ofju.usuarios.validation.UserRules.EMAIL;
import static ofju.usuarios.validation.UserRules.MSG_ABSENCE_REASON;
import static ofju.usuarios.validation.UserRules.MSG_ABSENCE_REQUIRED;
import static ofju.usuarios.validation.UserRules.MSG_EMAIL;
import static ofju.usuarios.validation.UserRules.MSG_FULL_NAME;
import static ofju.usuarios.validation.UserRules.MSG_ROLE;
import static ofju.usuarios.validation.UserRules.MSG_SIGNATURE_REF;
import static ofju.usuarios.validation.UserRules.MSG_SPECIALTY;
import static ofju.usuarios.validation.UserRules.MSG_TEAM;
import static ofju.usuarios.validation.UserRules.MSG_USER_ID;
import static ofju.usuarios.validation.UserRules.NOT_BLANK;
import static ofju.usuarios.validation.UserRules.ROLE;

public final class UserDtos {

    private UserDtos() {
    }

    public interface AbsencePeriod {
        LocalDate from();

        LocalDate to();
    }
    public record Absence(
            @NotNull(message = MSG_ABSENCE_REQUIRED) LocalDate from,
            @NotNull(message = MSG_ABSENCE_REQUIRED) LocalDate to,
            @Size(max = 200, message = MSG_ABSENCE_REASON) String reason) implements AbsencePeriod {
    }
    public record RegisterAbsenceInput(
            @NotNull(message = MSG_ABSENCE_REQUIRED) LocalDate from,
            @NotNull(message = MSG_ABSENCE_REQUIRED) LocalDate to,
            @Size(max = 200, message = MSG_ABSENCE_REASON) String reason) implements AbsencePeriod {
    }

    public record AbsenceView(int absenceId, LocalDate from, LocalDate to, String reason, boolean activeIndicator) {
    }

    public record AbsenceControlInput(
            @NotNull(message = "La acción sobre la ausencia es obligatoria.")
            @Pattern(regexp = "CANCEL", message = "La acción sobre la ausencia debe ser CANCEL.") String controlAction) {
    }

    public record RegisterUserInput(
            @NotBlank(message = MSG_USER_ID) @Size(max = 20, message = MSG_USER_ID) String userId,
            @NotBlank(message = MSG_FULL_NAME) @Size(max = 200, message = MSG_FULL_NAME) String fullName,
            @NotBlank(message = MSG_EMAIL) @Size(max = 320, message = MSG_EMAIL)
            @Pattern(regexp = EMAIL, message = MSG_EMAIL) String email,
            @NotNull(message = MSG_ROLE) @Pattern(regexp = ROLE, message = MSG_ROLE) String role,
            @NotBlank(message = MSG_TEAM) @Size(max = 100, message = MSG_TEAM) String team,
            @Size(max = 100, message = MSG_SPECIALTY) String specialty,
            @Size(max = 200, message = MSG_SIGNATURE_REF) String signatureRef,
            List<@NotNull @Valid Absence> absences) {
    }

    public record UpdateUserInput(
            @Pattern(regexp = NOT_BLANK, message = MSG_FULL_NAME) @Size(max = 200, message = MSG_FULL_NAME) String fullName,
            @Pattern(regexp = EMAIL, message = MSG_EMAIL) @Size(max = 320, message = MSG_EMAIL) String email,
            @Pattern(regexp = ROLE, message = MSG_ROLE) String role,
            @Pattern(regexp = NOT_BLANK, message = MSG_TEAM) @Size(max = 100, message = MSG_TEAM) String team,
            @Size(max = 100, message = MSG_SPECIALTY) String specialty,
            @Size(max = 200, message = MSG_SIGNATURE_REF) String signatureRef,
            Boolean activeIndicator) {
    }

    public record UserView(String userId, String fullName, String email, String role, String team,
                           String specialty, String signatureRef, boolean activeIndicator, int currentLoad,
                           List<Absence> absences) {
    }

    public record CurrentUserView(String userId, String fullName, String email, String role, String team,
                                  String specialty, String signatureRef, boolean activeIndicator, int currentLoad,
                                  List<Absence> absences, List<String> permissions, List<String> modules) {
    }

    public record Pagination(int limit, int offset, long totalItems) {
    }

    public record UserPage(Pagination pagination, List<UserView> data) {
    }
}
