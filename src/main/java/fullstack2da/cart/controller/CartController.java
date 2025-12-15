package fullstack2da.cart.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;

import fullstack2da.cart.dto.AddItemRequest;
import fullstack2da.cart.dto.UpdateItemRequest;
import fullstack2da.cart.dto.CartResponse;
import fullstack2da.cart.dto.CartItemResponse;
import fullstack2da.cart.model.Cart;
import fullstack2da.cart.service.CartService;
import fullstack2da.cart.security.JwtVerifier;

@RestController
@RequestMapping("/api/v1/cart")
@CrossOrigin(origins = {"http://localhost:5173", "http://mainfullstackexamen.s3-website-us-east-1.amazonaws.com", "https://mainfullstackexamen.s3-website-us-east-1.amazonaws.com"})
public class CartController {
  private final CartService service;
  private final JwtVerifier auth;

  public CartController(CartService service, JwtVerifier auth) {
    this.service = service;
    this.auth = auth;
  }

  @PostMapping
  public ResponseEntity<CartResponse> create(@RequestHeader(name = "Authorization", required = false) String authHeader) {
    try {
      String userEmail = auth.getEmail(authHeader);
      Cart c = service.create(userEmail);
    CartResponse dto = new CartResponse(
      c.getId(), c.getUserId(), c.getCreatedAt(), c.getUpdatedAt(),
      java.util.Collections.emptyList()
    );
    return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
  }

  @GetMapping("/{id}")
  public ResponseEntity<CartResponse> get(@PathVariable("id") Long id, @RequestHeader(name = "Authorization", required = false) String authHeader) {
    try {
      Cart c = service.get(id);
      try { String email = auth.getEmail(authHeader); if (!email.equals(c.getUserId())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); } catch (Exception ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); }
      CartResponse dto = new CartResponse(
        c.getId(), c.getUserId(), c.getCreatedAt(), c.getUpdatedAt(),
        c.getItems().stream().map(i -> new CartItemResponse(i.getId(), i.getObraId(), i.getQuantity())).collect(Collectors.toList())
      );
      return ResponseEntity.ok(dto);
    } catch (Exception e) {
      return ResponseEntity.notFound().build();
    }
  }

  @PostMapping("/{id}/items")
  public ResponseEntity<CartResponse> addItem(@PathVariable("id") Long id, @RequestBody AddItemRequest req, @RequestHeader(name = "Authorization", required = false) String authHeader) {
    try {
      Cart c = service.get(id);
      try { String email = auth.getEmail(authHeader); if (!email.equals(c.getUserId())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); } catch (Exception ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); }
      c = service.addItem(id, req);
      CartResponse dto = new CartResponse(
        c.getId(), c.getUserId(), c.getCreatedAt(), c.getUpdatedAt(),
        c.getItems().stream().map(i -> new CartItemResponse(i.getId(), i.getObraId(), i.getQuantity())).collect(Collectors.toList())
      );
      return ResponseEntity.ok(dto);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @PutMapping("/{id}/items/{itemId}")
  public ResponseEntity<CartResponse> updateItem(@PathVariable("id") Long id, @PathVariable("itemId") Long itemId, @RequestBody UpdateItemRequest req, @RequestHeader(name = "Authorization", required = false) String authHeader) {
    try {
      Cart c = service.get(id);
      try { String email = auth.getEmail(authHeader); if (!email.equals(c.getUserId())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); } catch (Exception ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); }
      c = service.updateItem(id, itemId, req);
      CartResponse dto = new CartResponse(
        c.getId(), c.getUserId(), c.getCreatedAt(), c.getUpdatedAt(),
        c.getItems().stream().map(i -> new CartItemResponse(i.getId(), i.getObraId(), i.getQuantity())).collect(Collectors.toList())
      );
      return ResponseEntity.ok(dto);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @DeleteMapping("/{id}/items/{itemId}")
  public ResponseEntity<?> removeItem(@PathVariable("id") Long id, @PathVariable("itemId") Long itemId, @RequestHeader(name = "Authorization", required = false) String authHeader) {
    try {
      Cart c = service.get(id);
      try { String email = auth.getEmail(authHeader); if (!email.equals(c.getUserId())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); } catch (Exception ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); }
      service.removeItem(id, itemId);
      return ResponseEntity.noContent().build();
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @DeleteMapping("/{id}/clear")
  public ResponseEntity<?> clear(@PathVariable("id") Long id, @RequestHeader(name = "Authorization", required = false) String authHeader) {
    try {
      Cart c = service.get(id);
      try { String email = auth.getEmail(authHeader); if (!email.equals(c.getUserId())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); } catch (Exception ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); }
      service.clear(id);
      return ResponseEntity.noContent().build();
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @PostMapping("/{id}/checkout")
  public ResponseEntity<CartResponse> checkout(@PathVariable("id") Long id, @RequestHeader(name = "Authorization", required = false) String authHeader) {
    try {
      Cart c = service.get(id);
      try { String email = auth.getEmail(authHeader); if (!email.equals(c.getUserId())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); } catch (Exception ex) { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); }
      c = service.checkout(id, authHeader);
      CartResponse dto = new CartResponse(
        c.getId(), c.getUserId(), c.getCreatedAt(), c.getUpdatedAt(),
        c.getItems().stream().map(i -> new CartItemResponse(i.getId(), i.getObraId(), i.getQuantity())).collect(Collectors.toList())
      );
      return ResponseEntity.ok(dto);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }
}
