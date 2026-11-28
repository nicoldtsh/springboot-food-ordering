package com.bootcamp.food.project_food_ordering.repository.menu;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuEntity;


@Repository
public interface MenuRepository extends JpaRepository<MenuEntity, Long> {
  
  Optional<MenuEntity> findByMenuDayEntity_DayAndMenuStatusEntity_Status(String day, String status);
  List<MenuEntity> findAllByOrderByIdAsc();
    List<MenuEntity> findByMenuStatusEntity_Status(String status);
}
