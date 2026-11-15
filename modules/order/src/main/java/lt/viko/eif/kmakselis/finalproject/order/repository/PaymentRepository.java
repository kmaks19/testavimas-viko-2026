package lt.viko.eif.kmakselis.finalproject.order.repository;

import lt.viko.eif.kmakselis.finalproject.order.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrder_OrderId(Long orderId);
}
