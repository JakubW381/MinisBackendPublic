package dev.aamgasi.MinisShop.Service;

import dev.aamgasi.MinisShop.Model.Commission;
import dev.aamgasi.MinisShop.Repository.CommissionRepository;
import dev.aamgasi.MinisShop.Repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
public class CommissionService {

    @Autowired
    private CommissionRepository comRepo;
    @Autowired
    private UserRepository userRepo;

    public Commission initializeCommission(
            String clientEmail,
            double price,
            String type,
            String description,
            String adminUsername
    ){
        Commission commission  = new Commission();

        long clientId = userRepo.findByEmail(clientEmail).orElseThrow(
                () -> new EntityNotFoundException("Client not found by ID")
        ).getId();
        commission.setClientId(clientId);
        commission.setCommissionDescription(description);
        commission.setCommissionPrice(price);
        commission.setCommissionType(type);
        commission.setAdminSign(adminUsername);
        commission.setCreationDate(LocalDateTime.now());
        commission.setStatus("Waiting fo payment");
        commission.setPaid(false);
        commission.setPublicCommissionSignature("comSgn_"+UUID.randomUUID());
        return save(commission);
    }

    public boolean validateCommissionPaymentProcess(Long userId, int commissionId) {
        Commission commission = comRepo.findById(commissionId).orElseThrow(
                () -> new EntityNotFoundException("Invalid commission ID")
        );

        return Objects.equals(commission.getClientId(), userId)
                && commission.getCommissionPrice() > 0.0
                && commission.getStripeSessionId() == null
                && commission.getTransactionDate() == null;
    }


    public Commission save(Commission commission){
        return comRepo.save(commission);
    }
}
