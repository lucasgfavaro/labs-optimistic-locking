package com.lgf.locking.optimistic.controllers;

import com.lgf.locking.optimistic.repository.ProductRepository;
import com.lgf.locking.optimistic.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/products")
@Tag(name = "Products", description = "Operations on products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    @Operation(summary = "Get all products", description = "Returns the complete list of products")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Returns a product by its identifier")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Optional<Product> product = productRepository.findById(id);
        return product.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create product", description = "Creates a new product")
    public Product createProduct(@RequestBody Product product) {
        // Asegurar que la versión se inicializa en 0 para nuevos productos
        product.setVersion(0);
        return productRepository.save(product);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product", description = "Updates the data of an existing product with optimistic locking")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        try {
            Optional<Product> optionalProduct = productRepository.findById(id);
            if (optionalProduct.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Product existingProduct = optionalProduct.get();

            // Verificar si hay conflicto de versión (solo si el cliente envía versión >= 0)
            if (productDetails.getVersion() >= 0 &&
                productDetails.getVersion() != existingProduct.getVersion()) {
                // Conflicto de versión detectado
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Optimistic locking conflict");
                error.put("message", "The product has been modified by another user. Please refresh and try again.");
                error.put("currentVersion", existingProduct.getVersion());
                error.put("attemptedVersion", productDetails.getVersion());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            }

            // Actualizar los campos (manteniendo la versión actual)
            existingProduct.setName(productDetails.getName());
            if (productDetails.getStock() > 0) {
                existingProduct.setStock(productDetails.getStock());
            }

            Product savedProduct = productRepository.save(existingProduct);
            return ResponseEntity.ok(savedProduct);

        } catch (ObjectOptimisticLockingFailureException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Optimistic locking failure");
            error.put("message", "The product was modified by another transaction. Please retry the operation.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
    }

    @PutMapping("/{id}/stock")
    @Operation(summary = "Update product stock", description = "Updates only the stock of a product with version control")
    public ResponseEntity<?> updateProductStock(@PathVariable Long id,
                                               @RequestParam int newStock,
                                               @RequestParam(required = false) Integer version) {
        try {
            Optional<Product> optionalProduct = productRepository.findById(id);
            if (optionalProduct.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Product product = optionalProduct.get();

            // Verificar versión si se proporciona
            if (version != null && version.intValue() != product.getVersion()) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Version mismatch");
                error.put("message", "The product version does not match. Expected: " + product.getVersion() + ", got: " + version);
                error.put("currentVersion", product.getVersion());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            }

            product.setStock(newStock);
            Product savedProduct = productRepository.save(product);
            return ResponseEntity.ok(savedProduct);

        } catch (ObjectOptimisticLockingFailureException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Concurrent modification");
            error.put("message", "Stock was modified by another transaction during the update.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Deletes a product by its identifier")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> handleOptimisticLockingFailure(ObjectOptimisticLockingFailureException e) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", "Optimistic Locking Failure");
        error.put("message", "The resource you are trying to update has been modified by another user. Please refresh and try again.");
        error.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}
