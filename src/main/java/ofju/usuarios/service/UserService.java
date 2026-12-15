package ofju.usuarios.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import ofju.usuarios.client.OpenCasesClient;
import ofju.usuarios.constant.UserRole;
import ofju.usuarios.dto.PageResponse;
import ofju.usuarios.dto.UserDtos.Absence;
import ofju.usuarios.dto.UserDtos.ConflictBody;
import ofju.usuarios.dto.UserDtos.CurrentUserView;
import ofju.usuarios.dto.UserDtos.OpenCase;
import ofju.usuarios.dto.UserDtos.RegisterUserRequest;
import ofju.usuarios.dto.UserDtos.UpdateUserRequest;
import ofju.usuarios.dto.UserDtos.UserView;
import ofju.usuarios.entity.User;
import ofju.usuarios.entity.UserAbsence;
import ofju.usuarios.exception.ApiException;
import ofju.usuarios.exception.ConflictException;
import ofju.usuarios.repository.UserAbsenceRepository;
import ofju.usuarios.repository.UserRepository;
import ofju.usuarios.util.RowVersion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserService {

    static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Inject
    UserRepository users;
    @Inject
    UserAbsenceRepository absences;
    @Inject
    OpenCasesClient openCases;
    @Inject
    EntityManager em;

    @Transactional
    public UserView register(RegisterUserRequest r, String actor) {
        String userId = requireText(r.employeeId(), 20, "La matrícula es obligatoria (máximo 20 caracteres).");
        if (users.findByIdOptional(userId).isPresent()) {
            throw ApiException.badRequest("La matrícula ya está registrada.");
        }
        User u = new User();
        u.userId = userId;
        u.fullName = requireText(r.fullName(), 200, "El nombre completo es obligatorio (máximo 200 caracteres).");
        u.email = requireEmail(r.email());
        u.role = requireRole(r.role());
        u.team = requireText(r.team(), 100, "El equipo es obligatorio (máximo 100 caracteres).");
        u.specialty = optional(r.specialty(), 100, "La especialidad supera 100 caracteres.");
        u.signatureRef = optional(r.signatureRef(), 200, "La referencia de firma supera 200 caracteres.");
        u.active = true;
        LocalDateTime now = LocalDateTime.now();
        u.createdAt = now;
        u.createdBy = actor;
        u.updatedAt = now;
        u.updatedBy = actor;
        users.persist(u);
        replaceAbsences(u.userId, r.absences());
        em.flush();
        em.refresh(u);
        return view(u);
    }

    @Transactional
    public PageResponse<UserView> list(String role, String team, boolean active, boolean forDerivation,
                                       Integer page, Integer pageSize) {
        if (role != null) {
            requireRole(role);
        }
        return PageResponse.of(users.search(role, team, active, forDerivation, LocalDate.now()), page, pageSize, this::view);
    }

    @Transactional
    public UserView get(String userId) {
        return view(find(userId));
    }




    @Transactional
    public UserView update(String userId, String ifMatch, UpdateUserRequest r, String actor) {
        User u = find(userId);
        RowVersion.check(ifMatch, u.rowVer);
        if (r.fullName() != null) {
            u.fullName = requireText(r.fullName(), 200, "El nombre completo supera 200 caracteres.");
        }
        if (r.email() != null) {
            u.email = requireEmail(r.email());
        }
        if (r.role() != null) {
            u.role = requireRole(r.role());
        }
        if (r.team() != null) {
            u.team = requireText(r.team(), 100, "El equipo supera 100 caracteres.");
        }
        if (r.specialty() != null) {
            u.specialty = optional(r.specialty(), 100, "La especialidad supera 100 caracteres.");
        }
        if (Boolean.FALSE.equals(r.isActive()) && u.active) {
            List<OpenCase> open = openCases.openCasesOf(u.userId);
            if (!open.isEmpty()) {
                throw new ConflictException(new ConflictBody(
                        "El usuario tiene casos en atención y no puede inactivarse.", open));
            }
        }
        if (r.isActive() != null) {
            u.active = r.isActive();
        }
        if (r.absences() != null) {
            replaceAbsences(u.userId, r.absences());
        }
        u.updatedAt = LocalDateTime.now();
        u.updatedBy = actor;
        em.flush();
        em.refresh(u);
        return view(u);
    }

    @Transactional
    public CurrentUserView me(String userId) {
        User u = users.findByIdOptional(userId)
                .orElseThrow(() -> ApiException.notFound("No existe el usuario de la sesión."));
        return new CurrentUserView(view(u), List.of(), List.of());
    }

    private User find(String userId) {
        return users.findByIdOptional(userId).orElseThrow(() -> ApiException.notFound("No existe el usuario."));
    }

    private void replaceAbsences(String userId, List<Absence> list) {
        if (list == null) {
            return;
        }
        for (Absence a : list) {
            if (a.from() == null || a.to() == null || a.from().isAfter(a.to())) {
                throw ApiException.badRequest("Una ausencia tiene fechas inválidas (desde debe ser anterior o igual a hasta).");
            }
        }
        absences.deleteByUser(userId);
        for (Absence a : list) {
            UserAbsence e = new UserAbsence();
            e.userId = userId;
            e.dateFrom = a.from();
            e.dateTo = a.to();
            e.reason = a.reason();
            absences.persist(e);
        }
    }

    private UserView view(User u) {
        int load = openCases.openCasesOf(u.userId).size();
        List<Absence> list = new ArrayList<>();
        for (UserAbsence a : absences.listByUser(u.userId)) {
            list.add(new Absence(a.dateFrom, a.dateTo, a.reason));
        }
        return new UserView(u.userId, u.fullName, u.email, u.role, u.team, u.specialty, u.active, load, list,
                RowVersion.etag(u.rowVer));
    }

    static String requireText(String value, int max, String message) {
        if (value == null || value.isBlank() || value.trim().length() > max) {
            throw ApiException.badRequest(message);
        }
        return value.trim();
    }

    static String optional(String value, int max, String message) {
        if (value == null) {
            return null;
        }
        if (value.trim().length() > max) {
            throw ApiException.badRequest(message);
        }
        return value.trim();
    }

    static String requireEmail(String value) {
        if (value == null || value.trim().length() > 320 || !EMAIL.matcher(value.trim()).matches()) {
            throw ApiException.badRequest("El correo no tiene un formato válido.");
        }
        return value.trim();
    }

    static String requireRole(String role) {
        if (role == null || !UserRole.ALL.contains(role)) {
            throw ApiException.badRequest("El rol no es válido. Valores permitidos: " + String.join(", ", UserRole.ALL) + ".");
        }
        return role;
    }
}
