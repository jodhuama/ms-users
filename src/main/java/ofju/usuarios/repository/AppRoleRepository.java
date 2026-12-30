package ofju.usuarios.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.usuarios.entity.AppRole;

import java.util.List;

@ApplicationScoped
public class AppRoleRepository implements PanacheRepositoryBase<AppRole, Long> {

    public List<String> activeCodes() {
        return list("activeIndicator = true order by sortOrder, code").stream()
                .map(role -> role.code)
                .toList();
    }
}
