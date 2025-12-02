package com.samson.orderManagement.OrderManagement.repositories;

import com.samson.orderManagement.OrderManagement.models.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository  extends JpaRepository<Product, Integer>, JpaSpecificationExecutor<Product> {

}
