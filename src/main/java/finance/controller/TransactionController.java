package finance.controller;

import finance.dto.TransactionRequest;
import finance.exception.TransactionExceptionHandler;
import finance.model.Transaction;
import finance.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // POST /api/transactions
    // Body: { "fromAccountId": 1, "toAccountId": 2, "amount": 1000.0 }
    @PostMapping
    public ResponseEntity<Transaction> execute(@RequestBody TransactionRequest request) {
        return new ResponseEntity<>(
                transactionService.process(request.fromAccountId(), request.toAccountId(), request.amount()),
                HttpStatus.CREATED);
    }

    // GET /api/transactions?page=0&size=10&sort=timestamp,desc
    @GetMapping
    public Page<Transaction> getAll(
            @PageableDefault(size = 10, sort = "timestamp") Pageable pageable) {
        return transactionService.getAllPaged(pageable);
    }

    // GET /api/transactions/{id}
    @GetMapping("/{id}")
    public Transaction getById(@PathVariable Long id) {
        return transactionService.getById(id)
                .orElseThrow(() -> new TransactionExceptionHandler.TransactionNotFoundException(id));
    }

    // DELETE /api/transactions/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/transactions/account/{id}
    @GetMapping("/account/{id}")
    public List<Transaction> getByAccount(@PathVariable Long id) {
        return transactionService.getByAccount(id);
    }

    // GET /api/transactions/history?from=2026-01-01T00:00:00&to=2026-03-31T23:59:59
    @GetMapping("/history")
    public List<Transaction> getByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return transactionService.getByPeriod(from, to);
    }

    // GET /api/transactions/account/{id}/history?from=...&to=...
    @GetMapping("/account/{id}/history")
    public List<Transaction> getByAccountAndPeriod(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return transactionService.getByAccountAndPeriod(id, from, to);
    }
}