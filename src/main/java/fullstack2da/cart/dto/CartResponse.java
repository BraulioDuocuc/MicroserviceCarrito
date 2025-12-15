package fullstack2da.cart.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CartResponse {
  private Long id;
  private String userId;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private List<CartItemResponse> items;
}
