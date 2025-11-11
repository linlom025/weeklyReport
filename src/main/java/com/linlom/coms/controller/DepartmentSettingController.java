package com.linlom.coms.controller;

import com.linlom.coms.dto.ApiResponse;
import com.linlom.coms.dto.DepartmentSettingRequest;
import com.linlom.coms.dto.DepartmentSettingResponse;
import com.linlom.coms.service.DepartmentSettingService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/settings/department")
@PreAuthorize("hasRole('MANAGER')")
@RequiredArgsConstructor
public class DepartmentSettingController {

  private final DepartmentSettingService departmentSettingService;

  @GetMapping
  public ApiResponse<DepartmentSettingResponse> currentSetting() {
    return ApiResponse.success(departmentSettingService.currentSetting());
  }

  @PutMapping
  public ApiResponse<DepartmentSettingResponse> update(
      @Valid @RequestBody DepartmentSettingRequest request) {
    return ApiResponse.success(departmentSettingService.updateSetting(request));
  }
}
