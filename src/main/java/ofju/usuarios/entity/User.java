package ofju.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_user")
public class User extends AuditLog{

    @Id
    @Column(name = "user_id", length = 20)
    public String userId;

    @Column(name = "full_name", nullable = false, length = 200)
    public String fullName;

    @Column(name = "email", nullable = false, length = 320)
    public String email;

    @Column(name = "role", nullable = false, length = 20)
    public String role;

    @Column(name = "team", nullable = false, length = 100)
    public String team;

    @Column(name = "specialty", length = 100)
    public String specialty;

    @Column(name = "signature_ref", length = 200)
    public String signatureRef;
}
