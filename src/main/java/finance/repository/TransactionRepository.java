package finance.repository;

import finance.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Всі операції по рахунку — вхідні та вихідні
    List<Transaction> findByFromAccountIdOrToAccountId(Long fromId, Long toId);

    // Транзакції за період
    List<Transaction> findByTimestampBetween(LocalDateTime from, LocalDateTime to);

    // Виписка по рахунку за період — вхідні та вихідні
    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount.id = :id OR t.toAccount.id = :id) AND t.timestamp BETWEEN :from AND :to")
    List<Transaction> findByAccountAndPeriod(
            @Param("id") Long accountId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    Page<Transaction> findAll(Pageable pageable);
}