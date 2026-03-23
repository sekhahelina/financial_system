package finance.service;

import finance.exception.AccountExceptionHandler;
import finance.exception.UserExceptionHandler;
import finance.model.Account;
import finance.model.Currency;
import finance.model.User;
import finance.repository.AccountRepository;
import finance.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository repository;
    private final UserService userService;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository repository,
                          UserService userService,
                          TransactionRepository transactionRepository) {
        this.repository = repository;
        this.userService = userService;
        this.transactionRepository = transactionRepository;
    }

    public List<Account> getAll() {
        return repository.findAll();
    }

    // Баг #7: якщо передано обидва параметри — застосовуємо обидва фільтри
    public List<Account> getFiltered(Currency currency, Double minBalance) {
        if (currency != null && minBalance != null) {
            return repository.findByCurrencyAndBalanceGreaterThanEqual(currency, minBalance);
        }
        if (currency != null) return repository.findByCurrency(currency);
        if (minBalance != null) return repository.findByBalanceGreaterThanEqual(minBalance);
        return repository.findAll();
    }

    public List<Account> getByUser(Long userId) {
        userService.getById(userId)
                .orElseThrow(() -> new UserExceptionHandler.UserNotFoundException(userId));
        return repository.findByUserId(userId);
    }

    public Optional<Account> getById(Long id) {
        return repository.findById(id);
    }

    public Account create(Account account) {
        Long userId = account.getUser().getId();
        User user = userService.getById(userId)
                .orElseThrow(() -> new UserExceptionHandler.UserNotFoundException(userId));
        account.setUser(user);
        return repository.save(account);
    }

    public Account update(Long id, Account updated) {
        Account existing = repository.findById(id)
                .orElseThrow(() -> new AccountExceptionHandler.AccountNotFoundException(id));
        existing.setBalance(updated.getBalance());
        existing.setCurrency(updated.getCurrency());
        return repository.save(existing);
    }

    // Баг #4: раніше видалення падало з SQL constraint violation, якщо є транзакції.
    // Тепер перевіряємо наявність транзакцій перед видаленням.
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new AccountExceptionHandler.AccountNotFoundException(id);
        }
        boolean hasTransactions = !transactionRepository
                .findByFromAccountIdOrToAccountId(id, id).isEmpty();
        if (hasTransactions) {
            throw new AccountExceptionHandler.AccountHasTransactionsException(id);
        }
        repository.deleteById(id);
    }
}