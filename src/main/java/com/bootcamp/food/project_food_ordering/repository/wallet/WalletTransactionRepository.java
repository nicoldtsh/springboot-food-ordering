package com.bootcamp.food.project_food_ordering.repository.wallet;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.wallet.WalletTransactionEntity;


@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransactionEntity, Long> {
  List<WalletTransactionEntity> findByAccountEntity_IdOrderByCreatedAtDesc(Long accountId);
  long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
  boolean existsByReferenceNo(String referenceNo);
  

}
