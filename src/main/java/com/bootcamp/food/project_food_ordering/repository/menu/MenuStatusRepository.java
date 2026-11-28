package com.bootcamp.food.project_food_ordering.repository.menu;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuStatusEntity;


@Repository
public interface MenuStatusRepository extends JpaRepository<MenuStatusEntity, Long> {
  Optional<MenuStatusEntity> findByStatus(String status);
}
