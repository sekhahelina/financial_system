package finance.controller;

import finance.exception.AccountExceptionHandler;
import finance.model.Account;
import finance.model.Currency;
import finance.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // GET /api/accounts
    // GET /api/accounts?currency=UAH
    // GET /api/accounts?minBalance=1000
    @GetMapping
    public List<Account> getAll(@RequestParam(required = false) Currency currency,
                                @RequestParam(required = false) Double minBalance) {
        return accountService.getFiltered(currency, minBalance);
    }

    // GET /api/accounts/{id}
    @GetMapping("/{id}")
    public Account getById(@PathVariable Long id) {
        return accountService.getById(id)
                .orElseThrow(() -> new AccountExceptionHandler.AccountNotFoundException(id));
    }

    // GET /api/accounts/user/{userId}
    @GetMapping("/user/{userId}")
    public List<Account> getByUser(@PathVariable Long userId) {
        return accountService.getByUser(userId);
    }

    // POST /api/accounts
    @PostMapping
    public ResponseEntity<Account> create(@Valid @RequestBody Account account) {
        return new ResponseEntity<>(accountService.create(account), HttpStatus.CREATED);
    }

    // PUT /api/accounts/{id}
    @PutMapping("/{id}")
    public Account update(@PathVariable Long id, @Valid @RequestBody Account account) {
        return accountService.update(id, account);
    }

    // DELETE /api/accounts/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}