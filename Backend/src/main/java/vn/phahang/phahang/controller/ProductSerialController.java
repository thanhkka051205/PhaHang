package vn.phahang.phahang.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import vn.phahang.phahang.domain.ProductSerial;
import vn.phahang.phahang.dto.ProductSerialRequestDTO;
import vn.phahang.phahang.dto.ProductSerialResponseDTO;
import vn.phahang.phahang.service.ProductSerialService;

@RestController
@RequestMapping("/api/admin/product-serials")
public class ProductSerialController {
    private final ProductSerialService serialService;
    public ProductSerialController(ProductSerialService serialService) {
        this.serialService = serialService;
    }


    // Admin nhập seri trực tiếp vào đơn hàng
    // POST /api/admin/product-serials/assign-manual/{orderItemId}
    @PostMapping("/assign-manual/{orderItemId}")
    public ResponseEntity<ProductSerialResponseDTO> assignSerialManually(
            @PathVariable Integer orderItemId,
            @RequestBody Map<String, String> request) {

        ProductSerial serial = serialService.assignSerialManually(
                orderItemId,
                request.get("serialNo")
        );

        return ResponseEntity.ok(convertToDTO(serial));
    }

    // Chuyển ProductSerial sang ProductSerialResponseDTO
    private ProductSerialResponseDTO convertToDTO(ProductSerial serial) {
        ProductSerialResponseDTO dto = new ProductSerialResponseDTO();
        dto.setSerialId(serial.getSerialId());
        dto.setVariantId(serial.getProductVariant().getVariantId());
        dto.setSerialNo(serial.getSerialNo());
        dto.setStatus(serial.getStatus());
        dto.setCreatedAt(serial.getCreatedAt());

        return dto;
    }
}
