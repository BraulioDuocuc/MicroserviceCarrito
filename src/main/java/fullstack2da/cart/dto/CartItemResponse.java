package fullstack2da.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CartItemResponse {
  private Long id;
  private Long obraId;
  private Integer quantity;
}
