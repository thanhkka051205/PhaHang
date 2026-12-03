package vn.phahang.phahang.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.phahang.phahang.domain.InventoryLog;
import vn.phahang.phahang.domain.Order;
import vn.phahang.phahang.domain.ProductVariant;
import vn.phahang.phahang.repository.InventoryLogRepository;

@Service
public class InventoryLogService {
    private final InventoryLogRepository inventoryLogRepository;
    public InventoryLogService(InventoryLogRepository inventoryLogRepository) {
        this.inventoryLogRepository = inventoryLogRepository;
    }

    // Ghi lịch sử biến động kho
    @Transactional
    public InventoryLog createLog(
            ProductVariant variant,
            Order order,
            Integer changeQty,
            String reason) {
        InventoryLog log = new InventoryLog();
        log.setProductVariant(variant);
        log.setOrder(order);
        log.setChangeQty(changeQty);
        log.setReason(reason);
        return inventoryLogRepository.save(log);
    }
}
