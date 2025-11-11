package com.linlom.coms.service;

import com.linlom.coms.domain.RoleType;
import com.linlom.coms.domain.User;
import com.linlom.coms.dto.LoginRequest;
import com.linlom.coms.dto.LoginResponse;
import com.linlom.coms.service.AuditService;
import com.linlom.coms.security.JwtTokenService;
import com.linlom.coms.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final AuthenticationManager authenticationManager;
  private final JwtTokenService jwtTokenService;
  private final UserMapper userMapper;
  private final AuditService auditService;

  public LoginResponse login(LoginRequest request) {
    UsernamePasswordAuthenticationToken authToken =
        new UsernamePasswordAuthenticationToken(
            request.getAccount().toLowerCase(), request.getPassword());
    Authentication authentication = authenticationManager.authenticate(authToken);
    SecurityContextHolder.getContext().setAuthentication(authentication);

    UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
    if (principal.getRole() == RoleType.QUIT) {
      throw new BadCredentialsException("账号已停用");
    }
    User user = principal.getUser();
    String token = jwtTokenService.generateToken(principal, request.isRememberMe());
    long expireSeconds = jwtTokenService.resolveExpirationSeconds(request.isRememberMe());
    auditService.log("LOGIN", user.getAccount(), "用户登录");
    return LoginResponse.builder()
        .token(token)
        .expiresIn(expireSeconds)
        .user(userMapper.toResponse(user))
        .build();
  }
}
