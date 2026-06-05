package com.attraction.session20_bai01.service;

import com.attraction.session20_bai01.entity.Employee;
import com.attraction.session20_bai01.entity.Token;
import com.attraction.session20_bai01.entity.TokenType;
import com.attraction.session20_bai01.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final TokenRepository tokenRepository;

    public void saveToken(
            Employee employee,
            String tokenValue,
            TokenType tokenType
    ) {

        Token token = Token.builder()
                .employee(employee)
                .tokenValue(tokenValue)
                .tokenType(tokenType)
                .revoked(false)
                .expired(false)
                .build();

        tokenRepository.save(token);
    }

    public void revokeAllEmployeeTokens(
            Employee employee
    ) {

        List<Token> validTokens =
                tokenRepository
                        .findByEmployeeAndRevokedFalseAndExpiredFalse(
                                employee);

        validTokens.stream()
                .forEach(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                });

        tokenRepository.saveAll(validTokens);
    }
}