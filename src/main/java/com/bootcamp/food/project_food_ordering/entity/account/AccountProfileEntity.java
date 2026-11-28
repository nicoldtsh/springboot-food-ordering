package com.bootcamp.food.project_food_ordering.entity.account;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class AccountProfileEntity {
  @Id
  @Column(name = "account_id")
  private Long id;
  
  @Column(name = "first_name", nullable = false)
  @Setter 
  private String fname;

  @Column(name = "last_name", nullable = false)
  @Setter 
  private String lname;

  @Column(name = "updated_at", nullable = false)
  @Builder.Default
  private LocalDateTime updatedAt = LocalDateTime.now();

  @OneToOne(fetch = FetchType.LAZY)
  @MapsId
  @JoinColumn(name = "account_id", nullable = false)
  private AccountEntity accountEntity;
}
