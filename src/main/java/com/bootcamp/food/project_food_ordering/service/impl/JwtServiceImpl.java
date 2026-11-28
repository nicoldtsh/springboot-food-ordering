package com.bootcamp.food.project_food_ordering.service.impl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import com.bootcamp.food.project_food_ordering.entity.account.AccountEntity;
import com.bootcamp.food.project_food_ordering.service.JwtService;
import lombok.RequiredArgsConstructor;

@Service
public class JwtServiceImpl implements JwtService {

  private final JwtEncoder jwtEncoder;
  private final long expirationMs;

  public JwtServiceImpl(JwtEncoder jwtEncoder,
      @Value("${app.jwt.expiration-ms}") long expirationMs) {
    this.jwtEncoder = jwtEncoder;
    this.expirationMs = expirationMs;
  }


  @Override
  public String generateToken(AccountEntity account) {
    Instant now = Instant.now();
    JwtClaimsSet claims = JwtClaimsSet.builder().issuer("food-ordering-app")
        .issuedAt(now).expiresAt(now.plus(expirationMs, ChronoUnit.MILLIS))
        .subject(account.getId().toString()).claim("phone", account.getPhone())
        .claim("role", account.getAccountRoleEntity().getRole()).build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return jwtEncoder.encode(JwtEncoderParameters.from(header, claims))
        .getTokenValue();
  }
}
