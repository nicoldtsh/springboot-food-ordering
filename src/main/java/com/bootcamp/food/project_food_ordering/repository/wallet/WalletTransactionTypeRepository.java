package com.bootcamp.food.project_food_ordering.repository.wallet;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionTypeEntity;


@Repository
public interface WalletTransactionTypeRepository extends JpaRepository<WalletTransactionTypeEntity, Long> {
  Optional<WalletTransactionTypeEntity> findByType(String type);
}
