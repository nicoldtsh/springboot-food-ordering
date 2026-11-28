package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.common.AccountConstants;
import com.bootcamp.food.project_food_ordering.dto.account.AccountDTO;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountRoleEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountStatusEntity;
import com.bootcamp.food.project_food_ordering.mapper.DTOMapper;
import com.bootcamp.food.project_food_ordering.mapper.EntityMapper;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountRoleRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountStatusRequest;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRoleRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountStatusLogRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountStatusRepository;
import com.bootcamp.food.project_food_ordering.service.AdminAccountService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminAccountServiceImpl implements AdminAccountService {

  private final AccountRepository accountRepository;
  private final AccountRoleRepository accountRoleRepository;
  private final AccountStatusRepository accountStatusRepository;
  private final AccountStatusLogRepository accountStatusLogRepository;
  private final DTOMapper dtoMapper;
  private final EntityMapper entityMapper;

  @Override
  @Transactional(readOnly = true)
  public List<AccountDTO> listAccounts(Long operatorId) {
    assertAdmin(operatorId);
    List<AccountEntity> accounts = accountRepository.findAllByOrderByIdAsc();
    List<AccountDTO> result = new ArrayList<>();
    for (AccountEntity account : accounts) {
      result.add(dtoMapper.map(account));
    }
    return result;
  }

  @Override
  @Transactional
  public AccountDTO updateRole(Long operatorId, Long targetId,
      UpdateAccountRoleRequest request) {
    AccountEntity operator = assertAdmin(operatorId);
    AccountEntity target = getAccount(targetId);
    if (operator.getId().longValue() == target.getId().longValue()) {
      throw new IllegalArgumentException("不能修改自己的角色");
    }
    AccountRoleEntity newRole =
        accountRoleRepository.findByRole(request.getRole())
            .orElseThrow(() -> new IllegalArgumentException("角色不存在"));

    preventRemovingLastAdmin(target, newRole.getRole());
    target.setAccountRoleEntity(newRole);
    target.setUpdatedAt(LocalDateTime.now());
    return dtoMapper.map(accountRepository.save(target));
  }

  @Override
  @Transactional
  public AccountDTO updateStatus(Long operatorId, Long targetId,
      UpdateAccountStatusRequest request) {
    AccountEntity operator = assertAdmin(operatorId);
    AccountEntity target = getAccount(targetId);
    if (operator.getId().longValue() == target.getId().longValue()) {
      throw new IllegalArgumentException("不能修改自己的狀態");
    }

    AccountStatusEntity newStatus =
        accountStatusRepository.findByStatus(request.getStatus())
            .orElseThrow(() -> new IllegalArgumentException("狀態不存在"));

    preventDisablingLastAdmin(target, newStatus.getStatus());
    target.setAccountStatusEntity(newStatus);
    target.setUpdatedAt(LocalDateTime.now());
    accountRepository.save(target);

    String reason = request.getReason();
    if (reason == null || reason.isBlank()) {
      reason = AccountConstants.DEFAULT_STATUS_REASON;
    }
    accountStatusLogRepository.save(entityMapper.mapStatusLog(target, operator,
        reason, LocalDateTime.now()));
    return dtoMapper.map(target);
  }

  private AccountEntity assertAdmin(Long operatorId) {
    AccountEntity operator = getAccount(operatorId);
    String role = operator.getAccountRoleEntity().getRole();
    if (!AccountConstants.ROLE_ADMIN.equals(role)) {
      throw new SecurityException("只有管理員可以管理帳號");
    }
    return operator;
  }

  private AccountEntity getAccount(Long id) {
    return accountRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("帳號不存在"));
  }

  private void preventRemovingLastAdmin(AccountEntity target, String newRole) {
    boolean wasAdmin = AccountConstants.ROLE_ADMIN
        .equals(target.getAccountRoleEntity().getRole());
    boolean stillAdmin = AccountConstants.ROLE_ADMIN.equals(newRole);
    if (wasAdmin && !stillAdmin && countAdmins() <= 1) {
      throw new IllegalArgumentException("不能移除最後一位管理員");
    }
  }

  private void preventDisablingLastAdmin(AccountEntity target,
      String newStatus) {
    boolean isAdmin = AccountConstants.ROLE_ADMIN
        .equals(target.getAccountRoleEntity().getRole());
    boolean disabling = AccountConstants.STATUS_DISABLED.equals(newStatus);
    if (isAdmin && disabling && countAdmins() <= 1) {
      throw new IllegalArgumentException("不能停用最後一位管理員");
    }
  }

  private long countAdmins() {
    long total = 0;
    for (AccountEntity account : accountRepository.findAll()) {
      boolean admin = AccountConstants.ROLE_ADMIN
          .equals(account.getAccountRoleEntity().getRole());
      boolean active = AccountConstants.STATUS_ACTIVE
          .equals(account.getAccountStatusEntity().getStatus());
      if (admin && active) {
        total++;
      }
    }
    return total;
  }
}
