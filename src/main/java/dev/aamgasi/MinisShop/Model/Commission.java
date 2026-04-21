package dev.aamgasi.MinisShop.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Commission {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    private String publicCommissionSignature;

    @Column(name = "client_Id")
    private long clientId;

    private double commissionPrice;
    private String stripeSessionId;
    private LocalDateTime transactionDate;

    private String commissionType;
    private LocalDateTime creationDate;
    private String commissionDescription;
    private String adminSign;
    private String status;
    private boolean paid;
}
