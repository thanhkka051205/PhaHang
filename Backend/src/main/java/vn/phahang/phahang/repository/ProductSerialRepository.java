package vn.phahang.phahang.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.phahang.phahang.domain.ProductSerial;

@Repository
public interface ProductSerialRepository extends JpaRepository<ProductSerial, Integer> {
    // Kiểm tra số seri đã tồn tại hay chưa
    boolean existsBySerialNo(String serialNo);

    boolean existsBySerialNoIgnoreCase(String serialNo);

    // Tìm số seri
    Optional<ProductSerial> findBySerialNo(String serialNo);

    // Lấy danh sách seri theo biến thể và trạng thái
    List<ProductSerial> findByProductVariant_VariantIdAndStatus(
            Integer variantId, String status);

    // Lấy toàn bộ seri của một biến thể
    List<ProductSerial> findByProductVariant_VariantIdOrderByCreatedAtDesc(
            Integer variantId);

    // Kiểm tra một chi tiết đơn hàng đã được gán seri chưa
    boolean existsByOrderItem_OrderItemId(Integer orderItemId);


    // Tìm seri đã gán cho một chi tiết đơn hàng
    Optional<ProductSerial> findByOrderItem_OrderItemId(Integer orderItemId);

    // Lấy seri và khóa bản ghi khi gán cho đơn hàng
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ps FROM ProductSerial ps WHERE ps.serialId = :serialId")
    Optional<ProductSerial> findBySerialIdForUpdate(@Param("serialId") Integer serialId);
}