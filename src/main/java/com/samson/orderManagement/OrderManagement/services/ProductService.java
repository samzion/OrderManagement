package com.samson.orderManagement.OrderManagement.services;

import com.samson.orderManagement.OrderManagement.exceptions.ResourceNotFoundException;
import com.samson.orderManagement.OrderManagement.models.dtos.LoggedInUserDetails;
import com.samson.orderManagement.OrderManagement.models.dtos.ProductDto;
import com.samson.orderManagement.OrderManagement.models.dtos.ProductFilter;
import com.samson.orderManagement.OrderManagement.models.entities.Product;
import com.samson.orderManagement.OrderManagement.models.requests.InsertProductRequest;
import com.samson.orderManagement.OrderManagement.models.requests.UpdateProductStockRequest;
import com.samson.orderManagement.OrderManagement.models.responses.ProductResponse;
import com.samson.orderManagement.OrderManagement.repositories.ProductRepository;
import com.samson.orderManagement.OrderManagement.responses.ProductResponseMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public ProductResponse createProduct(@Valid InsertProductRequest insertProductRequest, Integer merchantId) {
        log.info("Inside createProduct method ProductService");
        ProductDto productDto = new ProductDto(insertProductRequest);
        Product productEntity = modelMapper.map(productDto,Product.class);
        productEntity.setCreatedOn(LocalDateTime.now());
        productEntity.setUpdatedOn(LocalDateTime.now());
        productEntity.setMerchantId(merchantId);
        Product savedProduct = productRepository.save(productEntity);
        return modelMapper.map(savedProduct, ProductResponse.class);
    }

    public Optional<Product> findProduct(Integer productId){
         return productRepository.findById(productId);
    }

    public Product updateProduct(Product product) {
            Product existingProduct = productRepository.findById(product.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + product.getId()));

            existingProduct.setName(product.getName());
            existingProduct.setCategory(product.getCategory());
            existingProduct.setPrice(product.getPrice());
            existingProduct.setStock(product.getStock());
            existingProduct.setUpdatedOn(LocalDateTime.now());
            return productRepository.save(existingProduct);
    }

    public ProductResponseMessage updateProduct(LoggedInUserDetails user, UpdateProductStockRequest request) {


        Product existingProduct = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        ProductResponseMessage productResponse = new ProductResponseMessage();
        if(existingProduct.getMerchantId() != user.getMerchant().getId()){
            productResponse.setMessage("MerchantId mismatch"); //TODO: Do not use message just throw exception.
            productResponse.setProductResponse(null);
            return productResponse;
        }
        if(request.getUpdateStockBy()<0 && request.getUpdateStockBy()*-1 > existingProduct.getStock()){
            productResponse.setMessage("Insufficient stock");
            productResponse.setProductResponse(null);
            return productResponse;
        }
        existingProduct.setStock(existingProduct.getStock()+ request.getUpdateStockBy());
        existingProduct.setUpdatedOn(LocalDateTime.now());
        Product product = productRepository.save(existingProduct);
        ProductResponse productResponse1 = new ProductResponse(product);
        productResponse.setMessage("Stock updated successfully!!!");
        productResponse.setProductResponse(productResponse1);
        return productResponse;
    }

    public List<Product> findProductsByFilter(ProductFilter filter) {
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();

        if (filter.getCategory() != null && !filter.getCategory().isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category"), filter.getCategory()));
        }

        if (filter.getName() != null && !filter.getName().isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
        }

        if (filter.getMinPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
        }

        if (filter.getMaxPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
        }

        if (filter.getMinStock() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("stock"), filter.getMinStock()));
        }

        if (filter.getCreatedAfter() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("createdOn"), filter.getCreatedAfter()));
        }

        return productRepository.findAll(spec);
    }
}
