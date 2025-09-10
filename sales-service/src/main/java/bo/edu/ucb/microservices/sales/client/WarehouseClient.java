package bo.edu.ucb.microservices.sales.client;

import bo.edu.ucb.microservices.sales.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "warehouse-service")
public interface WarehouseClient {
    
    @GetMapping("/products/{id}")
    ProductDto getProductById(@PathVariable("id") Integer id);
    
    @PostMapping("/products/{id}/decrease-stock")
    ProductDto decreaseStock(@PathVariable("id") Integer id, @RequestParam("quantity") Integer quantity);
    
    @PostMapping("/products/{id}/increase-stock")
    ProductDto increaseStock(@PathVariable("id") Integer id, @RequestParam("quantity") Integer quantity);
    
    @GetMapping("/products/{id}/has-stock")
    Boolean hasStock(@PathVariable("id") Integer id, @RequestParam("quantity") Integer quantity);
}
