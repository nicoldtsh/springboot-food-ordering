package com.bootcamp.food.project_food_ordering.repository.order;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPickupTypeEntity;


@Repository
public interface OrderPickupTypeRepository extends JpaRepository<OrderPickupTypeEntity, Long> {
  Optional<OrderPickupTypeEntity> findByType(String type);
}
