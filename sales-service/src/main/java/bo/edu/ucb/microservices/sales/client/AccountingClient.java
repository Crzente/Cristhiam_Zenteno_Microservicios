package bo.edu.ucb.microservices.sales.client;

import bo.edu.ucb.microservices.sales.dto.JournalDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "accounting-service")
public interface AccountingClient {
    
    @PostMapping("/journal")
    Object registerJournal(@RequestBody JournalDto journalDto);
}
