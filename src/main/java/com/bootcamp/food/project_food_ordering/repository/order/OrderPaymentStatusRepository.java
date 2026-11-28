package com.bootcamp.food.project_food_ordering.repository.order;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPaymentStatusEntity;


@Repository
public interface OrderPaymentStatusRepository
    extends JpaRepository<OrderPaymentStatusEntity, Long> {
    Optional<OrderPaymentStatusEntity> findByStatus(String status);
}
