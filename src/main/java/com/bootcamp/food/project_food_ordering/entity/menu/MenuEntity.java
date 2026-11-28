package com.bootcamp.food.project_food_ordering.entity.menu;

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
@Table(name = "menus")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@UniqueConstraint(
    columnNames = {"day_id", "status_id"} 
)
public class MenuEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  private String description;

  @Column(name = "order_start_time")
  private LocalDateTime startTime;

  @Column(name = "order_end_time")
  private LocalDateTime endTime;

  @Column(name = "created_at")
  @Builder.Default
  private LocalDateTime createdAt = LocalDateTime.now();

  @Column(name = "updated_at")
  @Builder.Default
  private LocalDateTime updatedAt = LocalDateTime.now();

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "day_id", nullable = false)
  private MenuDayEntity menuDayEntity;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "status_id", nullable = false)
  private MenuStatusEntity menuStatusEntity;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "update_by_account_id", nullable = false)
  private AccountEntity accountEntity;
}
