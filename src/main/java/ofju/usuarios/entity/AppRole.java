package ofju.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "app_role", uniqueConstraints = @UniqueConstraint(name = "UQ_app_role_code", columnNames = "code"))
public class AppRole extends AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    public Long id;

    @Column(name = "code", nullable = false, length = 20)
    public String code;

    @Column(name = "name", nullable = false, length = 120)
    public String name;

    @Column(name = "sort_order", nullable = false)
    public Integer sortOrder;
}
