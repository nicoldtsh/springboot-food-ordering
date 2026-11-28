package com.bootcamp.food.project_food_ordering.repository.menu;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuDayEntity;


@Repository
public interface MenuDayRepository extends JpaRepository<MenuDayEntity, Long> {
  Optional<MenuDayEntity> findByDay(String day);
}
