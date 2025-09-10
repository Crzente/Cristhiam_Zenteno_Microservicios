package bo.edu.ucb.microservices.accounting.service;

import bo.edu.ucb.microservices.accounting.dto.JournalDto;
import bo.edu.ucb.microservices.accounting.entity.Journal;
import bo.edu.ucb.microservices.accounting.repository.JournalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class JournalService {
    
    @Autowired
    private JournalRepository journalRepository;
    
    public List<Journal> getAllJournalEntries() {
        return journalRepository.findAll();
    }
    
    public Optional<Journal> getJournalEntryById(Long id) {
        return journalRepository.findById(id);
    }
    
    public Optional<Journal> getJournalEntryByNumber(String journalEntryNumber) {
        return journalRepository.findByJournalEntryNumber(journalEntryNumber);
    }
    
    /**
     * Registers a new journal entry
     * @param journalDto The journal entry data
     * @return The created Journal entity
     */
    public Journal registerJournal(JournalDto journalDto) {
        // Validaciones básicas
        if (journalDto == null) {
            throw new IllegalArgumentException("JournalDto cannot be null");
        }
        
        if (journalDto.getAccountCode() == null || journalDto.getAccountCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Account code is required");
        }
        
        if (journalDto.getAccountName() == null || journalDto.getAccountName().trim().isEmpty()) {
            throw new IllegalArgumentException("Account name is required");
        }
        
        if (journalDto.getDescription() == null || journalDto.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }
        
        if (journalDto.getAmount() == null || journalDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        
        if (journalDto.getBalanceType() == null || 
            (!journalDto.getBalanceType().equals("D") && !journalDto.getBalanceType().equals("C"))) {
            throw new IllegalArgumentException("Balance type must be 'D' (Debit) or 'C' (Credit)");
        }
        
        if (journalDto.getCreatedBy() == null || journalDto.getCreatedBy().trim().isEmpty()) {
            throw new IllegalArgumentException("Created by is required");
        }
        
        // Crear nueva entrada de diario
        Journal journal = new Journal();
        
        // Generar número de entrada único
        String journalEntryNumber = generateJournalEntryNumber();
        journal.setJournalEntryNumber(journalEntryNumber);
        
        // Configurar campos básicos
        journal.setAccountCode(journalDto.getAccountCode().trim());
        journal.setAccountName(journalDto.getAccountName().trim());
        journal.setDescription(journalDto.getDescription().trim());
        journal.setCreatedBy(journalDto.getCreatedBy().trim());
        
        // Configurar fechas
        LocalDate transactionDate = journalDto.getTransactionDate() != null 
            ? journalDto.getTransactionDate() 
            : LocalDate.now();
        journal.setTransactionDate(transactionDate);
        journal.setPostingDate(LocalDate.now());
        
        // Calcular y asignar montos según el tipo de balance
        BigDecimal amount = journalDto.getAmount();
        if ("D".equals(journalDto.getBalanceType())) {
            journal.setDebitAmount(amount);
            journal.setCreditAmount(BigDecimal.ZERO);
            journal.setBalanceType(Journal.BalanceType.D);
        } else {
            journal.setDebitAmount(BigDecimal.ZERO);
            journal.setCreditAmount(amount);
            journal.setBalanceType(Journal.BalanceType.C);
        }
        
        // Configurar campos opcionales
        if (journalDto.getReferenceNumber() != null && !journalDto.getReferenceNumber().trim().isEmpty()) {
            journal.setReferenceNumber(journalDto.getReferenceNumber().trim());
        }
        
        if (journalDto.getDepartment() != null && !journalDto.getDepartment().trim().isEmpty()) {
            journal.setDepartment(journalDto.getDepartment().trim());
        }
        
        if (journalDto.getCostCenter() != null && !journalDto.getCostCenter().trim().isEmpty()) {
            journal.setCostCenter(journalDto.getCostCenter().trim());
        }
        
        if (journalDto.getNotes() != null && !journalDto.getNotes().trim().isEmpty()) {
            journal.setNotes(journalDto.getNotes().trim());
        }
        
        // Configurar valores por defecto
        journal.setCurrencyCode("USD");
        journal.setExchangeRate(BigDecimal.ONE);
        journal.setStatus(Journal.Status.DRAFT);
        
        // Guardar en la base de datos
        return journalRepository.save(journal);
    }
    
    /**
     * Genera un número único para la entrada de diario
     * Formato: JE-YYYYMMDD-HHMMSS
     */
    private String generateJournalEntryNumber() {
        LocalDate now = LocalDate.now();
        long timestamp = System.currentTimeMillis() % 100000; // últimos 5 dígitos del timestamp
        return String.format("JE-%s-%05d", 
            now.format(DateTimeFormatter.ofPattern("yyyyMMdd")), 
            timestamp);
    }
    
    public Journal updateJournal(Journal journal) {
        if (journal.getId() == null || !journalRepository.existsById(journal.getId())) {
            throw new IllegalArgumentException("Journal entry with ID " + journal.getId() + " not found");
        }
        return journalRepository.save(journal);
    }
    
    public void deleteJournal(Long id) {
        if (!journalRepository.existsById(id)) {
            throw new IllegalArgumentException("Journal entry with ID " + id + " not found");
        }
        journalRepository.deleteById(id);
    }
    
    public List<Journal> getJournalEntriesByAccountCode(String accountCode) {
        return journalRepository.findByAccountCode(accountCode);
    }
    
    public List<Journal> getJournalEntriesByStatus(Journal.Status status) {
        return journalRepository.findByStatus(status);
    }
    
    public List<Journal> getJournalEntriesByDateRange(LocalDate startDate, LocalDate endDate) {
        return journalRepository.findByTransactionDateBetween(startDate, endDate);
    }
    
    public List<Journal> getJournalEntriesByCreatedBy(String createdBy) {
        return journalRepository.findByCreatedBy(createdBy);
    }
    
    public List<Journal> getJournalEntriesByDepartment(String department) {
        return journalRepository.findByDepartment(department);
    }
    
    public List<Journal> getJournalEntriesByReferenceNumber(String referenceNumber) {
        return journalRepository.findByReferenceNumber(referenceNumber);
    }
    
    public BigDecimal getTotalDebitAmountByDateRange(LocalDate startDate, LocalDate endDate) {
        return journalRepository.getTotalDebitAmountByDateRange(startDate, endDate);
    }
    
    public BigDecimal getTotalCreditAmountByDateRange(LocalDate startDate, LocalDate endDate) {
        return journalRepository.getTotalCreditAmountByDateRange(startDate, endDate);
    }
    
    public List<Object[]> getJournalEntriesSummaryByStatus() {
        return journalRepository.getJournalEntriesSummaryByStatus();
    }
    
    public List<Object[]> getMonthlyJournalEntriesReport(LocalDate startDate, LocalDate endDate) {
        return journalRepository.getMonthlyJournalEntriesReport(startDate, endDate);
    }
}
