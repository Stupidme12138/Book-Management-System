package com.example.libraryms.controller;

import com.example.libraryms.common.ApiResponse;
import com.example.libraryms.common.PageResult;
import com.example.libraryms.dto.overdue.OverdueItem;
import com.example.libraryms.mapper.OverdueMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/overdues")
@PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
public class OverdueController {
  private final OverdueMapper overdueMapper;

  public OverdueController(OverdueMapper overdueMapper) {
    this.overdueMapper = overdueMapper;
  }

  @GetMapping
  public ApiResponse<PageResult<OverdueItem>> page(@RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
    int offset = Math.max(0, (page - 1) * pageSize);
    long total = overdueMapper.count(keyword);
    var items = overdueMapper.page(keyword, offset, pageSize);
    return ApiResponse.ok(new PageResult<>(total, items));
  }

  @GetMapping("/summary")
  public ApiResponse<Map<String, Long>> summary(@RequestParam(required = false) String keyword) {
    long total = overdueMapper.count(keyword);
    return ApiResponse.ok(Map.of("overdueCount", total));
  }
}

