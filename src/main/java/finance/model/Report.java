package finance.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "total_sent")
    private Double totalSent;

    @Column(name = "total_received")
    private Double totalReceived;

    @Column(name = "total_transactions")
    private Integer totalTransactions;
}