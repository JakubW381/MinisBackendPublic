package dev.aamgasi.MinisShop.Security.DTO;

import lombok.Data;

@Data
public class CartItemRequest {
    private int postId;
    private int quantity;
}
