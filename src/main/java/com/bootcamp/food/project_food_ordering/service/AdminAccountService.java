package com.bootcamp.food.project_food_ordering.service;

import java.util.List;
import com.bootcamp.food.project_food_ordering.dto.account.AccountDTO;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountRoleRequest;
import com.bootcamp.food.project_food_ordering.model.dto.UpdateAccountStatusRequest;

public interface AdminAccountService {
  List<AccountDTO> listAccounts(Long operatorId);

  AccountDTO updateRole(Long operatorId, Long targetId, UpdateAccountRoleRequest request);

  AccountDTO updateStatus(Long operatorId, Long targetId, UpdateAccountStatusRequest request);
}