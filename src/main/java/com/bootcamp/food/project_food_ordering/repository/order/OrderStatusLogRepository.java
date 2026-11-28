package com.bootcamp.food.project_food_ordering.repository.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.order.OrderStatusLogEntity;


@Repository
public interface OrderStatusLogRepository extends JpaRepository<OrderStatusLogEntity, Long> {
  
}
