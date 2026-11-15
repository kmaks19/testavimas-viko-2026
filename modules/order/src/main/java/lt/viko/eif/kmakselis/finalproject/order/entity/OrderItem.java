package lt.viko.eif.kmakselis.finalproject.order.entity;

import lt.viko.eif.kmakselis.finalproject.game.entity.GameKey;
import lt.viko.eif.kmakselis.finalproject.game.entity.DlcKey;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Entity for a single item within an order.
 * Links to a game key or DLC key. Maps to "order_item" table.
 *
 * @author kmakselis
 */
@Entity
@Table(name = "order_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderItemId;

    @ManyToOne
    @JoinColumn(
            name = "order_id",
            nullable = false
    )
    private Order order;

    @ManyToOne
    @JoinColumn(name = "game_key_id")
    private GameKey gameKey;

    @ManyToOne
    @JoinColumn(name = "dlc_key_id")
    private DlcKey dlcKey;

    @Column(name = "purchase_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal purchasePrice;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
