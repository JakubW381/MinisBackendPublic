package dev.aamgasi.MinisShop.Controller;

import dev.aamgasi.MinisShop.Model.GalleryItem;
import dev.aamgasi.MinisShop.Model.PostItem;
import dev.aamgasi.MinisShop.Model.User;
import dev.aamgasi.MinisShop.Repository.UserRepository;
import dev.aamgasi.MinisShop.Security.DTO.CartItemRequest;
import dev.aamgasi.MinisShop.Security.DTO.ComCheckoutRequest;
import dev.aamgasi.MinisShop.Security.DTO.SafeUserInfo;
import dev.aamgasi.MinisShop.Security.DTO.StripeResponse;
import dev.aamgasi.MinisShop.Service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/shop")
public class UserPostItemController {

    @Autowired
    PostItemService service;
    @Autowired
    GalleryItemService galleryService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    TransactionService transactionService;
    @Autowired
    StripeService stripeService;
    @Autowired
    CommissionService commissionService;

    @PostMapping("/checkout")
    public ResponseEntity<StripeResponse> checkoutProducts(@RequestBody List<CartItemRequest> cartItemRequests) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new StripeResponse("error", "No Logged User", null, null));
        }

        String username = authentication.getName();
        Optional<User> currentUser = userRepository.findByUsername(username);

        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new StripeResponse("error", "User not found", null, null));
        }

        Long userId = currentUser.get().getId();

        if (transactionService.checkIfCartAvailable(cartItemRequests)) {
            StripeResponse stripeResponse = stripeService.checkoutCart(cartItemRequests, userId);
            return ResponseEntity.ok(stripeResponse);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/checkout-commission")
    public ResponseEntity<StripeResponse> checkoutProducts(@RequestBody ComCheckoutRequest request) {
        int commissionId = request.getCommissionId();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new StripeResponse("error", "No Logged User", null, null));
        }

        String clientUsername = authentication.getName();
        Optional<User> currentUser = userRepository.findByUsername(clientUsername);

        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new StripeResponse("error", "User not found", null, null));
        }
        Long userId = currentUser.get().getId();

        if (commissionService.validateCommissionPaymentProcess(userId,commissionId)) {
            StripeResponse stripeResponse = stripeService.checkoutCommission(userId,commissionId);
            return ResponseEntity.ok(stripeResponse);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/safeMe")
    public ResponseEntity<?> safeMe(){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("error: No Logged User");
        }

        String username = authentication.getName();

        Optional<User> currentUser = userRepository.findByUsername(username);
        if (currentUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("error: User not found");
        }

        SafeUserInfo response = new SafeUserInfo();
        response.setUsername(currentUser.get().getUsername());
        response.setEmail(currentUser.get().getEmail());
        response.setTransactions(currentUser.get().getTransactions());
        response.setCommissions(currentUser.get().getCommissions());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/gallery/items")
    public ResponseEntity<List<GalleryItem>> showGalleryAll(){
        return new ResponseEntity<>(galleryService.showAll(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostItem> showItemById(@PathVariable int id){
        if (service.findById(id).isPresent()){
            return new ResponseEntity<>(service.findById(id).get(),HttpStatus.OK);
        }else{
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/items")
    public ResponseEntity<List<PostItem>> showAll(){
        return new ResponseEntity<>(service.showAll(), HttpStatus.OK);
    }

    @GetMapping("/username")
    public ResponseEntity<String> username(){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("error: No Logged User");
        }

        String username = authentication.getName();
        return new ResponseEntity<>(username,HttpStatus.OK);
    }

}
