package com.bootcamp.food.project_food_ordering.repository.order;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.bootcamp.food.project_food_ordering.entity.order.OrderEntity;
import io.lettuce.core.dynamic.annotation.Param;


@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long>{
  long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
  List<OrderEntity> findByAccountEntity_IdOrderByCreatedAtDesc(Long accountId);
  // List<OrderEntity> findByOrderStatusEntity_StatusNotInOrderByCreatedAtAsc(
  //   Collection<String> statuses);
  Optional<OrderEntity> findByIdAndAccountEntity_Id(Long id, Long accountId);
  Optional<OrderEntity> findByOrderNumberAndAccountEntity_Id(String orderNumber, Long accountId);

  @Query("""
      select o from OrderEntity o
      where o.orderPaymentStatusEntity.status = :paidStatus
        and o.orderStatusEntity.status not in :hiddenStatuses
      order by o.createdAt asc
      """)
  List<OrderEntity> findKitchenBoardOrders(
      @Param("paidStatus") String paidStatus,
      @Param("hiddenStatuses") Collection<String> hiddenStatuses);
  
}