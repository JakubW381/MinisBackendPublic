package dev.aamgasi.MinisShop.Service;

import dev.aamgasi.MinisShop.Model.GalleryItem;
import dev.aamgasi.MinisShop.Repository.GalleryItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GalleryItemService {

    @Autowired
    private GalleryItemRepository repo;

    public void addGalleryItem(GalleryItem item){
        repo.save(item);
    }
    public void editGalleryItem(GalleryItem item){
        repo.save(item);
    }
    public void deleteGalleryItem(int id) {
        repo.deleteById(id);
    }
    public List<GalleryItem> showAll() {
        return repo.findAll();
    }
    public Optional<GalleryItem> findById(int id) {
        return repo.findById(id);
    }
}
