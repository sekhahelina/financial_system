package finance.controller;

import finance.exception.LimitExceptionHandler;
import finance.model.Limit;
import finance.service.LimitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/limits")
public class LimitController {

    private final LimitService limitService;

    public LimitController(LimitService limitService) {
        this.limitService = limitService;
    }

    // GET /api/limits/account/{accountId}
    @GetMapping("/account/{accountId}")
    public Limit getByAccount(@PathVariable Long accountId) {
        return limitService.getByAccount(accountId)
                .orElseThrow(() -> new LimitExceptionHandler.LimitNotFoundException(accountId));
    }

    // POST /api/limits/account/{accountId}?dailyLimit=5000
    @PostMapping("/account/{accountId}")
    public ResponseEntity<Limit> setLimit(@PathVariable Long accountId,
                                          @RequestParam Double dailyLimit) {
        return new ResponseEntity<>(limitService.setLimit(accountId, dailyLimit), HttpStatus.CREATED);
    }
}