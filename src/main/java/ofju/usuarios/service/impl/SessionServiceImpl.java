package ofju.usuarios.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.usuarios.client.OpenCasesGateway;
import ofju.usuarios.constant.RoleAccess;
import ofju.usuarios.dto.UserDtos.CurrentUserView;
import ofju.usuarios.entity.User;
import ofju.usuarios.entity.UserAbsence;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.mapper.UserMapper;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import ofju.usuarios.service.SessionService;

import java.util.List;

@ApplicationScoped
public class SessionServiceImpl implements SessionService {

    @Inject
    UserRepository users;
    @Inject
    UserAbsenceRepository absences;
    @Inject
    OpenCasesGateway openCases;
    @Inject
    UserMapper mapper;

    @Override
    @Transactional
    public CurrentUserView getCurrentUser(String userId) {
        User u = users.findByIdOptional(userId)
                .orElseThrow(() -> ApiException.notFound("No existe el usuario de la sesión."));
        int load = openCases.workloadOf(userId);
        RoleAccess access = RoleAccess.of(u.role);
        return mapper.toCurrentView(u, load, findActiveAbsences(userId), access.permissions(), access.modules());
    }

    private List<UserAbsence> findActiveAbsences(String userId) {
        return absences.listByUser(userId).stream()
                .filter(a -> a.activeIndicator)
                .toList();
    }
}
