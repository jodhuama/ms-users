package ofju.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;




@Entity
@Table(name = "app_user")
public class User {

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

    @Column(name = "is_active", nullable = false)
    public boolean active;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, length = 20)
    public String createdBy;

    @Column(name = "updated_at", nullable = false)
    public LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false, length = 20)
    public String updatedBy;

    @Column(name = "row_ver", insertable = false, updatable = false, columnDefinition = "rowversion")
    public byte[] rowVer;
}
