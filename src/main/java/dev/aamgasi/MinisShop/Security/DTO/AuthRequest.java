package dev.aamgasi.MinisShop.Security.DTO;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}
