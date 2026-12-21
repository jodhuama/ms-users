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

    public record Filter(String role, String team, String search, boolean active, boolean forDerivation) {
    }

    public PanacheQuery<User> findUsersMatching(Filter f, LocalDate today) {
        StringBuilder q = new StringBuilder("from User u where u.activeIndicator = ?1");
        List<Object> params = new ArrayList<>();
        params.add(f.active());
        if (f.role() != null) {
            params.add(f.role());
            q.append(" and u.role = ?").append(params.size());
        }
        if (f.team() != null) {
            params.add(f.team());
            q.append(" and lower(u.team) = lower(?").append(params.size()).append(")");
        }
        if (f.search() != null) {
            params.add("%" + f.search().toLowerCase() + "%");
            int idx = params.size();
            q.append(" and (lower(u.userId) like ?").append(idx)
                    .append(" or lower(u.fullName) like ?").append(idx).append(")");
        }
        if (f.forDerivation()) {
            params.add(today);
            int idx = params.size();
            q.append(" and not exists (select a.id from UserAbsence a where a.userId = u.userId"
                    + " and a.activeIndicator = true"
                    + " and a.dateFrom <= ?").append(idx).append(" and a.dateTo >= ?").append(idx).append(")");
        }
        q.append(" order by u.userId");
        return find(q.toString(), params.toArray());
    }
}
