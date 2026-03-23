package finance.service;

import finance.exception.AccountExceptionHandler;
import finance.exception.LimitExceptionHandler;
import finance.model.Account;
import finance.model.Limit;
import finance.repository.AccountRepository;
import finance.repository.LimitRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class LimitService {

    private final LimitRepository limitRepository;
    private final AccountRepository accountRepository;

    public LimitService(LimitRepository limitRepository,
                        AccountRepository accountRepository) {
        this.limitRepository = limitRepository;
        this.accountRepository = accountRepository;
    }

    // Встановити або оновити ліміт для рахунку
    public Limit setLimit(Long accountId, Double dailyLimit) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountExceptionHandler.AccountNotFoundException(accountId));

        Limit limit = limitRepository.findByAccountId(accountId)
                .orElse(new Limit());

        limit.setAccount(account);
        limit.setDailyLimit(dailyLimit);
        limit.setSpentToday(0.0);
        limit.setLimitDate(LocalDate.now());
        return limitRepository.save(limit);
    }

    public Optional<Limit> getByAccount(Long accountId) {
        return limitRepository.findByAccountId(accountId);
    }

    // Перевірка ліміту перед транзакцією і оновлення витраченої суми
    public void checkAndUpdateLimit(Long accountId, Double amount) {
        Optional<Limit> limitOpt = limitRepository.findByAccountId(accountId);

        if (limitOpt.isEmpty()) return; // ліміт не встановлено — дозволяємо

        Limit limit = limitOpt.get();

        // Якщо новий день — скидаємо лічильник
        if (!LocalDate.now().equals(limit.getLimitDate())) {
            limit.setSpentToday(0.0);
            limit.setLimitDate(LocalDate.now());
        }

        if (limit.getSpentToday() + amount > limit.getDailyLimit()) {
            throw new LimitExceptionHandler.DailyLimitExceededException(limit.getDailyLimit());
        }

        limit.setSpentToday(limit.getSpentToday() + amount);
        limitRepository.save(limit);
    }
}