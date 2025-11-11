package com.linlom.coms.controller;

import com.linlom.coms.dto.ApiResponse;
import com.linlom.coms.dto.UserResponse;
import com.linlom.coms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  @GetMapping("/me")
  public ApiResponse<UserResponse> currentUser() {
    return ApiResponse.success(userService.currentUserProfile());
  }
}
