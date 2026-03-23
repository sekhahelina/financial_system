package finance.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Рахунок відправника обов'язковий")
    @ManyToOne
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    @NotNull(message = "Рахунок отримувача обов'язковий")
    @ManyToOne
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    @Positive(message = "Сума має бути більшою за нуль")
    private Double amount;

    private LocalDateTime timestamp;
    private String status;
}