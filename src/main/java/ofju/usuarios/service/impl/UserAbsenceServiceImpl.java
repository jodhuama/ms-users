package ofju.usuarios.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.usuarios.dto.ErrorDtos.ExceptionDetail;
import ofju.usuarios.dto.UserDtos.AbsenceControlInput;
import ofju.usuarios.dto.UserDtos.AbsenceView;
import ofju.usuarios.dto.UserDtos.RegisterAbsenceInput;
import ofju.usuarios.entity.User;
import ofju.usuarios.entity.UserAbsence;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.mapper.UserMapper;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import ofju.usuarios.service.UserAbsenceService;
import ofju.usuarios.util.Texts;
import ofju.usuarios.validation.UserRules;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class UserAbsenceServiceImpl implements UserAbsenceService {

    @Inject
    UserRepository users;
    @Inject
    UserAbsenceRepository absences;
    @Inject
    UserMapper mapper;

    @Override
    @Transactional
    public AbsenceView registerUserAbsence(String userId, RegisterAbsenceInput input) {
        User u = loadUserOrThrow(userId);
        ensureUserActive(u);
        return mapper.toAbsenceView(createAbsence(userId, input.from(), input.to(), input.reason()));
    }

    @Override
    @Transactional
    public List<AbsenceView> listUserAbsences(String userId) {
        loadUserOrThrow(userId);
        return absences.listByUser(userId).stream()
                .map(mapper::toAbsenceView)
                .toList();
    }

    @Override
    @Transactional
    public AbsenceView cancelUserAbsence(String userId, Integer absenceId, AbsenceControlInput input) {
        loadUserOrThrow(userId);
        System.out.println(absenceId.longValue());
        System.out.println(userId);
        UserAbsence a = absences.findByIdOptional(absenceId.longValue())
                .filter(x -> userId.equals(x.userId))
                .orElseThrow(() -> ApiException.notFound("No existe la ausencia."));
        if (!a.activeIndicator) {
            throw ApiException.conflict("La ausencia ya está anulada.", List.of(new ExceptionDetail(
                    "AUSENCIA_ANULADA", "La ausencia " + absenceId + " ya fue anulada.", "absenceId", null)));
        }
        a.activeIndicator = false;
        return mapper.toAbsenceView(a);
    }

    private User loadUserOrThrow(String userId) {
        return users.findByIdOptional(userId)
                .orElseThrow(() -> ApiException.notFound("No existe el usuario."));
    }

    private void ensureUserActive(User u) {
        if (!u.activeIndicator) {
            throw ApiException.conflict("El usuario está inactivo y no puede registrar ausencias.", List.of(
                    new ExceptionDetail("USUARIO_INACTIVO", "El usuario " + u.userId + " está inactivo.", "userId", null)));
        }
    }

    private UserAbsence createAbsence(String userId, LocalDate from, LocalDate to, String reason) {
        if (from != null && to != null && from.isAfter(to)) {
            throw ApiException.badRequest(UserRules.MSG_ABSENCE_ORDER);
        }
        if (!absences.findActiveOverlapping(userId, from, to).isEmpty()) {
            throw ApiException.conflict("La ausencia se cruza con una ausencia vigente.", List.of(new ExceptionDetail(
                    "AUSENCIA_SOLAPADA", "Ya existe una ausencia vigente que se cruza con el rango " + from + " a " + to + ".",
                    "from", null)));
        }
        UserAbsence e = new UserAbsence();
        e.userId = userId;
        e.dateFrom = from;
        e.dateTo = to;
        e.reason = Texts.trimToNull(reason);
        e.activeIndicator = true;
        absences.persist(e);
        return e;
    }
}
