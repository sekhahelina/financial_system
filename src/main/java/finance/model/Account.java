package finance.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Користувач обов'язковий")
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @PositiveOrZero(message = "Баланс не може бути від'ємним")
    private Double balance;

    @NotNull(message = "Валюта обов'язкова")
    @Enumerated(EnumType.STRING)
    private Currency currency;
}