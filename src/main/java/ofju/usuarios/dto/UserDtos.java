package ofju.usuarios.dto;

import java.time.LocalDate;
import java.util.List;

public final class UserDtos {

    private UserDtos() {
    }

    public record Absence(LocalDate from, LocalDate to, String reason) {
    }

    public record RegisterUserRequest(String employeeId, String fullName, String email, String role, String team,
                                      String specialty, String signatureRef, List<Absence> absences) {
    }

    public record UpdateUserRequest(String fullName, String email, String role, String team, String specialty,
                                    Boolean isActive, List<Absence> absences) {
    }

    public record UserView(String userId, String fullName, String email, String role, String team, String specialty,
                           boolean isActive, int currentLoad, List<Absence> absences, String rowVersion) {
    }

    public record CurrentUserView(UserView user, List<String> permissions, List<String> modules) {
    }

    public record OpenCase(long processingOrderId, String code) {
    }

    public record ConflictBody(String message, List<OpenCase> openCases) {
    }
}
