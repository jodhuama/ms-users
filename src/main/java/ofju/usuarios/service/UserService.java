package ofju.usuarios.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ofju.usuarios.dto.UserDtos.RegisterUserInput;
import ofju.usuarios.dto.UserDtos.UpdateUserInput;
import ofju.usuarios.dto.UserDtos.UserPage;
import ofju.usuarios.dto.UserDtos.UserView;

import static ofju.usuarios.validation.UserRules.MSG_BODY;

public interface UserService {
    UserView registerUser(@NotNull(message = MSG_BODY) @Valid RegisterUserInput input);
    UserPage listUsers(@Valid UserListCriteria criteria);
    UserView retrieveUser(String userId);
    UserView updateUser(String userId, @NotNull(message = MSG_BODY) @Valid UpdateUserInput input);
}
