package ofju.usuarios.service.impl;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.usuarios.client.OpenCase;
import ofju.usuarios.client.OpenCasesGateway;
import ofju.usuarios.dto.ErrorDtos.ExceptionDetail;
import ofju.usuarios.dto.UserDtos.Absence;
import ofju.usuarios.dto.UserDtos.Pagination;
import ofju.usuarios.dto.UserDtos.RegisterAbsenceInput;
import ofju.usuarios.dto.UserDtos.RegisterUserInput;
import ofju.usuarios.dto.UserDtos.UpdateUserInput;
import ofju.usuarios.dto.UserDtos.UserPage;
import ofju.usuarios.dto.UserDtos.UserView;
import ofju.usuarios.entity.User;
import ofju.usuarios.entity.UserAbsence;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.mapper.UserMapper;
import ofju.usuarios.repository.AppRoleRepository;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import ofju.usuarios.service.UserAbsenceService;
import ofju.usuarios.service.UserListCriteria;
import ofju.usuarios.service.UserService;
import ofju.usuarios.util.Texts;
import ofju.usuarios.validation.UserRules;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class UserServiceImpl implements UserService {

    @Inject
    UserRepository users;
    @Inject
    UserAbsenceRepository absences;
    @Inject
    AppRoleRepository roles;
    @Inject
    UserAbsenceService userAbsences;
    @Inject
    OpenCasesGateway openCases;
    @Inject
    UserMapper mapper;

    @Override
    @Transactional
    public UserView registerUser(RegisterUserInput input) {
        String userId = Texts.trimToNull(input.userId());
        if (users.findByIdOptional(userId).isPresent()) {
            throw ApiException.conflict("La matrícula ya está registrada.", List.of(new ExceptionDetail(
                    "MATRICULA_DUPLICADA", "Ya existe un usuario con la matrícula " + userId + ".", "userId", null)));
        }
        ensureValidRole(input.role());
        User u = new User();
        u.userId = userId;
        u.fullName = Texts.trimToNull(input.fullName());
        u.email = Texts.trimToNull(input.email());
        u.role = input.role();
        u.team = Texts.trimToNull(input.team());
        u.specialty = Texts.trimToNull(input.specialty());
        u.signatureRef = Texts.trimToNull(input.signatureRef());
        u.activeIndicator = true;
        users.persist(u);
        if (input.absences() != null) {
            for (Absence a : input.absences()) {
                userAbsences.registerUserAbsence(userId, new RegisterAbsenceInput(a.from(), a.to(), a.reason()));
            }
        }
        return toUserView(u, 0);
    }

    @Override
    @Transactional
    public UserPage listUsers(UserListCriteria c) {
        if (c.role() != null) {
            ensureValidRole(c.role());
        }
        PanacheQuery<User> query = users.findUsersMatching(
                new UserRepository.Filter(c.role(), c.team(), c.search(), c.active(), c.forDerivation()),
                LocalDate.now());
        long total = query.count();
        Map<String, Integer> workload = openCases.countOpenCasesByUserOrEmpty();
        List<UserView> data = query.range(c.offset(), c.offset() + c.limit() - 1).list().stream()
                .map(u -> toUserView(u, workload.getOrDefault(u.userId, 0)))
                .toList();
        return new UserPage(new Pagination(c.limit(), c.offset(), total), data);
    }

    @Override
    @Transactional
    public UserView retrieveUser(String userId) {
        return toUserViewWithWorkload(loadUserOrThrow(userId));
    }

    @Override
    @Transactional
    public UserView updateUser(String userId, UpdateUserInput input) {
        User u = loadUserOrThrow(userId);
        if (input.fullName() != null) {
            u.fullName = Texts.trimToNull(input.fullName());
        }
        if (input.email() != null) {
            u.email = Texts.trimToNull(input.email());
        }
        if (input.role() != null) {
            ensureValidRole(input.role());
            u.role = input.role();
        }
        if (input.team() != null) {
            u.team = Texts.trimToNull(input.team());
        }
        if (input.specialty() != null) {
            u.specialty = Texts.trimToNull(input.specialty());
        }
        if (input.signatureRef() != null) {
            u.signatureRef = Texts.trimToNull(input.signatureRef());
        }
        if (Boolean.FALSE.equals(input.activeIndicator()) && u.activeIndicator) {
            ensureNoOpenCases(u.userId);
        }
        if (input.activeIndicator() != null) {
            u.activeIndicator = input.activeIndicator();
        }
        return toUserViewWithWorkload(u);
    }

    private User loadUserOrThrow(String userId) {
        return users.findByIdOptional(userId)
                .orElseThrow(() -> ApiException.notFound("No existe el usuario."));
    }

    private void ensureValidRole(String role) {
        List<String> allowed = roles.activeCodes();
        if (!allowed.contains(role)) {
            String message = UserRules.MSG_ROLE_NOT_VALID + String.join(", ", allowed) + ".";
            throw new ApiException(400, message, List.of(new ExceptionDetail("ROL_NO_VALIDO", message, "role", null)));
        }
    }

    private void ensureNoOpenCases(String userId) {
        List<OpenCase> open = openCases.findOpenCases(userId);
        if (!open.isEmpty()) {
            throw ApiException.conflict("El usuario tiene casos en atención y no puede inactivarse.",
                    open.stream()
                            .map(c -> new ExceptionDetail("CASO_EN_ATENCION",
                                    "Caso en atención asignado al usuario: " + c.code() + ".",
                                    "activeIndicator", null))
                            .toList());
        }
    }

    private List<UserAbsence> retrieveActiveAbsences(String userId) {
        return absences.listByUser(userId).stream()
                .filter(a -> a.activeIndicator)
                .toList();
    }

    private UserView toUserViewWithWorkload(User u) {
        return toUserView(u, openCases.countOpenCasesOrZero(u.userId));
    }

    private UserView toUserView(User u, int load) {
        return mapper.toView(u, load, retrieveActiveAbsences(u.userId));
    }
}
