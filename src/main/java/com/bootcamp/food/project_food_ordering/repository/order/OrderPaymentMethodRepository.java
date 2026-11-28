package com.bootcamp.food.project_food_ordering.repository.order;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.order.OrderPaymentMethodEntity;


@Repository
public interface OrderPaymentMethodRepository extends JpaRepository<OrderPaymentMethodEntity, Long> {
  Optional<OrderPaymentMethodEntity> findByPaymentType(String paymentType);
}

