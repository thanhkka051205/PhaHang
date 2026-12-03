package vn.phahang.phahang.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderLookupRequestDTO {

    @NotBlank(message = "Mã đơn hàng không được để trống")
@   Size(max = 30, message = "Mã đơn hàng không hợp lệ")
    private String orderCode;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Size(max = 10, message = "Số điện thoại không hợp lệ")
    private String receiverPhone;
}