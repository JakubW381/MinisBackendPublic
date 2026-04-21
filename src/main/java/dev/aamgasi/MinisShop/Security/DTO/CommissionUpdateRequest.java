package dev.aamgasi.MinisShop.Security.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommissionUpdateRequest {
    private int id;
    private String signature;
    private long clientId;
    private double price;
    private String stripeSessionId;
    private LocalDateTime transactionDate;
    private String commissionType;
    private LocalDateTime creationDate;
    private String commissionDescription;
    private String adminSign;
    private String status;
    private boolean paid;
}

