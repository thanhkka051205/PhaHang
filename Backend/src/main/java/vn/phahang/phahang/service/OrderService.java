<<<<<<< HEAD

=======
>>>>>>> 41bf2f7 (Update Backend)
package vn.phahang.phahang.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.phahang.phahang.domain.CartItem;
import vn.phahang.phahang.domain.Order;
import vn.phahang.phahang.domain.OrderItem;
import vn.phahang.phahang.domain.ProductVariant;
import vn.phahang.phahang.domain.User;
<<<<<<< HEAD
import vn.phahang.phahang.dto.OrderItemResponseDTO;
import vn.phahang.phahang.dto.OrderRequestDTO;
import vn.phahang.phahang.dto.OrderResponseDTO;
import vn.phahang.phahang.repository.CartItemRepository;
import vn.phahang.phahang.repository.OrderItemRepository;
import vn.phahang.phahang.repository.OrderRepository;
=======

import vn.phahang.phahang.dto.OrderItemResponseDTO;
import vn.phahang.phahang.dto.OrderLookupRequestDTO;
import vn.phahang.phahang.dto.OrderLookupResponseDTO;
import vn.phahang.phahang.dto.OrderRequestDTO;
import vn.phahang.phahang.dto.OrderResponseDTO;

import vn.phahang.phahang.repository.CartItemRepository;
import vn.phahang.phahang.repository.OrderItemRepository;
import vn.phahang.phahang.repository.OrderRepository;
import vn.phahang.phahang.repository.ProductImageRepository;
import vn.phahang.phahang.repository.ProductSerialRepository;
>>>>>>> 41bf2f7 (Update Backend)
import vn.phahang.phahang.repository.ProductVariantRepository;
import vn.phahang.phahang.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;
<<<<<<< HEAD

    public OrderService(OrderRepository orderRepository,OrderItemRepository orderItemRepository, CartItemRepository cartItemRepository, ProductVariantRepository variantRepository, UserRepository userRepository) {
=======
    private final ProductImageRepository productImageRepository;
    private final ProductSerialRepository productSerialRepository;
    private final InventoryLogService inventoryLogService;
    private final WarrantyService warrantyService;
    
    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, CartItemRepository cartItemRepository, ProductVariantRepository variantRepository, UserRepository userRepository, ProductImageRepository productImageRepository, ProductSerialRepository productSerialRepository, InventoryLogService inventoryLogService, WarrantyService warrantyService) {
>>>>>>> 41bf2f7 (Update Backend)
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartItemRepository = cartItemRepository;
        this.variantRepository = variantRepository;
        this.userRepository = userRepository;
<<<<<<< HEAD
    }

    // tạo đơn hàng từ giỏ hàng của người dùng
    @Transactional
    public OrderResponseDTO createOrder(String email, OrderRequestDTO request) {
=======
        this.productImageRepository = productImageRepository;
        this.productSerialRepository = productSerialRepository;
        this.inventoryLogService = inventoryLogService;
        this.warrantyService = warrantyService;
    }

    // Tạo đơn hàng từ giỏ hàng của người dùng
    @Transactional
    public OrderResponseDTO createOrder(String email, OrderRequestDTO request) {
        if (request == null) {
            throw new RuntimeException("Thông tin đặt hàng không hợp lệ");
        }
        if (request.getReceiverName() == null
                || request.getReceiverName().trim().isEmpty()
                || request.getReceiverPhone() == null
                || request.getReceiverPhone().trim().isEmpty()
                || request.getShipAddress() == null
                || request.getShipAddress().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập đầy đủ thông tin nhận hàng");
        }
>>>>>>> 41bf2f7 (Update Backend)
        User user = getUserByEmail(email);
        List<CartItem> cartItems = cartItemRepository.findByUser_UserId(user.getUserId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống, không thể tạo đơn hàng");
        }
        Order order = new Order();
        order.setUser(user);
<<<<<<< HEAD
=======
        order.setOrderCode(generateOrderCode());
>>>>>>> 41bf2f7 (Update Backend)
        order.setStatus("pending");
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setReceiverName(request.getReceiverName().trim());
        order.setReceiverPhone(request.getReceiverPhone().trim());
        order.setShipAddress(request.getShipAddress().trim());
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        // Kiểm tra sản phẩm và lấy giá hiện tại từ database
        for (CartItem cartItem : cartItems) {
            Integer variantId = cartItem.getProductVariant().getVariantId();
            ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy biến thể sản phẩm ID: " + variantId));
            Integer quantity = cartItem.getQuantity();
            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("Số lượng sản phẩm không hợp lệ");
            }
            if (!Boolean.TRUE.equals(variant.getProduct().getIsVisible())) {
                throw new RuntimeException("Sản phẩm hiện không được kinh doanh");
            }
<<<<<<< HEAD
            if (variant.getPrice() == null|| variant.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Giá sản phẩm không hợp lệ");
            }
            BigDecimal subtotal = variant.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(subtotal);
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductVariant(variant);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(variant.getPrice());
            orderItems.add(orderItem);
        }

