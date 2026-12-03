package vn.phahang.phahang.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import vn.phahang.phahang.domain.OrderItem;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
    // Lấy danh sách chi tiết sản phẩm của một đơn hàng
    List<OrderItem> findByOrder_OrderId(Integer orderId);
<<<<<<< HEAD
=======

    // Tìm và khóa chi tiết đơn hàng khi gán seri
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT oi FROM OrderItem oi WHERE oi.orderItemId = :orderItemId")
    Optional<OrderItem> findByIdForUpdate(@Param("orderItemId") Integer orderItemId);
>>>>>>> 41bf2f7 (Update Backend)
}