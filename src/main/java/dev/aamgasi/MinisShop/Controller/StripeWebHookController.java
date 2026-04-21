package dev.aamgasi.MinisShop.Controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import dev.aamgasi.MinisShop.Model.Commission;
import dev.aamgasi.MinisShop.Model.PostItem;
import dev.aamgasi.MinisShop.Model.Transaction;
import dev.aamgasi.MinisShop.Model.User;
import dev.aamgasi.MinisShop.Repository.CommissionRepository;
import dev.aamgasi.MinisShop.Repository.PostItemRepository;
import dev.aamgasi.MinisShop.Repository.TransactionRepository;
import dev.aamgasi.MinisShop.Repository.UserRepository;
import dev.aamgasi.MinisShop.Security.DTO.CartItemRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/stripe/webhook")
public class StripeWebHookController {

    @Value("${stripe.webhook.secretKey}")
    private String endpointSecret;

    private final TransactionRepository transactionRepository;
    private final PostItemRepository postItemRepository;
    private final CommissionRepository commissionRepository;
    private final UserRepository userRepository;

    @Autowired
    public StripeWebHookController(TransactionRepository transactionRepository,
                                   PostItemRepository postItemRepository,
                                   CommissionRepository commissionRepository,
                                   UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.postItemRepository = postItemRepository;
        this.commissionRepository = commissionRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/completed")
    @Transactional
    public ResponseEntity<String> handleStripeEvent(@RequestBody String payload,
                                                    @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Webhook error: " + e.getMessage());
        }

        if ("checkout.session.completed".equals(event.getType())) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                JsonNode node = mapper.readTree(payload);
                JsonNode sessionNode = node.path("data").path("object");

                String sessionId = sessionNode.path("id").asText();
                String userIdStr = sessionNode.path("metadata").path("user-id").asText();
                String checkoutType = sessionNode.path("metadata").path("checkout-type").asText();

                if ("cart".equals(checkoutType)) {
                    String cartItemsJson = sessionNode.path("metadata").path("cart-items").asText();
                    processSuccessfulCartCheckout(sessionId, userIdStr, cartItemsJson);
                } else if ("commission".equals(checkoutType)) {
                    String commissionIdStr = sessionNode.path("metadata").path("commission-id").asText();
                    processSuccessfulCommissionCheckout(sessionId, userIdStr, commissionIdStr);
                } else {
                    return ResponseEntity.badRequest().body("Unknown checkout-type: " + checkoutType);
                }

            } catch (Exception e) {
                return ResponseEntity.internalServerError().body("Webhook processing failed: " + e.getMessage());
            }
        }

        return ResponseEntity.ok("Event handled");
    }

    private void processSuccessfulCartCheckout(String sessionId, String userIdStr, String cartItemsJson) {
        if (cartItemsJson == null || cartItemsJson.isEmpty()) {
            throw new RuntimeException("Cart items are missing in the session metadata");
        }

        User buyer = getUserById(userIdStr);

        ObjectMapper mapper = new ObjectMapper();
        List<CartItemRequest> cartItems;
        try {
            cartItems = mapper.readValue(cartItemsJson, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException("Cannot parse cart items from metadata", e);
        }

        List<PostItem> purchasedItems = new ArrayList<>();
        double totalAmount = 0.0;

        for (CartItemRequest cartItem : cartItems) {
            PostItem postItem = postItemRepository.findById(cartItem.getPostId())
                    .orElseThrow(() -> new RuntimeException("Item not found with ID: " + cartItem.getPostId()));
            postItem.setSold(true);
            postItemRepository.save(postItem);
            purchasedItems.add(postItem);
            totalAmount += postItem.getPrice();
        }

        Transaction transaction = new Transaction();
        transaction.setBuyerId(buyer.getId());
        transaction.setTransactionItems(purchasedItems);
        transaction.setTotalAmount(totalAmount);
        transaction.setStripeSessionId(sessionId);
        transactionRepository.save(transaction);
    }

    private void processSuccessfulCommissionCheckout(String sessionId, String userIdStr, String commissionIdStr) {
        User buyer = getUserById(userIdStr);

        if (commissionIdStr == null || commissionIdStr.isEmpty()) {
            throw new RuntimeException("Commission ID is missing");
        }

        int commissionId;
        try {
            commissionId = Integer.parseInt(commissionIdStr);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid Commission ID format: " + commissionIdStr, e);
        }

        Commission commission = commissionRepository.findById(commissionId)
                .orElseThrow(() -> new RuntimeException("Commission not found with ID: " + commissionId));

        commission.setPaid(true);
        commission.setStripeSessionId(sessionId);
        commission.setTransactionDate(LocalDateTime.now());
        commission.setStatus("Payment processed");
        commissionRepository.save(commission);
    }

    private User getUserById(String userIdStr) {
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw new RuntimeException("User ID is missing");
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            return userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid User ID format: " + userIdStr, e);
        }
    }
}
