package dev.aamgasi.MinisShop.Repository;

import dev.aamgasi.MinisShop.Model.PostItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostItemRepository extends JpaRepository<PostItem,Integer> {

}
