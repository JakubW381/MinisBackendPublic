package dev.aamgasi.MinisShop.Repository;

import dev.aamgasi.MinisShop.Model.Commission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommissionRepository extends JpaRepository<Commission, Integer> {
}
