package ofju.usuarios.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.usuarios.entity.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, String> {



    public PanacheQuery<User> search(String role, String team, boolean active, boolean forDerivation, LocalDate today) {
        StringBuilder q = new StringBuilder("active = ?1");
        List<Object> params = new ArrayList<>();
        params.add(active);
        if (role != null) {
            params.add(role);
            q.append(" and role = ?").append(params.size());
        }
        if (team != null) {
            params.add(team);
            q.append(" and lower(team) = lower(?").append(params.size()).append(")");
        }
        if (forDerivation) {
            params.add(today);
            int idx = params.size();
            q.append(" and not exists (select a.id from UserAbsence a where a.userId = userId"
                    + " and a.dateFrom <= ?").append(idx).append(" and a.dateTo >= ?").append(idx).append(")");
        }
        q.append(" order by userId");
        return find(q.toString(), params.toArray());
    }
}
