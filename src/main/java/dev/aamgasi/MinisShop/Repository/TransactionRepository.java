package dev.aamgasi.MinisShop.Repository;

import dev.aamgasi.MinisShop.Model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    Transaction findByStripeSessionId(String stripeSessionId);
}
