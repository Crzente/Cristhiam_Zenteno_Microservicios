package bo.edu.ucb.microservices.sales.service;

import bo.edu.ucb.microservices.sales.client.AccountingClient;
import bo.edu.ucb.microservices.sales.client.WarehouseClient;
import bo.edu.ucb.microservices.sales.dto.SaleDto;
import bo.edu.ucb.microservices.sales.entity.Sale;
import bo.edu.ucb.microservices.sales.repository.SaleRepository;
import bo.edu.ucb.microservices.sales.dto.ProductDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class SaleService {
    
    @Autowired
    private SaleRepository saleRepository;
    
    @Autowired
    private WarehouseClient warehouseClient;
    
    @Autowired
    private AccountingClient accountingClient;
    
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }
    
    public Optional<Sale> getSaleById(Long id) {
        return saleRepository.findById(id);
    }
    
    public Optional<Sale> getSaleBySaleNumber(String saleNumber) {
        return saleRepository.findBySaleNumber(saleNumber);
    }
    
    /**
     * Creates a new sale with SAGA pattern for distributed transactions
     * @param productId The ID of the product to sell
     * @param quantity The quantity to sell
     * @return The created Sale entity
     */
    public Sale createSale(Integer productId, Integer quantity) {
        // Step 1: Validate product exists and has stock
        ProductDto product = warehouseClient.getProductById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product with ID " + productId + " not found");
        }
        
        Boolean hasStock = warehouseClient.hasStock(productId, quantity);
        if (!hasStock) {
            throw new IllegalArgumentException("Insufficient stock for product " + productId);
        }
        
        // Step 2: Create sale record
        Sale sale = new Sale();
        sale.setSaleNumber("SALE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        sale.setProductId(productId);
        sale.setQuantity(quantity);
        sale.setUnitPrice(product.getPrice());
        sale.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        sale.setSaleDate(LocalDate.now());
        sale.setPaymentStatus("pending");
        
        // Save sale first
        Sale savedSale = saleRepository.save(sale);
        
        try {
            // Step 3: Decrease stock in warehouse
            warehouseClient.decreaseStock(productId, quantity);
            
            // Step 4: Register accounting entries
            registerSaleInJournal(savedSale);
            
            // Step 5: Update sale status to completed
            savedSale.setPaymentStatus("paid");
            return saleRepository.save(savedSale);
            
        } catch (Exception e) {
            // SAGA Compensation: Rollback operations
            compensateSale(savedSale, productId, quantity);
            throw new RuntimeException("Sale failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Registers accounting entries for a sale transaction
     */
    private void registerSaleInJournal(Sale sale) {
        // Constants for account codes and names
        final String ACCOUNTS_RECEIVABLE_CODE = "1200";
        final String ACCOUNTS_RECEIVABLE_NAME = "Cuentas por Cobrar";
        final String SALES_REVENUE_CODE = "4100";
        final String SALES_REVENUE_NAME = "Ingresos por Ventas";
        final String CREATED_BY = "SISTEMA_VENTAS";
        final String DEPARTMENT = "VENTAS";
        
        // Create debit entry for Accounts Receivable
        bo.edu.ucb.microservices.sales.dto.JournalDto debitDto = new bo.edu.ucb.microservices.sales.dto.JournalDto(
            ACCOUNTS_RECEIVABLE_CODE,
            ACCOUNTS_RECEIVABLE_NAME,
            "Venta - " + sale.getSaleNumber() + " - Producto ID: " + sale.getProductId(),
            sale.getTotalAmount(),
            "D", // Debit
            CREATED_BY
        );
        debitDto.setReferenceNumber(sale.getSaleNumber());
        debitDto.setDepartment(DEPARTMENT);
        debitDto.setTransactionDate(LocalDate.now());
        debitDto.setNotes("Registro automático por venta de producto");
        
        // Create credit entry for Sales Revenue
        bo.edu.ucb.microservices.sales.dto.JournalDto creditDto = new bo.edu.ucb.microservices.sales.dto.JournalDto(
            SALES_REVENUE_CODE,
            SALES_REVENUE_NAME,
            "Venta - " + sale.getSaleNumber() + " - Producto ID: " + sale.getProductId(),
            sale.getTotalAmount(),
            "C", // Credit
            CREATED_BY
        );
        creditDto.setReferenceNumber(sale.getSaleNumber());
        creditDto.setDepartment(DEPARTMENT);
        creditDto.setTransactionDate(LocalDate.now());
        creditDto.setNotes("Registro automático por venta de producto");
        
        // Register both journal entries
        accountingClient.registerJournal(debitDto);
        accountingClient.registerJournal(creditDto);
    }
    
    /**
     * SAGA Compensation: Rollback operations in case of failure
     */
    private void compensateSale(Sale sale, Integer productId, Integer quantity) {
        try {
            // Rollback: Increase stock back
            warehouseClient.increaseStock(productId, quantity);
            
            // Update sale status to cancelled
            sale.setPaymentStatus("cancelled");
            saleRepository.save(sale);
            
        } catch (Exception e) {
            // Log compensation failure
            System.err.println("Failed to compensate sale " + sale.getSaleNumber() + ": " + e.getMessage());
        }
    }
    
    public Sale updateSale(Sale sale) {
        if (sale.getId() == null || !saleRepository.existsById(sale.getId())) {
            throw new IllegalArgumentException("Sale with ID " + sale.getId() + " not found");
        }
        return saleRepository.save(sale);
    }
    
    public void deleteSale(Long id) {
        if (!saleRepository.existsById(id)) {
            throw new IllegalArgumentException("Sale with ID " + id + " not found");
        }
        saleRepository.deleteById(id);
    }
    
    public List<Sale> getSalesByProductId(Integer productId) {
        return saleRepository.findByProductId(productId);
    }
    
    public List<Sale> getSalesByCustomerId(Integer customerId) {
        return saleRepository.findByCustomerId(customerId);
    }
    
    public List<Sale> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleRepository.findBySaleDateBetween(startDate, endDate);
    }
    
    public List<Sale> getPendingPayments() {
        return saleRepository.findPendingPayments();
    }
}
