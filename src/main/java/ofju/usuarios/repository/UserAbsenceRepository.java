package ofju.usuarios.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.usuarios.entity.UserAbsence;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class UserAbsenceRepository implements PanacheRepositoryBase<UserAbsence, Long> {

    public List<UserAbsence> listByUser(String userId) {
        return list("userId = ?1 order by dateFrom", userId);
    }

    public List<UserAbsence> findActiveOverlapping(String userId, LocalDate from, LocalDate to) {
        return list("userId = ?1 and activeIndicator = true and dateFrom <= ?3 and dateTo >= ?2", userId, from, to);
    }
}
