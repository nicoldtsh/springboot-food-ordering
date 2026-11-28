package com.bootcamp.food.project_food_ordering.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountRoleEntity;
import com.bootcamp.food.project_food_ordering.entity.account.AccountStatusEntity;
import com.bootcamp.food.project_food_ordering.mapper.EntityMapper;
import com.bootcamp.food.project_food_ordering.model.dto.LoginRequest;
import com.bootcamp.food.project_food_ordering.model.dto.RegisterRequest;
import com.bootcamp.food.project_food_ordering.repository.account.AccountProfileRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountRoleRepository;
import com.bootcamp.food.project_food_ordering.repository.account.AccountStatusRepository;
import com.bootcamp.food.project_food_ordering.service.AuthService;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class AuthServiceImpl implements AuthService {

  private static final String MSG_BAD_CREDENTIALS = "電話或密碼不正確，請重試。";

  private final AccountRepository accountRepository;
  private final AccountRoleRepository accountRoleRepository;
  private final AccountStatusRepository accountStatusRepository;
  private final AccountProfileRepository accountProfileRepository;
  private final PasswordEncoder passwordEncoder;
  private final EntityMapper entityMapper;

  @Override
  @Transactional 
  public AccountEntity register(RegisterRequest
     request) {
    if (accountRepository.findByPhone(request.getPhone()).isPresent()) {
      throw new IllegalArgumentException("此手機號碼已被註冊");
    }
    AccountRoleEntity
     userRole = accountRoleRepository.findByRole("USER")
        .orElseThrow(() -> new IllegalStateException("USER role missing"));
    AccountStatusEntity active = accountStatusRepository.findByStatus("ACTIVE")
        .orElseThrow(() -> new IllegalStateException("ACTIVE status missing"));

    AccountEntity account = this.entityMapper.map(request);
    account.setAccountRoleEntity(userRole);
    account.setAccountStatusEntity(active);

    this.accountRepository.save(account);

    accountProfileRepository.save(entityMapper.mapProfile(account, "User", "User"));

    return account;
  }

  @Override
  @Transactional(readOnly = true)
  public AccountEntity login(LoginRequest request) {
    AccountEntity account = accountRepository.findByPhone(request.getPhone())
        .orElseThrow(() -> new IllegalArgumentException(MSG_BAD_CREDENTIALS));
    if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
      throw new IllegalArgumentException(MSG_BAD_CREDENTIALS);
    }
    if (!"ACTIVE".equals(account.getAccountStatusEntity().getStatus())) {
      throw new IllegalArgumentException(MSG_BAD_CREDENTIALS);
    }
    return account;
  }

  @Override
  @Transactional(readOnly = true)
  public AccountEntity getById(Long id) {
    return accountRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Account not found"));
  }
}
