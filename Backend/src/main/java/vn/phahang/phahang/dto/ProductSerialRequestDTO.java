package vn.phahang.phahang.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductSerialRequestDTO {
    private Integer variantId;
    private List<String> serialNumbers;
}
