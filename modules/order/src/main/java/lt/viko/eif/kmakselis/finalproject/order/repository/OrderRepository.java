package lt.viko.eif.kmakselis.finalproject.order.repository;

import lt.viko.eif.kmakselis.finalproject.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClient_ClientId(Long clientId);
}
