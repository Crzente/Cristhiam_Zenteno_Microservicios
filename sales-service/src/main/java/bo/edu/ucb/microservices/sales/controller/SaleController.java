package bo.edu.ucb.microservices.sales.controller;

import bo.edu.ucb.microservices.sales.dto.SaleDto;
import bo.edu.ucb.microservices.sales.entity.Sale;
import bo.edu.ucb.microservices.sales.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/sales")
public class SaleController {
    
    @Autowired
    private SaleService saleService;
    
    @GetMapping
    public ResponseEntity<List<Sale>> getAllSales() {
        List<Sale> sales = saleService.getAllSales();
        return ResponseEntity.ok(sales);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Sale> getSaleById(@PathVariable Long id) {
        Optional<Sale> sale = saleService.getSaleById(id);
        return sale.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/number/{saleNumber}")
    public ResponseEntity<Sale> getSaleBySaleNumber(@PathVariable String saleNumber) {
        Optional<Sale> sale = saleService.getSaleBySaleNumber(saleNumber);
        return sale.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<SaleDto> createSale(@RequestParam Integer productId, 
                                            @RequestParam(defaultValue = "1") Integer quantity) {
        try {
            Sale sale = saleService.createSale(productId, quantity);
            SaleDto saleDto = convertToDto(sale);
            return ResponseEntity.status(HttpStatus.CREATED).body(saleDto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Sale> updateSale(@PathVariable Long id, @RequestBody Sale sale) {
        try {
            sale.setId(id);
            Sale updatedSale = saleService.updateSale(sale);
            return ResponseEntity.ok(updatedSale);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSale(@PathVariable Long id) {
        try {
            saleService.deleteSale(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Sale>> getSalesByProductId(@PathVariable Integer productId) {
        List<Sale> sales = saleService.getSalesByProductId(productId);
        return ResponseEntity.ok(sales);
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Sale>> getSalesByCustomerId(@PathVariable Integer customerId) {
        List<Sale> sales = saleService.getSalesByCustomerId(customerId);
        return ResponseEntity.ok(sales);
    }
    
    @GetMapping("/date-range")
    public ResponseEntity<List<Sale>> getSalesByDateRange(@RequestParam LocalDate startDate, 
                                                         @RequestParam LocalDate endDate) {
        List<Sale> sales = saleService.getSalesByDateRange(startDate, endDate);
        return ResponseEntity.ok(sales);
    }
    
    @GetMapping("/pending-payments")
    public ResponseEntity<List<Sale>> getPendingPayments() {
        List<Sale> sales = saleService.getPendingPayments();
        return ResponseEntity.ok(sales);
    }
    
    /**
     * Converts a Sale entity to SaleDto
     */
    private SaleDto convertToDto(Sale sale) {
        SaleDto dto = new SaleDto();
        dto.setId(sale.getId());
        dto.setSaleNumber(sale.getSaleNumber());
        dto.setProductId(sale.getProductId());
        dto.setQuantity(sale.getQuantity());
        dto.setUnitPrice(sale.getUnitPrice());
        dto.setTotalAmount(sale.getTotalAmount());
        dto.setDiscountPercentage(sale.getDiscountPercentage());
        dto.setDiscountAmount(sale.getDiscountAmount());
        dto.setFinalAmount(sale.getFinalAmount());
        dto.setSaleDate(sale.getSaleDate());
        dto.setCustomerId(sale.getCustomerId());
        dto.setCustomerName(sale.getCustomerName());
        dto.setSalesperson(sale.getSalesperson());
        dto.setPaymentMethod(sale.getPaymentMethod());
        dto.setPaymentStatus(sale.getPaymentStatus());
        dto.setNotes(sale.getNotes());
        dto.setCreatedAt(sale.getCreatedAt());
        dto.setUpdatedAt(sale.getUpdatedAt());
        return dto;
    }
}
