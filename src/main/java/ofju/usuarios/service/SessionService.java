package ofju.usuarios.service;

import ofju.usuarios.dto.UserDtos.CurrentUserView;

public interface SessionService {
    CurrentUserView retrieveCurrentUser(String userId);
}
