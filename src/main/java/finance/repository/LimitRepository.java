package finance.repository;

import finance.model.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LimitRepository extends JpaRepository<Limit, Long> {

    // Знайти ліміт по рахунку
    Optional<Limit> findByAccountId(Long accountId);
}