=======
            if (variant.getPrice() == null || variant.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Giá sản phẩm không hợp lệ");
            }
            BigDecimal subtotal = variant.getPrice()
                .multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(subtotal);
            if (Boolean.TRUE.equals(variant.getProduct().getTrackSerial())) {
                // Sản phẩm quản lý seri: mỗi sản phẩm tạo một OrderItem riêng
                for (int i = 0; i < quantity; i++) {

                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrder(order);
                    orderItem.setProductVariant(variant);
                    orderItem.setQuantity(1);
                    orderItem.setUnitPrice(variant.getPrice());

                    orderItems.add(orderItem);
                }
            } else {

                // Sản phẩm không quản lý seri: giữ nguyên cách gộp số lượng
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProductVariant(variant);
                orderItem.setQuantity(quantity);
                orderItem.setUnitPrice(variant.getPrice());
                orderItems.add(orderItem);
            }
        }
>>>>>>> 41bf2f7 (Update Backend)
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        // Lưu chi tiết sản phẩm của đơn hàng
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(savedOrder);
            orderItemRepository.save(orderItem);
        }
<<<<<<< HEAD
        // Xóa giỏ hàng sau khi tạo đơn hàng thành công
=======
        // Xóa giỏ hàng sau khi tạo đơn thành công
>>>>>>> 41bf2f7 (Update Backend)
        cartItemRepository.deleteByUser_UserId(user.getUserId());
        return toDTO(savedOrder, orderItems);
    }

<<<<<<< HEAD
    // lấy danh sách đơn hàng của người dùng
=======
    // Lấy danh sách đơn hàng của người dùng
>>>>>>> 41bf2f7 (Update Backend)
    public List<OrderResponseDTO> getMyOrders(String email) {
        User user = getUserByEmail(email);
        return orderRepository
            .findByUser_UserIdOrderByCreatedAtDesc(user.getUserId())
            .stream()
            .map(order -> toDTO(order, orderItemRepository.findByOrder_OrderId(order.getOrderId())))
            .toList();
    }

<<<<<<< HEAD
    // lấy chi tiết đơn hàng
=======
    private String generateOrderCode() {
        String orderCode;
        do {
            orderCode = "DH"
                + java.time.LocalDate.now()
                    .format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE)
                + java.util.UUID.randomUUID()
                    .toString()
                    .substring(0, 6)
                    .toUpperCase();
        } while (orderRepository.existsByOrderCode(orderCode));
        return orderCode;
    }

    // Lấy chi tiết đơn hàng của người dùng
>>>>>>> 41bf2f7 (Update Backend)
    public OrderResponseDTO getOrderById(String email, Integer orderId) {
        User user = getUserByEmail(email);
        Order order = orderRepository
            .findByOrderIdAndUser_UserId(orderId, user.getUserId())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng hoặc bạn không có quyền xem đơn hàng này"));
<<<<<<< HEAD
        return toDTO(order,orderItemRepository.findByOrder_OrderId(orderId));
    }

    // lấy danh sách sản phẩm trong đơn hàng
=======
        return toDTO(order, orderItemRepository.findByOrder_OrderId(orderId)
        );
    }

    // Lấy danh sách sản phẩm trong đơn hàng
