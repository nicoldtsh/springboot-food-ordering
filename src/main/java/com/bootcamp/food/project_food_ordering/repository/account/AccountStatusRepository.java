package com.bootcamp.food.project_food_ordering.repository.account;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.account.AccountStatusEntity;


@Repository
public interface AccountStatusRepository extends JpaRepository<AccountStatusEntity, Long> {
  Optional<AccountStatusEntity> findByStatus(String status);
}
