package vn.phahang.phahang.dto;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemResponseDTO {
    private Integer orderItemId;
    private Integer variantId;
    private Integer productId;
    private String productName;
<<<<<<< HEAD
=======
    private Boolean trackSerial;
    private String image;
>>>>>>> 41bf2f7 (Update Backend)
    private String spec;
    private String color;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private String serialNo;
}