package finance.controller;

import finance.model.Report;
import finance.service.ReportingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    // GET /api/reports
    @GetMapping
    public List<Report> getAll() {
        return reportingService.getAll();
    }

    // GET /api/reports/account/{accountId}
    @GetMapping("/account/{accountId}")
    public List<Report> getByAccount(@PathVariable Long accountId) {
        return reportingService.getByAccount(accountId);
    }

    // POST /api/reports/account/{accountId} — генерує і зберігає звіт
    @PostMapping("/account/{accountId}")
    public ResponseEntity<Report> generate(@PathVariable Long accountId) {
        return new ResponseEntity<>(reportingService.generateAndSave(accountId), HttpStatus.CREATED);
    }
}