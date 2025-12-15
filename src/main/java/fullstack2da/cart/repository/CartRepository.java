package fullstack2da.cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fullstack2da.cart.model.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {}
