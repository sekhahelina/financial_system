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
    private final CurrencyConverter currencyConverter;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository,
                              FraudService fraudService,
                              LimitService limitService,
                              CurrencyConverter currencyConverter) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.fraudService = fraudService;
        this.limitService = limitService;
        this.currencyConverter = currencyConverter;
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

        // 3. Перевірка балансу
        if (fromAccount.getBalance() < amount) {
            throw new TransactionExceptionHandler.InsufficientFundsException(fromAccountId);
        }

        // 4. Конвертація якщо валюти різні
        String fromCurrency = fromAccount.getCurrency().name();
        String toCurrency   = toAccount.getCurrency().name();
        Double convertedAmount = currencyConverter.convert(amount, fromCurrency, toCurrency);

        // 5. Переказ з урахуванням конвертації
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + convertedAmount);
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // 6. Зберігаємо транзакцію
        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setConvertedAmount(convertedAmount);
        transaction.setExchangeRate(
                Math.round((convertedAmount / amount) * 100.0) / 100.0
        );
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