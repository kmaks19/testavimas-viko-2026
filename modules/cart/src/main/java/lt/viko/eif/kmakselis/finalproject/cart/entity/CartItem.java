package lt.viko.eif.kmakselis.finalproject.cart.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lt.viko.eif.kmakselis.finalproject.game.entity.Dlc;
import lt.viko.eif.kmakselis.finalproject.game.entity.Game;
import lt.viko.eif.kmakselis.finalproject.user.entity.ClientProfile;

import java.time.LocalDateTime;

/**
 * Entity representing an item in the shopping cart.
 * Maps to the "cart_item" table. Can hold either a game or a DLC.
 *
 * @author kmakselis
 */
@Entity
@Table(name = "cart_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartItemId;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private ClientProfile client;

    @ManyToOne
    @JoinColumn(name = "game_id")
    private Game game;

    @ManyToOne
    @JoinColumn(name = "dlc_id")
    private Dlc dlc;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt = LocalDateTime.now();
}