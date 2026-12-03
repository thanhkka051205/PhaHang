package vn.phahang.phahang.repository;

<<<<<<< HEAD
=======
import java.util.List;

>>>>>>> 41bf2f7 (Update Backend)
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.phahang.phahang.domain.InventoryLog;

@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLog, Integer> {
<<<<<<< HEAD
}
=======
    // Lấy lịch sử nhập xuất kho theo biến thể
    List<InventoryLog> findByProductVariant_VariantIdOrderByCreatedAtDesc(Integer variantId);

    // Lấy lịch sử biến động kho theo đơn hàng
    List<InventoryLog> findByOrder_OrderIdOrderByCreatedAtDesc(Integer orderId);
}
>>>>>>> 41bf2f7 (Update Backend)
