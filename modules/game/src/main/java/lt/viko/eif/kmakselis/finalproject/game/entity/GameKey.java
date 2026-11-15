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
 * Entity representing an activation key for a game.
 * Maps to the "game_key" table.
 *
 * @author kmakselis
 */
@Entity
@Table(name = "game_key")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long gameKeyId;

    @Column(name = "key_value", nullable = false, unique = true, length = 100)
    private String keyValue;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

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