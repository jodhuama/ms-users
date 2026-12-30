package ofju.usuarios.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.usuarios.entity.RoleAccess;

import java.util.List;

@ApplicationScoped
public class RoleAccessRepository implements PanacheRepositoryBase<RoleAccess, Long> {

    public List<String> activeCodes(String role, String accessType) {
        return find("""
                select a.code from RoleAccess ra join ra.role r join ra.access a
                where ra.activeIndicator = true and r.activeIndicator = true and a.activeIndicator = true
                  and r.code = ?1 and a.accessType = ?2
                order by a.sortOrder, a.code""", role, accessType)
                .project(String.class)
                .list();
    }
}
