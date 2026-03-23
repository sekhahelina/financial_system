package finance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TransactionRequest(

        @NotNull(message = "ID рахунку відправника обов'язковий")
        Long fromAccountId,

        @NotNull(message = "ID рахунку отримувача обов'язковий")
        Long toAccountId,

        @Positive(message = "Сума має бути більшою за нуль")
        Double amount
) {}