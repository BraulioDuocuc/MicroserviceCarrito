package fullstack2da.cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fullstack2da.cart.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {}
