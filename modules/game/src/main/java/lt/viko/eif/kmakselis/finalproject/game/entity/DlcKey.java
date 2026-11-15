package lt.viko.eif.kmakselis.finalproject.game.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entity representing an activation key for a DLC.
 * Maps to the "dlc_key" table.
 *
 * @author kmakselis
 */
@Entity
@Table(name = "dlc_key")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DlcKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long dlcKeyId;

    @Column(name = "key_value", nullable = false, unique = true, length = 100)
    private String keyValue;

    @ManyToOne
    @JoinColumn(name = "dlc_id", nullable = false)
    private Dlc dlc;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "key_status")
    private KeyStatus status = KeyStatus.available;

    @Column(name = "sold_at")
    private LocalDateTime soldAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}