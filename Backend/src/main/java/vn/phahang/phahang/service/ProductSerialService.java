package vn.phahang.phahang.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.phahang.phahang.domain.OrderItem;
import vn.phahang.phahang.domain.ProductSerial;
import vn.phahang.phahang.domain.ProductVariant;
import vn.phahang.phahang.repository.OrderItemRepository;
import vn.phahang.phahang.repository.ProductSerialRepository;
import vn.phahang.phahang.repository.ProductVariantRepository;

@Service
public class ProductSerialService {

    private final ProductSerialRepository serialRepository;
    private final ProductVariantRepository variantRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryLogService inventoryLogService;
    private static final Pattern SERIAL_PATTERN =Pattern.compile("^[a-zA-Z0-9]{6,20}$");
    public ProductSerialService(ProductSerialRepository serialRepository, ProductVariantRepository variantRepository, OrderItemRepository orderItemRepository, InventoryLogService inventoryLogService) {
        this.serialRepository = serialRepository;
        this.variantRepository = variantRepository;
        this.orderItemRepository = orderItemRepository;
        this.inventoryLogService = inventoryLogService;
    }

    // Admin nhập seri trực tiếp và gán vào chi tiết đơn hàng
    @Transactional
    public ProductSerial assignSerialManually(Integer orderItemId, String serialNo) {
        // Kiểm tra seri
        if (serialNo == null || serialNo.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập số seri");
        }
        serialNo = serialNo.trim();
        if (!SERIAL_PATTERN.matcher(serialNo).matches()) {
            throw new RuntimeException("Số seri phải có từ 6 đến 20 ký tự chữ hoặc số");
        }
        // Tìm và khóa chi tiết đơn hàng
        OrderItem orderItem = orderItemRepository
                .findByIdForUpdate(orderItemId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chi tiết đơn hàng"));

        // Chỉ cho phép gán seri khi đơn đã xác nhận
        if (!"confirmed".equalsIgnoreCase(orderItem.getOrder().getStatus())) {
            throw new RuntimeException("Chỉ được nhập seri cho đơn hàng đã xác nhận");
        }

        // Kiểm tra sản phẩm có quản lý seri
        ProductVariant variant = orderItem.getProductVariant();
        if (variant.getProduct().getTrackSerial() == null || !variant.getProduct().getTrackSerial()) {
            throw new RuntimeException("Sản phẩm này không áp dụng quản lý số seri");
        }
        // Mỗi OrderItem hiện chỉ hỗ trợ một seri
        if (orderItem.getQuantity() == null || orderItem.getQuantity() != 1) {
            throw new RuntimeException("Sản phẩm quản lý seri phải có số lượng bằng 1");
        }
        // Kiểm tra OrderItem đã được gán seri chưa
        if (serialRepository.existsByOrderItem_OrderItemId(orderItemId)) {
            throw new RuntimeException("Sản phẩm này đã được gán số seri");
        }
        // Kiểm tra seri đã tồn tại trong hệ thống chưa
        if (serialRepository.existsBySerialNoIgnoreCase(serialNo)) {
            throw new RuntimeException("Số seri đã tồn tại trong hệ thống");
        }
        // Tạo seri và liên kết trực tiếp với OrderItem
        ProductSerial serial = new ProductSerial();
        serial.setProductVariant(variant);
        serial.setOrderItem(orderItem);
        serial.setSerialNo(serialNo);
        serial.setStatus("SOLD");
        // Không tăng stockQty vì đơn hàng đã trừ kho khi xác nhận
        return serialRepository.save(serial);
    }
}