package com.bootcamp.food.project_food_ordering.repository.account;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;


@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
  Optional<AccountEntity> findByPhone(String phone);
  List<AccountEntity> findAllByOrderByIdAsc();

  long countByAccountRoleEntity_Role(String role);
}
