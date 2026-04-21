package dev.aamgasi.MinisShop.Service;

import dev.aamgasi.MinisShop.Model.PostItem;
import dev.aamgasi.MinisShop.Repository.PostItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PostItemService {

    @Autowired
    PostItemRepository repo;

    public void addPostItem(PostItem post){
        repo.save(post);
    }

    public Optional<PostItem> findById(int id){
        return repo.findById(id);
    }
    public List<PostItem> findAll(){
        return repo.findAll();
    }

    public void editPostItem(PostItem post) {
        repo.save(post);
    }

    public void deletePostItem(int id) {
        repo.deleteById(id);
    }

    public List<PostItem> showAll() {
        return repo.findAll();
    }
}
