package com.hcl.training.productcrud.repository;

import com.hcl.training.productcrud.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
