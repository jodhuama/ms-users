package ofju.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "app_user_absence")
public class UserAbsence extends AuditLog{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "absence_id")
    public Long id;

    @Column(name = "user_id", nullable = false, length = 20)
    public String userId;

    @Column(name = "date_from", nullable = false)
    public LocalDate dateFrom;

    @Column(name = "date_to", nullable = false)
    public LocalDate dateTo;

    @Column(name = "reason", length = 200)
    public String reason;
}
