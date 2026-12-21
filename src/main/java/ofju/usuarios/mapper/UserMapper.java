package ofju.usuarios.mapper;

import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ofju.usuarios.dto.UserDtos.Absence;
import ofju.usuarios.dto.UserDtos.AbsenceView;
import ofju.usuarios.dto.UserDtos.CurrentUserView;
import ofju.usuarios.dto.UserDtos.UserView;
import ofju.usuarios.entity.User;
import ofju.usuarios.entity.UserAbsence;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.CDI)
public interface UserMapper {

    @Mapping(target = "activeIndicator", source = "user.activeIndicator")
    @Mapping(target = "currentLoad", source = "currentLoad")
    @Mapping(target = "absences", source = "absences")
    UserView toView(User user, int currentLoad, List<UserAbsence> absences);

    @Mapping(target = "activeIndicator", source = "user.activeIndicator")
    @Mapping(target = "currentLoad", source = "currentLoad")
    @Mapping(target = "absences", source = "absences")
    @Mapping(target = "permissions", source = "permissions")
    @Mapping(target = "modules", source = "modules")
    CurrentUserView toCurrentView(User user, int currentLoad, List<UserAbsence> absences,
                                  List<String> permissions, List<String> modules);

    @Mapping(target = "from", source = "dateFrom")
    @Mapping(target = "to", source = "dateTo")
    Absence toAbsence(UserAbsence absence);

    default AbsenceView toAbsenceView(UserAbsence absence) {
        return new AbsenceView(Math.toIntExact(absence.id), absence.dateFrom, absence.dateTo, absence.reason,
                absence.activeIndicator);
    }
}
