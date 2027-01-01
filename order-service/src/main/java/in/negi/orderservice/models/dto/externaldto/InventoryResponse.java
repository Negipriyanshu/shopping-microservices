package in.negi.orderservice.models.dto.externaldto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InventoryResponse {
    
    private String skuCode;
    private Boolean isInStock;
}
