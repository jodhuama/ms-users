package ofju.usuarios.service;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ofju.usuarios.validation.UserRules;

public record UserListCriteria(
        @Pattern(regexp = UserRules.ROLE, message = UserRules.MSG_ROLE) String role,
        @Size(max = 100, message = "El equipo supera 100 caracteres.") String team,
        @Pattern(regexp = UserRules.SEARCH, message = UserRules.MSG_SEARCH) String search,
        boolean active,
        boolean forDerivation,
        @Min(value = 1, message = UserRules.MSG_LIMIT) @Max(value = 50, message = UserRules.MSG_LIMIT) int limit,
        @Min(value = 0, message = UserRules.MSG_OFFSET) @Max(value = 10000, message = UserRules.MSG_OFFSET) int offset) {
}
