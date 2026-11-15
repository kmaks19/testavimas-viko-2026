package lt.viko.eif.kmakselis.finalproject.cart.repository;

import lt.viko.eif.kmakselis.finalproject.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByClient_ClientId(Long clientId);
    void deleteByClient_ClientId(Long clientId);
}
