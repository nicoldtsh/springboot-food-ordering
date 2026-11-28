package com.bootcamp.food.project_food_ordering.repository.account;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.account.AccountRoleEntity;


@Repository
public interface AccountRoleRepository extends JpaRepository<AccountRoleEntity, Long> {
  Optional<AccountRoleEntity> findByRole(String role);
  
}
