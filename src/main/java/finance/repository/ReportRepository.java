package finance.repository;

import finance.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    // Всі звіти по рахунку
    List<Report> findByAccountId(Long accountId);
}