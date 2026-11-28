package com.bootcamp.food.project_food_ordering.repository.item;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.item.ItemCategoryEntity;


@Repository
public interface ItemCategoryRepository
    extends JpaRepository<ItemCategoryEntity, Long> {
        Optional<ItemCategoryEntity> findByCategory(String category);
}
