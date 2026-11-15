package lt.viko.eif.kmakselis.finalproject.order.repository;

import lt.viko.eif.kmakselis.finalproject.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder_OrderId(Long orderId);
}
