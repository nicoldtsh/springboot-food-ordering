package com.bootcamp.food.project_food_ordering.repository.item;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.item.ItemEntity;


@Repository
public interface ItemRepository extends JpaRepository<ItemEntity, Long> {
  List<ItemEntity> findAllByOrderByIdAsc();
}
