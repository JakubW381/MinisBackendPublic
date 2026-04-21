package dev.aamgasi.MinisShop.Security.DTO;


import dev.aamgasi.MinisShop.Model.Commission;
import dev.aamgasi.MinisShop.Model.Transaction;
import lombok.Data;

import java.util.List;

@Data
public class SafeUserInfo {
    private String username;
    private String email;
    private List<Transaction> transactions;
    private List<Commission> commissions;
}
