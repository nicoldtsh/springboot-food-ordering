package com.bootcamp.food.project_food_ordering.service;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {
  String storeItemImage(MultipartFile file);
}