>>>>>>> 41bf2f7 (Update Backend)
    public List<OrderItemResponseDTO> getOrderItems(String email, Integer orderId) {
        User user = getUserByEmail(email);
        Order order = orderRepository
            .findByOrderIdAndUser_UserId(orderId, user.getUserId())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng hoặc bạn không có quyền xem đơn hàng này"));
        return orderItemRepository
<<<<<<< HEAD
                .findByOrder_OrderId(order.getOrderId())
                .stream()
                .map(this::toItemDTO)
                .toList();
=======
            .findByOrder_OrderId(order.getOrderId())
            .stream()
            .map(this::toItemDTO)
            .toList();
>>>>>>> 41bf2f7 (Update Backend)
    }

    // Hủy đơn hàng của người dùng
    @Transactional
    public OrderResponseDTO cancelOrder(String email, Integer orderId) {
        User user = getUserByEmail(email);
        Order order = orderRepository
<<<<<<< HEAD
                .findByOrderIdAndUser_UserId(orderId, user.getUserId())
                .orElseThrow(() -> new RuntimeException( "Không tìm thấy đơn hàng hoặc bạn không có quyền hủy đơn hàng này"));
=======
            .findByOrderIdAndUser_UserId(orderId, user.getUserId())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng hoặc bạn không có quyền hủy đơn hàng này"));
>>>>>>> 41bf2f7 (Update Backend)
        if (!"pending".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Chỉ có thể hủy đơn hàng đang chờ xác nhận");
        }
        order.setStatus("cancelled");
        Order updatedOrder = orderRepository.save(order);
        List<OrderItem> orderItems = orderItemRepository.findByOrder_OrderId(orderId);
        return toDTO(updatedOrder, orderItems);
    }

<<<<<<< HEAD
    // Tra cứu đơn hàng bằng mã đơn và số điện thoại người nhận
    public OrderResponseDTO lookupOrder(Integer orderId, String receiverPhone) {
        if (orderId == null || orderId <= 0) {
            throw new RuntimeException("Mã đơn hàng không hợp lệ");
        }
        if (receiverPhone == null || receiverPhone.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập số điện thoại nhận hàng");
        }
        Order order = orderRepository
            .findByOrderIdAndReceiverPhone(orderId, receiverPhone.trim())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với mã đơn và số điện thoại đã cung cấp"));
        List<OrderItem> orderItems = orderItemRepository.findByOrder_OrderId(order.getOrderId());
        return toDTO(order, orderItems);
=======
    // Tra cứu đơn hàng dành cho khách vãng lai bằng mã đơn hàng và SĐT
    public OrderLookupResponseDTO lookupOrder(OrderLookupRequestDTO request) {
        if (request == null) {
            throw new RuntimeException("Thông tin tra cứu không hợp lệ");
        }
        // Lấy mã đơn hàng
        String orderCode = request.getOrderCode();
        if (orderCode == null || orderCode.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập mã đơn hàng");
        }
        // Lấy số điện thoại
        String receiverPhone = request.getReceiverPhone();
        if (receiverPhone == null || receiverPhone.trim().isEmpty()) {
        throw new RuntimeException("Vui lòng nhập số điện thoại nhận hàng");
        }
        orderCode = orderCode.trim();
        receiverPhone = receiverPhone.trim();
        // Tìm đơn hàng bằng orderCode và số điện thoại
        Order order = orderRepository
            .findByOrderCodeAndReceiverPhone(orderCode, receiverPhone)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với mã đơn và số điện thoại đã cung cấp"));
        List<OrderItem> orderItems = orderItemRepository.findByOrder_OrderId(order.getOrderId());
        OrderLookupResponseDTO dto = new OrderLookupResponseDTO();  
        dto.setOrderId(order.getOrderId());
        dto.setOrderCode(order.getOrderCode());
        dto.setStatus(order.getStatus());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCreatedAt(order.getCreatedAt());
        // Che thông tin cá nhân của khách vãng lai
        dto.setReceiverName(maskName(order.getReceiverName()));
        dto.setReceiverPhone(maskPhone(order.getReceiverPhone()));
        dto.setShipAddress("Địa chỉ đã được ẩn");
        dto.setItems(orderItems.stream()
            .map(this::toLookupItemDTO)
            .toList());
        return dto;
>>>>>>> 41bf2f7 (Update Backend)
    }

    // Lấy danh sách đơn hàng dành cho Admin có lọc và phân trang
    public Page<OrderResponseDTO> getAllOrdersForAdmin(
<<<<<<< HEAD
            String status,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Integer orderId,
            String receiverPhone,
            Pageable pageable) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new RuntimeException("Ngày bắt đầu không được lớn hơn ngày kết thúc");
        }
        if (orderId != null && orderId <= 0) {
            throw new RuntimeException("Mã đơn hàng không hợp lệ");
        }
        String searchStatus = (status == null || status.trim().isEmpty())
                ? null : status.trim();
        String searchPhone = (receiverPhone == null || receiverPhone.trim().isEmpty())
                ? null : receiverPhone.trim();
        return orderRepository.searchAdminOrders(
                searchStatus,
                fromDate,
                toDate,
                orderId,
                searchPhone,
                pageable
        ).map(order -> toDTO(
                order,
                orderItemRepository.findByOrder_OrderId(order.getOrderId())
        ));
    }
