package com.bootcamp.food.project_food_ordering.entity.order;

import java.time.LocalDateTime;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "order_number", updatable = false, nullable = false)
  @Setter 
  private String orderNumber;

  @Column(name = "created_at", nullable = false, updatable = false)
  @Builder.Default
  private LocalDateTime createdAt = LocalDateTime.now();

  private String notes;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "account_id", nullable = false)
  @Setter 
  private AccountEntity accountEntity;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "payment_method_id", nullable = false)
  @Setter 
  private OrderPaymentMethodEntity orderPaymentMethodEntity;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "status_id", nullable = false)
  @Setter 
  private OrderStatusEntity orderStatusEntity;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "payment_status_id", nullable = false)
  @Setter 
  private OrderPaymentStatusEntity orderPaymentStatusEntity;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "pickup_type_id", nullable = false)
  @Setter 
  private OrderPickupTypeEntity orderPickupTypeEntity;
}
