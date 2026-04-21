package dev.aamgasi.MinisShop.Repository;

import dev.aamgasi.MinisShop.Model.Transaction;
import dev.aamgasi.MinisShop.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    @Query("SELECT u.transactions FROM User u WHERE u.id = :userId")
    List<Transaction> findTransactionsByUserId(@Param("userId") Long userId);
}
