package ofju.usuarios.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.usuarios.entity.UserAbsence;

import java.util.List;

@ApplicationScoped
public class UserAbsenceRepository implements PanacheRepositoryBase<UserAbsence, Long> {

    public List<UserAbsence> listByUser(String userId) {
        return list("userId = ?1 order by dateFrom", userId);
    }

    public long deleteByUser(String userId) {
        return delete("userId = ?1", userId);
    }
}
