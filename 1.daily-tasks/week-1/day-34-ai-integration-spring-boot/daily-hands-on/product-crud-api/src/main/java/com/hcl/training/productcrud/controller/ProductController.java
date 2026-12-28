package com.hcl.training.productcrud.controller;

import com.hcl.training.productcrud.dto.ProductRequest;
import com.hcl.training.productcrud.dto.ProductResponse;
import com.hcl.training.productcrud.dto.ProductPageResponse;
import com.hcl.training.productcrud.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;
import java.util.Set;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductController {

    private final ProductService productService;
    private static final Set<String> SUPPORTED_SORT_FIELDS =
            Set.of("id", "name", "description", "price", "quantity");

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.create(request);
        URI location = URI.create("/api/products/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ProductPageResponse findAll(
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive @Max(100) int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        Sort springSort = parseSort(sort);
        return productService.findAll(PageRequest.of(page, size, springSort));
    }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable @Positive Long id) {
        return productService.findById(id);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable @Positive Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        if (parts.length < 1 || parts.length > 2) {
            throw new IllegalArgumentException("Sort must use field or field,direction");
        }
        String field = parts[0].trim();
        if (!SUPPORTED_SORT_FIELDS.contains(field)) {
            throw new IllegalArgumentException("Unsupported sorting field: " + field);
        }
        if (parts.length == 1) {
            return Sort.by(field).ascending();
        }
        String direction = parts[1].trim().toLowerCase();
        if (!direction.equals("asc") && !direction.equals("desc")) {
            throw new IllegalArgumentException("Sort direction must be asc or desc");
        }
        return direction.equals("asc") ? Sort.by(field).ascending() : Sort.by(field).descending();
    }
}
