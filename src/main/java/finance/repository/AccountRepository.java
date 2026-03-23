package finance.repository;

import finance.model.Account;
import finance.model.Currency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {

    // Всі рахунки користувача
    List<Account> findByUserId(Long userId);

    // Фільтрація за валютою
    List<Account> findByCurrency(Currency currency);

    // Фільтрація за мінімальним балансом
    List<Account> findByBalanceGreaterThanEqual(Double balance);

    // Баг #7: комбінований фільтр — валюта + мінімальний баланс
    List<Account> findByCurrencyAndBalanceGreaterThanEqual(Currency currency, Double balance);
}