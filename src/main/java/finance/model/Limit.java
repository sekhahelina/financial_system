package finance.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "limits")
public class Limit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Рахунок обов'язковий")
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @Positive(message = "Денний ліміт має бути більшим за нуль")
    @Column(name = "daily_limit")
    private Double dailyLimit;

    // скільки вже витрачено сьогодні
    @Column(name = "spent_today")
    private Double spentToday = 0.0;

    // дата для скидання spentToday на наступний день
    @Column(name = "limit_date")
    private LocalDate limitDate;
}