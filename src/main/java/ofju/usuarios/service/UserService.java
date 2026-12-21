package ofju.usuarios.service;

import jakarta.validation.Valid;
import ofju.usuarios.dto.UserDtos.RegisterUserInput;
import ofju.usuarios.dto.UserDtos.UpdateUserInput;
import ofju.usuarios.dto.UserDtos.UserPage;
import ofju.usuarios.dto.UserDtos.UserView;

public interface UserService {
    UserView registerUser(@Valid RegisterUserInput input);
    UserPage listUsers(@Valid UserListCriteria criteria);
    UserView getUser(String userId);
    UserView updateUser(String userId, @Valid UpdateUserInput input);
}
