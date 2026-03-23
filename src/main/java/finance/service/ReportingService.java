package finance.service;

import finance.exception.AccountExceptionHandler;
import finance.model.Account;
import finance.model.Report;
import finance.model.Transaction;
import finance.repository.AccountRepository;
import finance.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportingService {

    private final ReportRepository reportRepository;
    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public ReportingService(ReportRepository reportRepository,
                            AccountRepository accountRepository,
                            TransactionService transactionService) {
        this.reportRepository = reportRepository;
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    // Генерація та збереження звіту по рахунку
    public Report generateAndSave(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountExceptionHandler.AccountNotFoundException(accountId));

        List<Transaction> all = transactionService.getByAccount(accountId);

        double totalSent = all.stream()
                .filter(t -> t.getFromAccount().getId().equals(accountId))
                .filter(t -> "COMPLETED".equals(t.getStatus()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalReceived = all.stream()
                .filter(t -> t.getToAccount().getId().equals(accountId))
                .filter(t -> "COMPLETED".equals(t.getStatus()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        // Баг #6: раніше totalTransactions рахував all.size() без фільтрації по статусу,
        // тоді як totalSent/totalReceived фільтрувались по "COMPLETED" — непослідовно.
        long totalTransactions = all.stream()
                .filter(t -> "COMPLETED".equals(t.getStatus()))
                .count();

        Report report = new Report();
        report.setAccount(account);
        report.setGeneratedAt(LocalDateTime.now());
        report.setTotalSent(totalSent);
        report.setTotalReceived(totalReceived);
        report.setTotalTransactions((int) totalTransactions);

        return reportRepository.save(report);
    }

    // Отримати всі збережені звіти по рахунку
    public List<Report> getByAccount(Long accountId) {
        accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountExceptionHandler.AccountNotFoundException(accountId));
        return reportRepository.findByAccountId(accountId);
    }

    // Отримати всі звіти
    public List<Report> getAll() {
        return reportRepository.findAll();
    }
}