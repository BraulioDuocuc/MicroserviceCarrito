package fullstack2da.cart.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import fullstack2da.cart.dto.AddItemRequest;
import fullstack2da.cart.dto.UpdateItemRequest;
import fullstack2da.cart.model.Cart;
import fullstack2da.cart.model.CartItem;
import fullstack2da.cart.repository.CartItemRepository;
import fullstack2da.cart.repository.CartRepository;

@Service
@Transactional
public class CartService {
  private final CartRepository carts;
  private final CartItemRepository items;
  private final RestTemplate http = new RestTemplate();
  private final String obrasBaseUrl = "http://localhost:8081/api/v1/obras";

  public CartService(CartRepository carts, CartItemRepository items) {
    this.carts = carts;
    this.items = items;
  }

  public Cart create(String userId) {
    Cart c = new Cart();
    c.setUserId(userId);
    c.setCreatedAt(LocalDateTime.now());
    c.setUpdatedAt(LocalDateTime.now());
    return carts.save(c);
  }

  public Cart get(Long id) {
    return carts.findById(id).orElseThrow(() -> new RuntimeException("not_found"));
  }

  public Cart addItem(Long cartId, AddItemRequest req) {
    Cart c = get(cartId);
    CartItem it = new CartItem();
    it.setCart(c);
    it.setObraId(req.getObraId());
    it.setQuantity(req.getQuantity());
    items.save(it);
    c.setUpdatedAt(LocalDateTime.now());
    return c;
  }

  public Cart updateItem(Long cartId, Long itemId, UpdateItemRequest req) {
    Cart c = get(cartId);
    CartItem it = items.findById(itemId).orElseThrow(() -> new RuntimeException("not_found"));
    if (!it.getCart().getId().equals(cartId)) throw new RuntimeException("mismatch");
    it.setQuantity(req.getQuantity());
    items.save(it);
    c.setUpdatedAt(LocalDateTime.now());
    return c;
  }

  public void removeItem(Long cartId, Long itemId) {
    CartItem it = items.findById(itemId).orElseThrow(() -> new RuntimeException("not_found"));
    if (!it.getCart().getId().equals(cartId)) throw new RuntimeException("mismatch");
    items.delete(it);
  }

  public void clear(Long cartId) {
    Cart c = get(cartId);
    List<CartItem> list = c.getItems();
    items.deleteAll(list);
    c.setUpdatedAt(LocalDateTime.now());
    carts.save(c);
  }

  public Cart checkout(Long cartId, String authHeader) {
    Cart c = get(cartId);
    for (CartItem it : c.getItems()) {
      adjustStock(it.getObraId(), it.getQuantity(), true, authHeader);
    }
    items.deleteAll(c.getItems());
    c.getItems().clear();
    c.setUpdatedAt(LocalDateTime.now());
    return c;
  }

  private void adjustStock(Long obraId, int quantity, boolean decrement, String authHeader) {
    String action = decrement ? "decrement" : "increment";
    String url = obrasBaseUrl + "/" + obraId + "/stock/" + action + "?quantity=" + quantity;
    try {
      org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
      if (authHeader != null) headers.set("Authorization", authHeader);
      org.springframework.http.HttpEntity<Void> entity = new org.springframework.http.HttpEntity<>(null, headers);
      ResponseEntity<Void> resp = http.exchange(url, org.springframework.http.HttpMethod.POST, entity, Void.class);
      if (!resp.getStatusCode().is2xxSuccessful()) throw new RuntimeException("stock");
    } catch (HttpClientErrorException e) {
      throw new RuntimeException("stock");
    } catch (RestClientException e) {
      throw new RuntimeException("obras");
    }
  }
}
