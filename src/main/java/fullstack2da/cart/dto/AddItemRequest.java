package fullstack2da.cart.dto;

import lombok.Data;

@Data
public class AddItemRequest {
  private Long obraId;
  private Integer quantity;
}
