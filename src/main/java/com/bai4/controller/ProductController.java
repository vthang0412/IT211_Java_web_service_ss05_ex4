package com.bai4.controller;

import com.bai4.entity.Product;
import com.bai4.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // GET: Lấy danh sách sản phẩm
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // GET: Lấy sản phẩm theo id
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(
            @PathVariable Long id
    ) {

        Product product = productRepository.findById(id)
                .orElse(null);

        if (product == null) {
            return ResponseEntity
                    .status(404)
                    .body("Không tìm thấy sản phẩm với id = " + id);
        }

        return ResponseEntity.ok(product);
    }

    // POST: Thêm sản phẩm mới
    @PostMapping
    public ResponseEntity<?> createProduct(
            @Valid @RequestBody Product product
    ) {

        Product savedProduct = productRepository.save(product);

        return ResponseEntity
                .status(201)
                .body(savedProduct);
    }

    // PUT: Cập nhật toàn bộ sản phẩm
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product
    ) {

        if (!productRepository.existsById(id)) {
            return ResponseEntity
                    .status(404)
                    .body("Không tìm thấy sản phẩm với id = " + id);
        }

        product.setId(id);

        Product updatedProduct = productRepository.save(product);

        return ResponseEntity.ok(updatedProduct);
    }

    // PATCH: Cập nhật một phần sản phẩm
    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates
    ) {

        Product product = productRepository.findById(id)
                .orElse(null);

        if (product == null) {
            return ResponseEntity
                    .status(404)
                    .body("Không tìm thấy sản phẩm với id = " + id);
        }

        // Cập nhật name
        if (updates.containsKey("name")) {

            String name = updates.get("name").toString();

            if (name.trim().isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body("Tên sản phẩm không được để trống");
            }

            product.setName(name);
        }

        // Cập nhật price
        if (updates.containsKey("price")) {

            double price = Double.parseDouble(
                    updates.get("price").toString()
            );

            if (price <= 0) {
                return ResponseEntity
                        .badRequest()
                        .body("Giá sản phẩm phải lớn hơn 0");
            }

            product.setPrice(price);
        }

        Product updatedProduct = productRepository.save(product);

        return ResponseEntity.ok(updatedProduct);
    }

    // DELETE: Xóa sản phẩm
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id
    ) {

        if (!productRepository.existsById(id)) {
            return ResponseEntity
                    .status(404)
                    .body("Không tìm thấy sản phẩm với id = " + id);
        }

        productRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}