=======
        String status,
        LocalDateTime fromDate,
        LocalDateTime toDate,
        String orderCode,
        String receiverPhone,
        Pageable pageable) {
    if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
        throw new RuntimeException("Ngày bắt đầu không được lớn hơn ngày kết thúc");
    }
    String searchStatus = (status == null || status.trim().isEmpty())
            ? null : status.trim();
    String searchOrderCode = (orderCode == null || orderCode.trim().isEmpty())
            ? null : orderCode.trim();
    String searchPhone = (receiverPhone == null || receiverPhone.trim().isEmpty())
            ? null : receiverPhone.trim();
    return orderRepository.searchAdminOrders(
            searchStatus,
            fromDate,
            toDate,
            searchOrderCode,
            searchPhone,
            pageable)
            .map(order -> toDTO(order, orderItemRepository.findByOrder_OrderId(order.getOrderId())));
    }   
>>>>>>> 41bf2f7 (Update Backend)

    // Admin cập nhật trạng thái đơn hàng
    @Transactional
    public OrderResponseDTO updateOrderStatus(Integer orderId, String newStatus) {
<<<<<<< HEAD
=======
        if (orderId == null || orderId <= 0) {
            throw new RuntimeException("Mã đơn hàng không hợp lệ");
        }
>>>>>>> 41bf2f7 (Update Backend)
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new RuntimeException("Trạng thái đơn hàng không được để trống");
        }
        String status = newStatus.trim().toLowerCase();
