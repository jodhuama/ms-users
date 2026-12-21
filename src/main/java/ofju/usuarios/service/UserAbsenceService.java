package ofju.usuarios.service;

import jakarta.validation.Valid;
import ofju.usuarios.dto.UserDtos.AbsenceControlInput;
import ofju.usuarios.dto.UserDtos.AbsenceView;
import ofju.usuarios.dto.UserDtos.RegisterAbsenceInput;

import java.util.List;

public interface UserAbsenceService {
    AbsenceView registerUserAbsence(String userId, @Valid RegisterAbsenceInput input);
    List<AbsenceView> listUserAbsences(String userId);
    AbsenceView controlUserAbsence(String userId, Integer absenceId, @Valid AbsenceControlInput input);
}
