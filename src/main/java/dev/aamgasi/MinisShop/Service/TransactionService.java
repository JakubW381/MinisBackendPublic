package dev.aamgasi.MinisShop.Service;

import dev.aamgasi.MinisShop.Repository.PostItemRepository;
import dev.aamgasi.MinisShop.Repository.TransactionRepository;
import dev.aamgasi.MinisShop.Security.DTO.CartItemRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository repository;
    @Autowired
    private PostItemRepository postRepo;

    public boolean checkIfCartAvailable(List<CartItemRequest> cartRequest) {
        StringBuilder builder = new StringBuilder();
        builder.append("Error: items unavailable:\n");

        List<String> errors = cartRequest.stream()
                .map(req -> {
                    var postItemOpt = postRepo.findById(req.getPostId());
                    if (postItemOpt.isEmpty()) {
                        return "Item not found ID: " + req.getPostId();
                    } else {
                        var postItem = postItemOpt.get();
                        System.out.println("Post ID: " + req.getPostId() + ", isSold: " + postItem.isSold());
                        if (postItem.isSold()) {
                            return postItem.getTitle() + " is sold";
                        }
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .toList();

        if (!errors.isEmpty()) {
            errors.forEach(err -> builder.append(err).append("\n"));
            System.out.println(builder.toString());
            return false;
        }
        return true;
    }
}
