package com.attraction.session20_bai01.service;

import com.attraction.session20_bai01.dto.LoginRequest;
import com.attraction.session20_bai01.dto.LoginResponse;
import com.attraction.session20_bai01.entity.Employee;
import com.attraction.session20_bai01.entity.Token;
import com.attraction.session20_bai01.entity.TokenType;
import com.attraction.session20_bai01.repository.EmployeeRepository;
import com.attraction.session20_bai01.repository.TokenRepository;
import com.attraction.session20_bai01.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.
        UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final EmployeeRepository employeeRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenRepository tokenRepository;
    private final TokenService tokenService;

    public LoginResponse login(
            LoginRequest request
    ) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee =
                employeeRepository
                        .findByUsername(request.getUsername())
                        .orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(employee);

        String refreshToken =
                jwtService.generateRefreshToken(employee);

        tokenService.saveToken(
                employee,
                accessToken,
                TokenType.ACCESS
        );

        tokenService.saveToken(
                employee,
                refreshToken,
                TokenType.REFRESH
        );

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public LoginResponse refreshToken(
            String refreshToken
    ) {

        Token token =
                tokenRepository
                        .findByTokenValue(refreshToken)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Refresh token not found"
                                )
                        );

        if (token.isRevoked() || token.isExpired()) {
            throw new RuntimeException(
                    "Refresh token invalid"
            );
        }

        Employee employee = token.getEmployee();

        String newAccessToken =
                jwtService.generateAccessToken(employee);

        tokenService.saveToken(
                employee,
                newAccessToken,
                TokenType.ACCESS
        );

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public void logout(
            String accessToken
    ) {

        String username =
                jwtService.extractUsername(accessToken);

        Employee employee =
                employeeRepository
                        .findByUsername(username)
                        .orElseThrow();

        tokenService.revokeAllEmployeeTokens(employee);

        SecurityContextHolder.clearContext();
    }
}