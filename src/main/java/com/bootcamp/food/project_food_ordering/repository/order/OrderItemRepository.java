package com.bootcamp.food.project_food_ordering.repository.order;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.order.OrderItemEntity;


@Repository
public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Long> {
  List<OrderItemEntity> findByOrderEntity_Id(Long orderId);
}
