package vn.phahang.phahang.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import vn.phahang.phahang.domain.Product;
import vn.phahang.phahang.domain.ProductImage;
import vn.phahang.phahang.dto.ProductImageRequestDTO;
import vn.phahang.phahang.dto.ProductImageResponseDTO;
import vn.phahang.phahang.repository.ProductImageRepository;
import vn.phahang.phahang.repository.ProductRepository;

@Service
public class ProductImageService {
    private final ProductImageRepository imageRepository;
    private final ProductRepository productRepository;

    // Lấy đường dẫn thư mục lưu ảnh từ application.properties
    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;
    private static final int MAX_IMAGES = 5;

    public ProductImageService(ProductImageRepository imageRepository, ProductRepository productRepository) {
        this.imageRepository = imageRepository;
        this.productRepository = productRepository;
    }

    // Kiểm tra xem đã cấu hình đầy đủ thông tin Cloudinary chưa
    private boolean isCloudinaryConfigured() {
        return cloudName != null && !cloudName.isBlank()
                && apiKey != null && !apiKey.isBlank()
                && apiSecret != null && !apiSecret.isBlank();
    }

    // Khởi tạo đối tượng Cloudinary
    private Cloudinary getCloudinaryClient() {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", cloudName);
        config.put("api_key", apiKey);
        config.put("api_secret", apiSecret);
        return new Cloudinary(config);
    }

