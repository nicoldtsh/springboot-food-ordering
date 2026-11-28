package com.bootcamp.food.project_food_ordering.repository.menu;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.menu.MenuItemEntity;

@Repository
public interface MenuItemRepository
    extends JpaRepository<MenuItemEntity, Long> {
  List<MenuItemEntity> findByMenuEntity_Id(Long menuId);

  void deleteByMenuEntity_Id(Long menuId);
}
