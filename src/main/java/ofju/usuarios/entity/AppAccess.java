package ofju.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "app_access",
        uniqueConstraints = @UniqueConstraint(name = "UQ_app_access_code", columnNames = {"access_type", "code"}))
public class AppAccess extends AuditLog {

    public static final String MODULE = "MODULE";
    public static final String PERMISSION = "PERMISSION";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "access_id")
    public Long id;

    @Column(name = "access_type", nullable = false, length = 10)
    public String accessType;

    @Column(name = "code", nullable = false, length = 40)
    public String code;

    @Column(name = "name", nullable = false, length = 120)
    public String name;

    @Column(name = "sort_order", nullable = false)
    public Integer sortOrder;
}
