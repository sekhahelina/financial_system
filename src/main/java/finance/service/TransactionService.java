package finance.service;

import finance.exception.FraudExceptionHandler;
import finance.exception.TransactionExceptionHandler;
import finance.model.Account;
import finance.model.Transaction;
import finance.repository.AccountRepository;
import finance.repository.TransactionRepository;
import finance.exception.AccountExceptionHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final FraudService fraudService;
    private final LimitService limitService;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository,
                              FraudService fraudService,
                              LimitService limitService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.fraudService = fraudService;
        this.limitService = limitService;
    }

    @Transactional
    public Transaction process(Long fromAccountId, Long toAccountId, Double amount) {

        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new AccountExceptionHandler.AccountNotFoundException(fromAccountId));
        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new AccountExceptionHandler.AccountNotFoundException(toAccountId));

        // 1. Перевірка fraud
        if (fraudService.isSuspicious(amount)) {
            throw new FraudExceptionHandler.FraudDetectedException(amount);
        }

        // 2. Перевірка денного ліміту
        limitService.checkAndUpdateLimit(fromAccountId, amount);

        if (fromAccount.getBalance() < amount) {
            throw new TransactionExceptionHandler.InsufficientFundsException(fromAccountId);
        }
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // 4. Зберігаємо транзакцію
        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setStatus("COMPLETED");
        transaction.setTimestamp(LocalDateTime.now());
        return transactionRepository.save(transaction);
    }

    public Optional<Transaction> getById(Long id) {
        return transactionRepository.findById(id);
    }

    public void delete(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new TransactionExceptionHandler.TransactionNotFoundException(id);
        }
        transactionRepository.deleteById(id);
    }

    public Page<Transaction> getAllPaged(Pageable pageable) {
        return transactionRepository.findAll(pageable);
    }

    public List<Transaction> getByAccount(Long accountId) {
        return transactionRepository.findByFromAccountIdOrToAccountId(accountId, accountId);
    }

    public List<Transaction> getByPeriod(LocalDateTime from, LocalDateTime to) {
        return transactionRepository.findByTimestampBetween(from, to);
    }


    public List<Transaction> getByAccountAndPeriod(Long accountId,
                                                   LocalDateTime from,
                                                   LocalDateTime to) {
        return transactionRepository.findByAccountAndPeriod(accountId, from, to);
    }
}