<<<<<<< HEAD
        if (!List.of("confirmed", "shipping", "completed", "cancelled").contains(status)) {
=======
        if (!List.of("confirmed", "shipping", "completed", "cancelled")
                .contains(status)) {
>>>>>>> 41bf2f7 (Update Backend)
            throw new RuntimeException("Trạng thái đơn hàng không hợp lệ");
        }
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
        String currentStatus = order.getStatus().toLowerCase();
        List<OrderItem> orderItems = orderItemRepository.findByOrder_OrderId(orderId);
<<<<<<< HEAD
        // Admin xác nhận đơn hàng: kiểm tra và trừ tồn kho
        if ("pending".equals(currentStatus) && "confirmed".equals(status)) {
            for (OrderItem orderItem : orderItems) {
                Integer variantId = orderItem.getProductVariant().getVariantId();
                ProductVariant variant = variantRepository.findByIdForUpdate(variantId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy biến thể sản phẩm ID: " + variantId));
                Integer quantity = orderItem.getQuantity();
                if (variant.getStockQty() == null || variant.getStockQty() < quantity) {
                    throw new RuntimeException(
                        "Sản phẩm " + variant.getProduct().getName()
                        + " không đủ tồn kho để xác nhận đơn hàng");
                }
                variant.setStockQty(variant.getStockQty() - quantity);
                variantRepository.save(variant);
            }
        }
        // Admin hủy đơn: chỉ hoàn kho nếu đơn đã được xác nhận
        if ("cancelled".equals(status)) {
            if (!"pending".equals(currentStatus) && !"confirmed".equals(currentStatus) && !"shipping".equals(currentStatus)) {
                throw new RuntimeException("Không thể hủy đơn hàng ở trạng thái hiện tại");
            }
            if ("confirmed".equals(currentStatus) || "shipping".equals(currentStatus)) {
                for (OrderItem orderItem : orderItems) {
                    Integer variantId = orderItem.getProductVariant().getVariantId();
                    ProductVariant variant = variantRepository.findByIdForUpdate(variantId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy biến thể sản phẩm ID: " + variantId));
                    variant.setStockQty(variant.getStockQty() + orderItem.getQuantity());
                    variantRepository.save(variant);
                }
            }
        }

        // Kiểm tra quy trình chuyển trạng thái
=======

        // Kiểm tra quy trình chuyển trạng thái trước khi thay đổi tồn kho
>>>>>>> 41bf2f7 (Update Backend)
        boolean validTransition =
                ("pending".equals(currentStatus) && "confirmed".equals(status))
                || ("confirmed".equals(currentStatus) && "shipping".equals(status))
                || ("shipping".equals(currentStatus) && "completed".equals(status))
                || ("pending".equals(currentStatus) && "cancelled".equals(status))
                || ("confirmed".equals(currentStatus) && "cancelled".equals(status))
                || ("shipping".equals(currentStatus) && "cancelled".equals(status));
        if (!validTransition) {
<<<<<<< HEAD
            throw new RuntimeException("Không thể chuyển trạng thái từ " + currentStatus + " sang " + status);
        }
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        return toDTO(updatedOrder, orderItems);
    }

    // order sang OrderResponseDTO
    private OrderResponseDTO toDTO(Order order, List<OrderItem> orderItems) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setOrderId(order.getOrderId());
=======
            throw new RuntimeException(
                    "Không thể chuyển trạng thái từ "
                    + currentStatus + " sang " + status);
        }

        // Kiểm tra seri trước khi chuyển đơn sang SHIPPING
        if ("confirmed".equals(currentStatus)&& "shipping".equals(status)) {
            for (OrderItem orderItem : orderItems) {
                ProductVariant variant = orderItem.getProductVariant();

                // Chỉ kiểm tra sản phẩm có quản lý seri
                if (Boolean.TRUE.equals(variant.getProduct().getTrackSerial())) {

                // Mỗi OrderItem phải có số lượng bằng 1
                if (orderItem.getQuantity() == null || orderItem.getQuantity() != 1) {
                    throw new RuntimeException(
                        "Sản phẩm "
                        + variant.getProduct().getName()
                        + " phải có số lượng bằng 1 cho mỗi chi tiết đơn hàng");
                }

                // Kiểm tra OrderItem đã được gán seri chưa
                boolean hasSerial = productSerialRepository.existsByOrderItem_OrderItemId(orderItem.getOrderItemId());

                if (!hasSerial) {
                    throw new RuntimeException(
                        "Sản phẩm "
                        + variant.getProduct().getName()
                        + " chưa được gán số seri. "
                        + "Vui lòng gán seri trước khi giao hàng");
                }
            }
        }
    }

        // Admin xác nhận đơn hàng: kiểm tra và trừ tồn kho
        if ("pending".equals(currentStatus) && "confirmed".equals(status)) {
            for (OrderItem orderItem : orderItems) {
                Integer variantId =  orderItem.getProductVariant().getVariantId();
                ProductVariant variant = variantRepository.findByIdForUpdate(variantId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy biến thể sản phẩm ID: " + variantId));
                Integer quantity = orderItem.getQuantity();
                if (quantity == null || quantity <= 0) {
                    throw new RuntimeException("Số lượng sản phẩm trong đơn không hợp lệ");
                }
                if (variant.getStockQty() == null
                        || variant.getStockQty() < quantity) {
                    throw new RuntimeException(
                            "Sản phẩm " + variant.getProduct().getName()
                            + " không đủ tồn kho để xác nhận đơn hàng");
                }
                variant.setStockQty(variant.getStockQty() - quantity);
                variantRepository.save(variant);
                // Ghi lịch sử xuất kho khi xác nhận đơn hàng
                inventoryLogService.createLog(
                    variant,
                    order,
                    -quantity,
                    "Xuất kho theo đơn hàng " + order.getOrderCode()
                );
            }
        }
        // Admin hủy đơn: hoàn kho và giải phóng seri
        // nếu đơn đã được xác nhận hoặc đang giao
        if ("cancelled".equals(status)&& ("confirmed".equals(currentStatus)|| "shipping".equals(currentStatus))) {
            for (OrderItem orderItem : orderItems) {
                Integer variantId =orderItem.getProductVariant().getVariantId();
                ProductVariant variant =variantRepository.findByIdForUpdate(variantId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy biến thể sản phẩm ID: "+ variantId));
                if (variant.getStockQty() == null) {
                    throw new RuntimeException("Không xác định được tồn kho sản phẩm");
                }
                // Hoàn lại số lượng tồn kho
                variant.setStockQty(variant.getStockQty() + orderItem.getQuantity());
                variantRepository.save(variant);
                // Ghi lịch sử hoàn kho khi hủy đơn hàng
                inventoryLogService.createLog(
                    variant,
                    order,
                    orderItem.getQuantity(),
                    "Hoàn kho do hủy đơn hàng " + order.getOrderCode()
                );
                // Tìm seri đã gán cho chi tiết đơn hàng
                productSerialRepository
                        .findByOrderItem_OrderItemId(orderItem.getOrderItemId())
                        .ifPresent(serial -> {
                            // Giải phóng seri về kho
                            serial.setOrderItem(null);
                            serial.setStatus("IN_STOCK");
                            productSerialRepository.save(serial);
                        });
            }
        }
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        // Tự động kích hoạt phiếu bảo hành điện tử khi đơn hàng hoàn tất
        if ("completed".equals(status)) {
            warrantyService.createWarrantiesForCompletedOrder(updatedOrder, orderItems);
        }
        
        return toDTO(updatedOrder, orderItems);
    }

    // Lấy ảnh đại diện sản phẩm
    private String getProductImage(Integer productId) {
        return productImageRepository
            .findByProduct_ProductIdOrderBySortOrderAsc(productId)
            .stream()
            .findFirst()
            .map(image -> image.getImagePath())
            .orElse(null);
    }

    // Chuyển Order sang OrderResponseDTO
    private OrderResponseDTO toDTO(Order order, List<OrderItem> orderItems) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setOrderId(order.getOrderId());
        dto.setOrderCode(order.getOrderCode());
>>>>>>> 41bf2f7 (Update Backend)
        dto.setUserId(order.getUser().getUserId());
        dto.setStatus(order.getStatus());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setReceiverName(order.getReceiverName());
        dto.setReceiverPhone(order.getReceiverPhone());
        dto.setShipAddress(order.getShipAddress());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setItems(orderItems.stream()
            .map(this::toItemDTO)
            .toList());
        return dto;
    }

<<<<<<< HEAD
    // orderItem sang OrderResponseDTO
=======
    // Chuyển OrderItem sang OrderItemResponseDTO
>>>>>>> 41bf2f7 (Update Backend)
    private OrderItemResponseDTO toItemDTO(OrderItem item) {
        ProductVariant variant = item.getProductVariant();
        OrderItemResponseDTO dto = new OrderItemResponseDTO();
        dto.setOrderItemId(item.getOrderItemId());
        dto.setVariantId(variant.getVariantId());
        dto.setProductId(variant.getProduct().getProductId());
        dto.setProductName(variant.getProduct().getName());
<<<<<<< HEAD
=======
        dto.setTrackSerial(Boolean.TRUE.equals(variant.getProduct().getTrackSerial()));
        dto.setImage(getProductImage(variant.getProduct().getProductId()));
>>>>>>> 41bf2f7 (Update Backend)
        dto.setSpec(variant.getSpec());
        dto.setColor(variant.getColor());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
<<<<<<< HEAD
        dto.setSerialNo(item.getSerialNo());
        return dto;
    }

    // Tìm người dùng thông qua email trong JWT
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
=======
        productSerialRepository
            .findByOrderItem_OrderItemId(item.getOrderItemId())
            .ifPresent(serial -> dto.setSerialNo(serial.getSerialNo()));
        return dto;
    }

    // Ánh xạ sản phẩm dành riêng cho khách vãng lai
    // Không trả serialNo
    private OrderItemResponseDTO toLookupItemDTO(OrderItem item) {
        ProductVariant variant = item.getProductVariant();
        OrderItemResponseDTO dto = new OrderItemResponseDTO();
        dto.setOrderItemId(item.getOrderItemId());
        dto.setVariantId(variant.getVariantId());
        dto.setProductId(variant.getProduct().getProductId());
        dto.setProductName(variant.getProduct().getName());
        dto.setImage(getProductImage(variant.getProduct().getProductId()));
        dto.setSpec(variant.getSpec());
        dto.setColor(variant.getColor());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setSubtotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        return dto;
    }

    // Che tên người nhận
    private String maskName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1) + "***";
        }
        return parts[0].substring(0, 1) + "*** "
            + parts[parts.length - 1].substring(0, 1) + "**";
    }
    // Che số điện thoại
    private String maskPhone(String phone) {
        if (phone == null || phone.length() <= 6) {
            return "******";
        }
        return phone.substring(0, 3)
            + "****"
            + phone.substring(phone.length() - 3);
    }
    // Tìm người dùng thông qua email trong JWT
    private User getUserByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("Không tìm thấy người dùng");
        }
        return user;
>>>>>>> 41bf2f7 (Update Backend)
    }
}