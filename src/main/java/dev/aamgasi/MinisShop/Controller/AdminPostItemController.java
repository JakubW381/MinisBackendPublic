package dev.aamgasi.MinisShop.Controller;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import dev.aamgasi.MinisShop.Model.*;
import dev.aamgasi.MinisShop.Repository.CommissionRepository;
import dev.aamgasi.MinisShop.Repository.TransactionRepository;
import dev.aamgasi.MinisShop.Repository.UserRepository;
import dev.aamgasi.MinisShop.Security.DTO.CommissionUpdateRequest;
import dev.aamgasi.MinisShop.Service.CommissionService;
import dev.aamgasi.MinisShop.Service.GalleryItemService;
import dev.aamgasi.MinisShop.Service.PostItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminPostItemController {

    private final Cloudinary cloudinary;

    @Autowired
    private PostItemService postService;
    @Autowired
    private GalleryItemService galleryService;
    @Autowired
    private CommissionService commissionService;
    @Autowired
    private CommissionRepository commissionRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;

    public AdminPostItemController(Cloudinary cloudinary){
        this.cloudinary = cloudinary;
    }

    @GetMapping("/commission/{id}")
    public ResponseEntity<?> getCommission(@PathVariable int id){
        Optional<PostItem> postOpt = postService.findById(id);
        if (postOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Commission with ID " + id + " not found");
        }
        return ResponseEntity.ok(postOpt.get());
    }
    @GetMapping("/commissions/all")
    public ResponseEntity<?> getCommissions(){
        List<Pair<Commission,User>> response = new ArrayList<>();
        for( Commission commission :commissionRepository.findAll()){
            userRepository.findById(commission.getClientId()).ifPresent(user -> {
                user.setTransactions(null);
                response.add(Pair.of(commission, user));
            });
        }
        return new ResponseEntity<>(response,HttpStatus.OK);
    }

    @PutMapping("/commission/update")
    public ResponseEntity<?> commissionUpdate(@RequestParam("id")CommissionUpdateRequest commissionUpdateRequest) {

        if (!userRepository.existsById(commissionUpdateRequest.getClientId())) {
            return ResponseEntity
                    .badRequest()
                    .body("Invalid request: clientId does not exist in the system.");
        }
        if (!commissionRepository.existsById(commissionUpdateRequest.getId())) {
            return ResponseEntity
                    .badRequest()
                    .body("Invalid request: commission with id " + commissionUpdateRequest.getId() + " does not exist.");
        }

        try {
            Commission commission = new Commission(
                    commissionUpdateRequest.getId(),
                    commissionUpdateRequest.getSignature(),
                    commissionUpdateRequest.getClientId(),
                    commissionUpdateRequest.getPrice(),
                    commissionUpdateRequest.getStripeSessionId(),
                    commissionUpdateRequest.getTransactionDate(),
                    commissionUpdateRequest.getCommissionType(),
                    commissionUpdateRequest.getCreationDate(),
                    commissionUpdateRequest.getCommissionDescription(),
                    commissionUpdateRequest.getAdminSign(),
                    commissionUpdateRequest.getStatus(),
                    commissionUpdateRequest.isPaid()
            );

            Commission saved = commissionService.save(commission);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body("Error saving commission: " + e.getMessage());
        }
    }
    @PostMapping("/commission/init")
    public ResponseEntity<?> commissionInit(
            @RequestParam("clientEmail") String clientEmail,
            @RequestParam("price") double price,
            @RequestParam("type") String type,
            @RequestParam("description") String description
    ){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("error: No Logged Admin");
        }

        String adminUsername = authentication.getName();

        try{
            return new ResponseEntity<>(
                    commissionService.initializeCommission(
                            clientEmail,
                            price,
                            type,
                            description,
                            adminUsername
                    ),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<PostItem>> showAll(){
        return new ResponseEntity<>(postService.showAll(), HttpStatus.OK);
    }
    @GetMapping("/gallery/all")
    public ResponseEntity<List<GalleryItem>> showGalleryAll(){
        return new ResponseEntity<>(galleryService.showAll(), HttpStatus.OK);
    }

    @GetMapping("/users/transactions")
    public ResponseEntity<List<Pair<Transaction, User>>> showTransactionsAll(){
        List<Pair<Transaction,User>> response = new ArrayList<>();
        for( Transaction transaction :transactionRepository.findAll()){
            userRepository.findById(transaction.getBuyerId()).ifPresent(user -> {
                user.setTransactions(null);
                response.add(Pair.of(transaction, user));
            });
        }
        return new ResponseEntity<>(response,HttpStatus.OK);
    }

    @PostMapping("/gallery/create")
    public void addGalleryPost(@RequestParam("title") String title,
                               @RequestParam("description") String description,
                               @RequestParam("type") String type,
                               @RequestParam("image") MultipartFile image) throws IOException {
        String imageUrl = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.emptyMap()).get("secure_url").toString();
        GalleryItem galleryItem = new GalleryItem();
        galleryItem.setTitle(title);
        galleryItem.setDescription(description);
        galleryItem.setType(type);
        galleryItem.setImage(imageUrl);
        galleryService.addGalleryItem(galleryItem);
    }
    @PutMapping("/gallery/update")
    public void addGalleryPost(@RequestParam("id") int id,
                               @RequestParam("title") String title,
                               @RequestParam("description") String description,
                               @RequestParam("type") String type,
                               @RequestParam("image") MultipartFile image) throws IOException {

        String imageUrl = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.emptyMap()).get("secure_url").toString();
        GalleryItem galleryItem = new GalleryItem();
        galleryItem.setTitle(title);
        galleryItem.setDescription(description);
        galleryItem.setType(type);
        galleryItem.setImage(imageUrl);
        galleryService.editGalleryItem(galleryItem);
    }
    @DeleteMapping("/gallery/delete/{id}")
    public void deleteGalleryPost(@PathVariable("id") int id){
        Optional<GalleryItem> item = galleryService.findById(id);
        if (item.isPresent()) {
            String imageUrl = item.get().getImage();
            String publicId = extractPublicIdFromUrl(imageUrl);
            try {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        galleryService.deleteGalleryItem(id);
    }

    @GetMapping("/gallery/post/{id}")
    public ResponseEntity<?> singleGalleryPost(@PathVariable int id) {
        Optional<GalleryItem> postOpt = galleryService.findById(id);
        if (postOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Post with ID " + id + " not found");
        }
        return ResponseEntity.ok(postOpt.get());
    }

    @GetMapping("/post/{id}")
    public ResponseEntity<?> singlePost(@PathVariable int id) {
        Optional<PostItem> postOpt = postService.findById(id);
        if (postOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Post with ID " + id + " not found");
        }
        return ResponseEntity.ok(postOpt.get());
    }

    @PostMapping("/create")
    public void addPost(@RequestParam("title") String title,
                        @RequestParam("description") String description,
                        @RequestParam("price") double price,
                        @RequestParam("sold") boolean sold,
                        @RequestParam("images") MultipartFile[] images) throws IOException {

        List<String> imageUrls = new ArrayList<>();
        for (MultipartFile image : images){
            Map<String,String> uploadResult = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.emptyMap());
            String imageUrl = uploadResult.get("secure_url");
            imageUrls.add(imageUrl);
        }
        PostItem postItem = new PostItem();
        postItem.setTitle(title);
        postItem.setDescription(description);
        postItem.setPrice(price);
        postItem.setSold(sold);
        postItem.setImages(imageUrls);
        postService.addPostItem(postItem);
    }

    @PutMapping("/update")
    public ResponseEntity<String> updatePost(@RequestParam("id") int id,
                                             @RequestParam("title") String title,
                                             @RequestParam("description") String description,
                                             @RequestParam("price") double price,
                                             @RequestParam("sold") boolean sold,
                                             @RequestParam(value = "oldImages", required = false) List<String> oldImages,
                                             @RequestParam(value = "newImages", required = false) MultipartFile[] newImages) throws IOException {
        List<String> finalImageUrls = new ArrayList<>();

        if (oldImages != null && !oldImages.isEmpty()) {
            finalImageUrls.addAll(oldImages);
        }

        if (newImages != null && newImages.length > 0) {
            for (MultipartFile image : newImages) {
                if (image.isEmpty()) continue;
                Map<String, String> uploadResult = cloudinary.uploader().upload(image.getBytes(), ObjectUtils.emptyMap());
                String imageUrl = uploadResult.get("secure_url");
                finalImageUrls.add(imageUrl);
            }
        }

        PostItem postItem = new PostItem();
        postItem.setId(id);
        postItem.setTitle(title);
        postItem.setDescription(description);
        postItem.setPrice(price);
        postItem.setSold(sold);
        postItem.setImages(finalImageUrls);

        postService.editPostItem(postItem);

        return ResponseEntity.ok("Post updated successfully");
    }

    @DeleteMapping("/delete/{id}")
    public void deletePost(@PathVariable("id") int id){
        Optional<PostItem> item = postService.findById(id);
        if (item.isPresent()) {
            List<String> imageUrls = item.get().getImages();

            for (String imageUrl : imageUrls) {
                String publicId = extractPublicIdFromUrl(imageUrl);
                try {
                    cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        postService.deletePostItem(id);
    }

    private String extractPublicIdFromUrl(String imageUrl) {

        String[] urlParts = imageUrl.split("/image/upload/");
        if (urlParts.length > 1) {
            String[] publicIdParts = urlParts[1].split("\\.");
            return publicIdParts[0];
        }
        return null;
    }

}
