package dev.aamgasi.MinisShop.Repository;

import dev.aamgasi.MinisShop.Model.GalleryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GalleryItemRepository extends JpaRepository<GalleryItem,Integer> {
}
