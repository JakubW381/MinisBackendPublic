package dev.aamgasi.MinisShop.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @Column(name = "buyer_id")
    private Long buyerId;

    @ManyToMany
    @JoinTable(
            name = "transaction_post_items",
            joinColumns = @JoinColumn(name = "transaction_id"),
            inverseJoinColumns = @JoinColumn(name = "post_item_id")
    )
    private List<PostItem> transactionItems;

    private double totalAmount;
    private LocalDateTime transactionDate;
    private String stripeSessionId;

    @PrePersist
    public void prePersist() {
        transactionDate = LocalDateTime.now();
    }
}
