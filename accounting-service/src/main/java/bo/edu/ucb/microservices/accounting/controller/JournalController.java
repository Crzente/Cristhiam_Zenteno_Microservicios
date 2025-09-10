package bo.edu.ucb.microservices.accounting.controller;

import bo.edu.ucb.microservices.accounting.dto.JournalDto;
import bo.edu.ucb.microservices.accounting.entity.Journal;
import bo.edu.ucb.microservices.accounting.service.JournalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/journal")
public class JournalController {
    
    @Autowired
    private JournalService journalService;
    
    @GetMapping
    public ResponseEntity<List<Journal>> getAllJournalEntries() {
        List<Journal> journalEntries = journalService.getAllJournalEntries();
        return ResponseEntity.ok(journalEntries);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Journal> getJournalEntryById(@PathVariable Long id) {
        Optional<Journal> journal = journalService.getJournalEntryById(id);
        return journal.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/number/{journalEntryNumber}")
    public ResponseEntity<Journal> getJournalEntryByNumber(@PathVariable String journalEntryNumber) {
        Optional<Journal> journal = journalService.getJournalEntryByNumber(journalEntryNumber);
        return journal.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Journal> registerJournal(@RequestBody JournalDto journalDto) {
        try {
            Journal journal = journalService.registerJournal(journalDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(journal);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Journal> updateJournal(@PathVariable Long id, @RequestBody Journal journal) {
        try {
            journal.setId(id);
            Journal updatedJournal = journalService.updateJournal(journal);
            return ResponseEntity.ok(updatedJournal);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJournal(@PathVariable Long id) {
        try {
            journalService.deleteJournal(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/account/{accountCode}")
    public ResponseEntity<List<Journal>> getJournalEntriesByAccountCode(@PathVariable String accountCode) {
        List<Journal> journalEntries = journalService.getJournalEntriesByAccountCode(accountCode);
        return ResponseEntity.ok(journalEntries);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Journal>> getJournalEntriesByStatus(@PathVariable Journal.Status status) {
        List<Journal> journalEntries = journalService.getJournalEntriesByStatus(status);
        return ResponseEntity.ok(journalEntries);
    }
    
    @GetMapping("/date-range")
    public ResponseEntity<List<Journal>> getJournalEntriesByDateRange(@RequestParam LocalDate startDate, 
                                                                     @RequestParam LocalDate endDate) {
        List<Journal> journalEntries = journalService.getJournalEntriesByDateRange(startDate, endDate);
        return ResponseEntity.ok(journalEntries);
    }
    
    @GetMapping("/created-by/{createdBy}")
    public ResponseEntity<List<Journal>> getJournalEntriesByCreatedBy(@PathVariable String createdBy) {
        List<Journal> journalEntries = journalService.getJournalEntriesByCreatedBy(createdBy);
        return ResponseEntity.ok(journalEntries);
    }
    
    @GetMapping("/department/{department}")
    public ResponseEntity<List<Journal>> getJournalEntriesByDepartment(@PathVariable String department) {
        List<Journal> journalEntries = journalService.getJournalEntriesByDepartment(department);
        return ResponseEntity.ok(journalEntries);
    }
    
    @GetMapping("/reference/{referenceNumber}")
    public ResponseEntity<List<Journal>> getJournalEntriesByReferenceNumber(@PathVariable String referenceNumber) {
        List<Journal> journalEntries = journalService.getJournalEntriesByReferenceNumber(referenceNumber);
        return ResponseEntity.ok(journalEntries);
    }
    
    @GetMapping("/totals/debit")
    public ResponseEntity<BigDecimal> getTotalDebitAmountByDateRange(@RequestParam LocalDate startDate, 
                                                                    @RequestParam LocalDate endDate) {
        BigDecimal totalDebit = journalService.getTotalDebitAmountByDateRange(startDate, endDate);
        return ResponseEntity.ok(totalDebit);
    }
    
    @GetMapping("/totals/credit")
    public ResponseEntity<BigDecimal> getTotalCreditAmountByDateRange(@RequestParam LocalDate startDate, 
                                                                     @RequestParam LocalDate endDate) {
        BigDecimal totalCredit = journalService.getTotalCreditAmountByDateRange(startDate, endDate);
        return ResponseEntity.ok(totalCredit);
    }
    
    @GetMapping("/summary/status")
    public ResponseEntity<List<Object[]>> getJournalEntriesSummaryByStatus() {
        List<Object[]> summary = journalService.getJournalEntriesSummaryByStatus();
        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/report/monthly")
    public ResponseEntity<List<Object[]>> getMonthlyJournalEntriesReport(@RequestParam LocalDate startDate, 
                                                                        @RequestParam LocalDate endDate) {
        List<Object[]> report = journalService.getMonthlyJournalEntriesReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }
}
