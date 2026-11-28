package com.bootcamp.food.project_food_ordering.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import com.bootcamp.food.project_food_ordering.dto.cart.CartDTO;

@Configuration
public class RedisConfig {
  @Bean
  RedisTemplate<String, CartDTO> cartRedisTemplate(RedisConnectionFactory factory) {
    RedisTemplate<String, CartDTO> redisTemplate = new RedisTemplate<>();
    redisTemplate.setConnectionFactory(factory);
    redisTemplate.setKeySerializer(RedisSerializer.string());
    redisTemplate.setValueSerializer(RedisSerializer.json());
    redisTemplate.afterPropertiesSet();
    return redisTemplate;
  }
}

