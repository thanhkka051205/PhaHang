package vn.phahang.phahang.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import vn.phahang.phahang.domain.Product;
import vn.phahang.phahang.domain.ProductImage;
import vn.phahang.phahang.domain.ProductVariant;
import vn.phahang.phahang.dto.ProductRequestDTO;
import vn.phahang.phahang.dto.ProductImageRequestDTO;
import vn.phahang.phahang.dto.ProductImageResponseDTO;
import vn.phahang.phahang.dto.ProductVariantRequestDTO;
import vn.phahang.phahang.service.ProductService;
import vn.phahang.phahang.service.ProductImageService;
import vn.phahang.phahang.service.ProductVariantService;

@RestController
@RequestMapping("/api/admin")
public class AdminProductController {
    private final ProductService productService;
    private final ProductImageService imageService;
    private final ProductVariantService variantService;
    public AdminProductController(ProductService productService, ProductImageService imageService, ProductVariantService variantService) {
        this.productService = productService;
        this.imageService = imageService;
        this.variantService = variantService;
    }

    // ==================== PRODUCT ====================

    // API: Thêm sản phẩm
    // POST /api/admin/products
    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductRequestDTO request) {
        Product saved = productService.createProduct(request);
        return ResponseEntity.ok(productService.convertToDTO(saved));
    }

    // API: Cập nhật sản phẩm
    // PUT /api/admin/products/{id}
    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Integer id, @Valid @RequestBody ProductRequestDTO request) {
        return productService.updateProduct(id, request)
            .map(productService::convertToDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // API: Xóa sản phẩm
    // DELETE /api/admin/products/{id}
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
        if (!productService.existsProduct(id)) {
            return ResponseEntity.notFound().build();
        }
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== PRODUCT IMAGE ====================

    // API: Upload một ảnh
    // POST /api/admin/product-images/upload
    @PostMapping(value = "/product-images/upload", 
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImageResponseDTO> uploadImage(
            @RequestParam("productId") Integer productId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "sortOrder", required = false) Integer sortOrder) {
        ProductImage image = imageService.uploadImage(productId, file, sortOrder);
        return ResponseEntity.ok(imageService.convertToDTO(image));
    }

    // API: Upload nhiều ảnh
    // POST /api/admin/product-images/upload-multiple
    @PostMapping(value = "/product-images/upload-multiple",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<ProductImageResponseDTO>> uploadMultipleImages(
            @RequestParam("productId") Integer productId,
            @RequestParam("files") List<MultipartFile> files) {
        List<ProductImageResponseDTO> response = imageService.uploadMultipleImages(productId, files)
                .stream()
                .map(imageService::convertToDTO)
                .toList();
        return ResponseEntity.ok(response);
    }

    // API: Thêm ảnh bằng đường dẫn có sẵn
    // POST /api/admin/product-images
    @PostMapping("/product-images")
    public ResponseEntity<ProductImageResponseDTO> createImage(@Valid @RequestBody ProductImageRequestDTO request) {
        ProductImage image = imageService.createImage(request);
        return ResponseEntity.ok(imageService.convertToDTO(image));
    }

    // API: Cập nhật ảnh
    // PUT /api/admin/product-images/{id}
    @PutMapping("/product-images/{id}")
    public ResponseEntity<ProductImageResponseDTO> updateImage(@PathVariable Integer id, @Valid @RequestBody ProductImageRequestDTO request) {
        return imageService.updateImage(id, request)
            .map(imageService::convertToDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // API: Xóa ảnh
    // DELETE /api/admin/product-images/{id}
    @DeleteMapping("/product-images/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Integer id) {
        if (imageService.getImageById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        imageService.deleteImage(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== PRODUCT VARIANT ====================

    // API: Thêm biến thể
    // POST /api/admin/product-variants
    @PostMapping("/product-variants")
    public ResponseEntity<?> createVariant(@Valid @RequestBody ProductVariantRequestDTO request) {
        try {
            ProductVariant saved = variantService.createVariant(request);
            return ResponseEntity.ok(variantService.convertToDTO(saved));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // API: Cập nhật biến thể
    // PUT /api/admin/product-variants/{id}
    @PutMapping("/product-variants/{id}")
    public ResponseEntity<?> updateVariant(@PathVariable Integer id, @Valid @RequestBody ProductVariantRequestDTO request) {
        try {
            return variantService.updateVariant(id, request)
                    .map(variantService::convertToDTO)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // API: Xóa biến thể
    // DELETE /api/admin/product-variants/{id}
    @DeleteMapping("/product-variants/{id}")
    public ResponseEntity<Void> deleteVariant(@PathVariable Integer id) {
        if (variantService.getVariantById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        variantService.deleteVariant(id);
        return ResponseEntity.noContent().build();
    }
}