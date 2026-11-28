package com.bootcamp.food.project_food_ordering.repository.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.account.AccountStatusLogEntity;


@Repository
public interface AccountStatusLogRepository extends JpaRepository<AccountStatusLogEntity, Long> {
  
}
