package bo.edu.ucb.microservices.warehouse.repository;

import bo.edu.ucb.microservices.warehouse.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Find product by name
    Optional<Product> findByName(String name);
    
    // Find product by sku
    Optional<Product> findBySku(String sku);
}
