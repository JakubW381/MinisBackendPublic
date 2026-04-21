package dev.aamgasi.MinisShop.Service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import dev.aamgasi.MinisShop.Model.Commission;
import dev.aamgasi.MinisShop.Model.PostItem;
import dev.aamgasi.MinisShop.Repository.CommissionRepository;
import dev.aamgasi.MinisShop.Repository.PostItemRepository;
import dev.aamgasi.MinisShop.Security.DTO.CartItemRequest;
import dev.aamgasi.MinisShop.Security.DTO.StripeResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StripeService {

    @Value("${stripe.secretKey}")
    private String secretKey;

    @Autowired
    private PostItemRepository postItemRepository;
    @Autowired
    private CommissionRepository commissionRepository;

    public StripeResponse checkoutCommission(Long userId, int commissionId){
        Stripe.apiKey = secretKey;
        Commission commission = commissionRepository.findById(commissionId).orElseThrow(
                () -> new EntityNotFoundException("Commission not found")
        );
        SessionCreateParams.LineItem.PriceData.ProductData productData =
                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName(commission.getCommissionDescription())
                        .build();

        SessionCreateParams.LineItem.PriceData priceData =
                SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency("EUR")
                        .setUnitAmount((long)(commission.getCommissionPrice() * 100))
                        .setProductData(productData)
                        .build();

        SessionCreateParams.LineItem lineItem =
                SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(priceData)
                        .build();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .addLineItem(lineItem)
                .setSuccessUrl("https://nginx-minis.up.railway.app/gallery")
                .setCancelUrl("https://nginx-minis.up.railway.app/commissions")
                .putMetadata("commission-id", String.valueOf(commissionId))
                .putMetadata("user-id", userId.toString())
                .putMetadata("checkout-type", "commission")
                .build();
        try {
            Session session = Session.create(params);
            return StripeResponse.builder()
                    .status("SUCCESS")
                    .message("Payment Created")
                    .sessionId(session.getId())
                    .sessionUrl(session.getUrl())
                    .build();

        } catch (StripeException e) {
            throw new RuntimeException("Stripe error: " + e.getMessage());
        }
    }


    public StripeResponse checkoutCart(List<CartItemRequest> cartRequests, Long userId) {
        Stripe.apiKey = secretKey;
        List<SessionCreateParams.LineItem> lineItems = new ArrayList<>();

        for (CartItemRequest cartItem : cartRequests) {
            PostItem postItem = postItemRepository.findById(cartItem.getPostId())
                    .orElseThrow(() -> new RuntimeException("Item not found with ID: " + cartItem.getPostId()));

            SessionCreateParams.LineItem.PriceData.ProductData productData =
                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                            .setName(postItem.getTitle())
                            .build();

            SessionCreateParams.LineItem.PriceData priceData =
                    SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency("EUR")
                            .setUnitAmount((long)(postItem.getPrice() * 100))
                            .setProductData(productData)
                            .build();

            SessionCreateParams.LineItem lineItem =
                    SessionCreateParams.LineItem.builder()
                            .setQuantity(1L)
                            .setPriceData(priceData)
                            .build();

            lineItems.add(lineItem);
        }

        ObjectMapper mapper = new ObjectMapper();
        String cartItemsJson;
        try {
            cartItemsJson = mapper.writeValueAsString(cartRequests);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize cart items", e);
        }

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .addAllLineItem(lineItems)
                .setSuccessUrl("https://nginx-minis.up.railway.app/gallery")
                .setCancelUrl("https://nginx-minis.up.railway.app/commissions")
                .putMetadata("cart-items", cartItemsJson)
                .putMetadata("user-id", userId.toString())
                .putMetadata("checkout-type", "cart")
                .build();

        try {
            Session session = Session.create(params);
            return StripeResponse.builder()
                    .status("SUCCESS")
                    .message("Payment Created")
                    .sessionId(session.getId())
                    .sessionUrl(session.getUrl())
                    .build();

        } catch (StripeException e) {
            throw new RuntimeException("Stripe error: " + e.getMessage());
        }
    }
}