    // Hàm lưu ảnh nâng cấp: Ưu tiên Cloudinary để không mất ảnh trên Render, fallback về local uploads
    private String saveImageFile(MultipartFile file, Integer productId) {
        // 1. Nếu đã cấu hình Cloudinary -> Upload lên Cloudinary (Lưu vĩnh viễn)
        if (isCloudinaryConfigured()) {
            try {
                Cloudinary cloudinary = getCloudinaryClient();
                Map<?, ?> uploadResult = cloudinary.uploader().upload(
                        file.getBytes(),
                        ObjectUtils.asMap("folder", "phahang/product-" + productId)
                );
                // Trả về URL https://res.cloudinary.com/... lưu thẳng vào DB
                return uploadResult.get("secure_url").toString();
            } catch (IOException e) {
                throw new RuntimeException("Không thể upload ảnh lên Cloudinary", e);
            }
        }

        // 2. Nếu chưa cấu hình Cloudinary -> Chạy logic lưu thư mục local như cũ
        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path productPath = uploadPath.resolve("product-" + productId).normalize();
            if (!productPath.startsWith(uploadPath)) {
                throw new RuntimeException("Đường dẫn lưu ảnh không hợp lệ");
            }
            Files.createDirectories(productPath);
            String extension = file.getContentType() != null && file.getContentType().equalsIgnoreCase("image/png")
                    ? ".png"
                    : ".jpg";
            String fileName = UUID.randomUUID().toString() + extension;
            Path filePath = productPath.resolve(fileName).normalize();
            if (!filePath.startsWith(productPath)) {
                throw new RuntimeException("Đường dẫn file không hợp lệ");
            }
            Files.copy(file.getInputStream(), filePath);
            return "/uploads/product-" + productId + "/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu ảnh lên máy chủ", e);
        }
    }

    // Lấy tất cả ảnh trong bảng Product_Images
    public List<ProductImage> getAllImages() {
        return imageRepository.findAll();
    }

    // Lấy ảnh theo ID
    public Optional<ProductImage> getImageById(Integer id) {
        return imageRepository.findById(id);
    }

    // Lấy danh sách ảnh theo sản phẩm và sắp xếp theo thứ tự
    public List<ProductImage> getImagesByProductId(Integer productId) {
        return imageRepository.findByProduct_ProductIdOrderBySortOrderAsc(productId);
    }

    // Lấy danh sách URL ảnh theo sản phẩm
    public List<String> getImageUrlsByProductId(Integer productId) {
        return getImagesByProductId(productId).stream()
                .limit(MAX_IMAGES)
                .map(image -> toPublicImageUrl(image.getImagePath()))
                .toList();
    }

    // Chuyển đường dẫn ảnh thành URL công khai
    public String toPublicImageUrl(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return imagePath;
        }
        if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
            return imagePath;
        }
        try {
            String path = imagePath.startsWith("/")
                    ? imagePath
                    : "/" + imagePath;
            return ServletUriComponentsBuilder
                    .fromCurrentContextPath()
                    .path(path)
                    .toUriString();
        } catch (IllegalStateException e) {
            return imagePath;
        }
    }

    // Kiểm tra số lượng ảnh hiện có của sản phẩm
    private void checkImageLimit(Integer productId) {
        int imageCount = getImagesByProductId(productId).size();
        if (imageCount >= MAX_IMAGES) {
            throw new RuntimeException("Mỗi sản phẩm chỉ được phép có tối đa 5 ảnh");
        }
    }

    // Kiểm tra định dạng và dung lượng file ảnh
    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ảnh cần tải lên");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("Dung lượng ảnh không được vượt quá 2 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg")
                        || contentType.equalsIgnoreCase("image/png"))) {
            throw new RuntimeException("Chỉ chấp nhận ảnh JPG, JPEG hoặc PNG");
        }
    }

    // Upload ảnh sản phẩm từ máy tính lên máy chủ / Cloudinary
    @Transactional
    public ProductImage uploadImage(Integer productId, MultipartFile file, Integer sortOrder) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
        checkImageLimit(productId);
        validateImage(file);

        int nextSortOrder = getImagesByProductId(productId).stream()
                .map(ProductImage::getSortOrder)
                .filter(order -> order != null)
                .max(Integer::compareTo)
                .orElse(-1) + 1;

        int finalSortOrder = sortOrder != null ? sortOrder : nextSortOrder;
        String imagePath = saveImageFile(file, productId);

        try {
            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setImagePath(imagePath);
            image.setSortOrder(finalSortOrder);
            return imageRepository.save(image);
        } catch (RuntimeException e) {
            deleteImageFile(imagePath);
            throw e;
        }
    }

    // Upload nhiều ảnh cho một sản phẩm
    @Transactional
    public List<ProductImage> uploadMultipleImages(Integer productId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất một ảnh");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
        List<ProductImage> existingImages = getImagesByProductId(productId);

        if (existingImages.size() + files.size() > MAX_IMAGES) {
            throw new RuntimeException(
                    "Sản phẩm hiện có " + existingImages.size()
                            + " ảnh. Chỉ được upload thêm tối đa "
                            + (MAX_IMAGES - existingImages.size()) + " ảnh");
        }

        for (MultipartFile file : files) {
            validateImage(file);
        }

        int nextSortOrder = existingImages.stream()
                .map(ProductImage::getSortOrder)
                .filter(order -> order != null)
                .max(Integer::compareTo)
                .orElse(-1) + 1;

        List<String> savedImagePaths = new ArrayList<>();
        try {
            List<ProductImage> images = new ArrayList<>();
            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                String imagePath = saveImageFile(file, productId);
                savedImagePaths.add(imagePath);

                ProductImage image = new ProductImage();
                image.setProduct(product);
                image.setImagePath(imagePath);
                image.setSortOrder(nextSortOrder + i);
                images.add(image);
            }
            return imageRepository.saveAll(images);
        } catch (RuntimeException e) {
            for (String imagePath : savedImagePaths) {
                try {
                    deleteImageFile(imagePath);
                } catch (RuntimeException cleanupException) {
                    e.addSuppressed(cleanupException);
                }
            }
            throw e;
        }
    }

    // Thêm ảnh bằng đường dẫn có sẵn
    public ProductImage createImage(ProductImageRequestDTO request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
        checkImageLimit(request.getProductId());

        ProductImage image = new ProductImage();
        image.setProduct(product);
        image.setImagePath(request.getImagePath());
        image.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        return imageRepository.save(image);
    }

    // Cập nhật thông tin ảnh
    public Optional<ProductImage> updateImage(Integer id, ProductImageRequestDTO request) {
        return imageRepository.findById(id).map(image -> {
            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
            if (!image.getProduct().getProductId().equals(product.getProductId())) {
                checkImageLimit(product.getProductId());
            }
            image.setProduct(product);
            image.setImagePath(request.getImagePath());
            image.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
            return imageRepository.save(image);
        });
    }

    // Trích xuất public_id từ URL Cloudinary (ví dụ: phahang/product-1/abcxyz)
    private String extractCloudinaryPublicId(String imageUrl) {
        int uploadIndex = imageUrl.indexOf("/upload/");
        if (uploadIndex == -1) {
            return null;
        }
        String pathAfterUpload = imageUrl.substring(uploadIndex + "/upload/".length());
        // Bỏ qua version nếu có (ví dụ: v1712345678/)
        if (pathAfterUpload.matches("^v\\d+/.*")) {
            pathAfterUpload = pathAfterUpload.substring(pathAfterUpload.indexOf('/') + 1);
        }
        int dotIndex = pathAfterUpload.lastIndexOf('.');
        return dotIndex != -1 ? pathAfterUpload.substring(0, dotIndex) : pathAfterUpload;
    }

    // Xóa file ảnh trên máy chủ hoặc Cloudinary
    private void deleteImageFile(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return;
        }

        // 1. Xóa trên Cloudinary nếu là URL của Cloudinary
        if (imagePath.contains("res.cloudinary.com") && isCloudinaryConfigured()) {
            try {
                String publicId = extractCloudinaryPublicId(imagePath);
                if (publicId != null && !publicId.isBlank()) {
                    getCloudinaryClient().uploader().destroy(publicId, ObjectUtils.emptyMap());
                }
            } catch (IOException e) {
                throw new RuntimeException("Không thể xóa file ảnh trên Cloudinary", e);
            }
            return;
        }

        // 2. Xóa file local nếu có đường dẫn /uploads/
        try {
            if (!imagePath.startsWith("/uploads/")) {
                return;
            }
            String relativePath = imagePath.substring("/uploads/".length());
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path filePath = uploadPath.resolve(relativePath).normalize();
            if (filePath.startsWith(uploadPath)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Không thể xóa file ảnh", e);
        }
    }

    // Xóa ảnh trong database và file ảnh trên máy chủ / Cloudinary
    @Transactional
    public void deleteImage(Integer id) {
        ProductImage image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ảnh"));
        deleteImageFile(image.getImagePath());
        imageRepository.delete(image);
    }

    // Chuyển ProductImage sang ProductImageResponseDTO
    public ProductImageResponseDTO convertToDTO(ProductImage image) {
        ProductImageResponseDTO dto = new ProductImageResponseDTO();
        dto.setImageId(image.getImageId());
        dto.setProductId(image.getProduct().getProductId());
        dto.setImagePath(image.getImagePath());
        dto.setSortOrder(image.getSortOrder());
        return dto;
    }
}