package vn.phahang.phahang.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductSerialResponseDTO {
    private Integer serialId;
    private Integer variantId;
    private String serialNo;
    private String status;
    private LocalDateTime createdAt;
}
