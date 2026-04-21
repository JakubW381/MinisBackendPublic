package dev.aamgasi.MinisShop.Controller;

import dev.aamgasi.MinisShop.Model.User;
import dev.aamgasi.MinisShop.Repository.UserRepository;
import dev.aamgasi.MinisShop.Security.DTO.AuthRequest;
import dev.aamgasi.MinisShop.Security.DTO.RegisterRequest;
import dev.aamgasi.MinisShop.Security.JWT.JWTService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository repo;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private AuthenticationManager authManager;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (repo.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole("USER");
        repo.save(user);
        return ResponseEntity.ok("Zarejestrowano");
    }
    @GetMapping("/role")
    public ResponseEntity<?> getUserRole(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Nie jesteś zalogowany");
        }
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("USER");
        return ResponseEntity.ok(role);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request ,HttpServletResponse response) {
        Authentication authentication = authManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(),request.getPassword()));

        if(authentication.isAuthenticated()){
            User user = repo.findByUsername(request.getUsername()).get();
            String jwtToken = jwtService.generateToken(user);


            Cookie cookie = new Cookie("MINIS_JWT", jwtToken);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(36000);

            response.addCookie(cookie);

            return ResponseEntity.ok("Logged In");
        }else{
            return new ResponseEntity<>("Auth ERROR: ", HttpStatus.UNAUTHORIZED);
        }
    }
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("MINIS_JWT", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ResponseEntity.ok("Wylogowano");
    }
}
