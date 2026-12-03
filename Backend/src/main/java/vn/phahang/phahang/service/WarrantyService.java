package vn.phahang.phahang.service;

<<<<<<< HEAD
import java.util.Optional;
=======
import java.time.LocalDate;
import java.util.List;
>>>>>>> 41bf2f7 (Update Backend)

import org.springframework.stereotype.Service;

import vn.phahang.phahang.domain.Order;
import vn.phahang.phahang.domain.OrderItem;
import vn.phahang.phahang.domain.ProductSerial;
import vn.phahang.phahang.domain.Warranty;
import vn.phahang.phahang.dto.WarrantyDTO;
import vn.phahang.phahang.repository.OrderItemRepository;
import vn.phahang.phahang.repository.ProductSerialRepository;
import vn.phahang.phahang.repository.WarrantyRepository;

@Service
public class WarrantyService {
    private final WarrantyRepository warrantyRepository;
    private final OrderItemRepository orderItemRepository;
<<<<<<< HEAD
    public WarrantyService(WarrantyRepository warrantyRepository, OrderItemRepository orderItemRepository){
=======
    private final ProductSerialRepository productSerialRepository;

    public WarrantyService(
            WarrantyRepository warrantyRepository,
            OrderItemRepository orderItemRepository,
            ProductSerialRepository productSerialRepository) {
>>>>>>> 41bf2f7 (Update Backend)
        this.warrantyRepository = warrantyRepository;
        this.orderItemRepository = orderItemRepository;
        this.productSerialRepository = productSerialRepository;
    }

<<<<<<< HEAD
    //Tao moi
    public WarrantyDTO createWarranty(WarrantyDTO warrantyDTO){
=======
    // Tự động kích hoạt bảo hành cho tất cả sản phẩm khi đơn hàng hoàn tất (completed)
    @Transactional
    public void createWarrantiesForCompletedOrder(Order order, List<OrderItem> orderItems) {
        if (order == null || orderItems == null || orderItems.isEmpty()) {
            return;
        }

        LocalDate startDate = LocalDate.now();

        for (OrderItem item : orderItems) {
            // Bỏ qua nếu OrderItem này đã có phiếu bảo hành (tránh lỗi unique constraint)
            if (warrantyRepository.existsByOrderItem_OrderItemId(item.getOrderItemId())) {
                continue;
            }

            // Lấy số tháng bảo hành từ Product (mặc định 12 tháng nếu chưa cấu hình)
            int warrantyMonths = 12;
            if (item.getProductVariant() != null
                    && item.getProductVariant().getProduct() != null
                    && item.getProductVariant().getProduct().getWarrantyMonths() != null
                    && item.getProductVariant().getProduct().getWarrantyMonths() > 0) {
                warrantyMonths = item.getProductVariant().getProduct().getWarrantyMonths();
            }

            // Lấy số Seri thật đã gán lúc xuất kho (nếu có), nếu không thì tự sinh mã chuẩn
            String serialNo = productSerialRepository
                    .findByOrderItem_OrderItemId(item.getOrderItemId())
                    .map(ProductSerial::getSerialNo)
                    .orElseGet(() -> String.format("SN-%s-%d",
                            order.getOrderCode() != null ? order.getOrderCode() : "DH" + order.getOrderId(),
                            item.getOrderItemId()));

            Warranty warranty = new Warranty();
            warranty.setOrderItem(item);
            warranty.setStartDate(startDate);
            warranty.setEndDate(startDate.plusMonths(warrantyMonths));
            warranty.setStatus("active");
            warranty.setCustomerPhone(order.getReceiverPhone());
            warranty.setSerialNo(serialNo);

            warrantyRepository.save(warranty);
        }
    }

    // Tạo mới phiếu bảo hành thủ công
    @Transactional
    public WarrantyDTO createWarranty(WarrantyDTO warrantyDTO) {
>>>>>>> 41bf2f7 (Update Backend)
        OrderItem orderItem = orderItemRepository.findById(warrantyDTO.getOrderItemId())
            .orElseThrow(()-> new RuntimeException("KHông tìm thấy OrderItem"));

        Warranty warranty = new Warranty();
        warranty.setOrderItem(orderItem);
        warranty.setStartDate(warrantyDTO.getStartDate());
        warranty.setEndDate(warrantyDTO.getEndDate());
        warranty.setStatus(warrantyDTO.getStatus());

        Warranty savedWarranty = this.warrantyRepository.save(warranty);

<<<<<<< HEAD
        WarrantyDTO resDTO = new WarrantyDTO();
        resDTO.setWarrantyId(savedWarranty.getWarrantyId());
        resDTO.setOrderItemId(orderItem.getOrderItemId());
        resDTO.setStartDate(savedWarranty.getStartDate());
        resDTO.setEndDate(savedWarranty.getEndDate());
        resDTO.setStatus(savedWarranty.getStatus());

        return resDTO;
    }

    // Tra cứu bảo hành theo ID
    public Optional<Warranty> getWarrantyById(Integer warrantyId){
        return warrantyRepository.findById(warrantyId);
    }

}
=======
    // Lấy danh sách bảo hành
    @Transactional(readOnly = true)
    public List<WarrantyDTO> getAllWarranties() {
        return warrantyRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // Tra cứu bảo hành theo SĐT hoặc Serial
    @Transactional(readOnly = true)
    public List<WarrantyDTO> lookupWarranties(String customerPhone, String serialNo) {
        List<Warranty> warranties = warrantyRepository.lookupWarranties(customerPhone, serialNo);
        return warranties.stream()
                .map(this::toDTO)
                .toList();
    }

    // Cập nhật thông tin & trạng thái bảo hành
    @Transactional
    public WarrantyDTO updateWarranty(Integer warrantyId, WarrantyDTO warrantyDTO) {
        Warranty currentWarranty = warrantyRepository.findById(warrantyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu bảo hành ID: " + warrantyId));

        if (warrantyDTO.getSerialNo() != null) {
            currentWarranty.setSerialNo(warrantyDTO.getSerialNo());
        }
        if (warrantyDTO.getStartDate() != null) {
            currentWarranty.setStartDate(warrantyDTO.getStartDate());
        }
        if (warrantyDTO.getEndDate() != null) {
            currentWarranty.setEndDate(warrantyDTO.getEndDate());
        }
        if (warrantyDTO.getStatus() != null) {
            currentWarranty.setStatus(warrantyDTO.getStatus());
        }

        Warranty savedWarranty = warrantyRepository.save(currentWarranty);
        return toDTO(savedWarranty);
    }

    // Xóa phiếu bảo hành
    @Transactional
    public void deleteWarranty(Integer warrantyId) {
        Warranty currentWarranty = warrantyRepository.findById(warrantyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu bảo hành ID: " + warrantyId));

        warrantyRepository.delete(currentWarranty);
    }

    // Convert Warranty -> WarrantyDTO
    public WarrantyDTO toDTO(Warranty warranty) {
        WarrantyDTO resDTO = new WarrantyDTO();
        resDTO.setWarrantyId(warranty.getWarrantyId());
        resDTO.setStartDate(warranty.getStartDate());
        resDTO.setEndDate(warranty.getEndDate());
        resDTO.setStatus(warranty.getStatus());
        resDTO.setSerialNo(warranty.getSerialNo());
        resDTO.setCustomerPhone(warranty.getCustomerPhone());

        OrderItem item = warranty.getOrderItem();
        if (item != null) {
            resDTO.setOrderItemId(item.getOrderItemId());

            if (item.getOrder() != null) {
                resDTO.setOrderId(item.getOrder().getOrderId());
                resDTO.setCustomerName(item.getOrder().getReceiverName());
                if (item.getOrder().getReceiverPhone() != null) {
                    resDTO.setCustomerPhone(item.getOrder().getReceiverPhone());
                }
            }

            if (item.getProductVariant() != null && item.getProductVariant().getProduct() != null) {
                resDTO.setProductName(item.getProductVariant().getProduct().getName());
            }
        }

        return resDTO;
    }
}
>>>>>>> 41bf2f7 (Update Backend)
