package ofju.usuarios.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ofju.usuarios.dto.UserDtos.AbsenceControlInput;
import ofju.usuarios.dto.UserDtos.AbsenceView;
import ofju.usuarios.dto.UserDtos.RegisterAbsenceInput;

import java.util.List;

import static ofju.usuarios.validation.UserRules.MSG_BODY;

public interface UserAbsenceService {
    AbsenceView registerUserAbsence(String userId, @NotNull(message = MSG_BODY) @Valid RegisterAbsenceInput input);
    List<AbsenceView> listUserAbsences(String userId);
    AbsenceView controlUserAbsence(String userId, Integer absenceId, @NotNull(message = MSG_BODY) @Valid AbsenceControlInput input);
}
