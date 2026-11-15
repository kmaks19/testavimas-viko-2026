package lt.viko.eif.kmakselis.finalproject.game.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Join entity linking games and genres (many-to-many).
 * Maps to the "game_genre" table.
 *
 * @author kmakselis
 */
@Entity
@Table(name = "game_genre", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"game_id", "genre_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameGenre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long gameGenreId;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @ManyToOne
    @JoinColumn(name = "genre_id", nullable = false)
    private Genre genre;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}