package com.example.libraryms.controller;

import com.example.libraryms.common.ApiResponse;
import com.example.libraryms.dto.stats.DailyBorrowPoint;
import com.example.libraryms.dto.stats.DashboardStats;
import com.example.libraryms.dto.stats.OverviewStats;
import com.example.libraryms.mapper.StatsMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
  private final StatsMapper statsMapper;

  public StatsController(StatsMapper statsMapper) {
    this.statsMapper = statsMapper;
  }

  @GetMapping("/overview")
  public ApiResponse<OverviewStats> overview() {
    long totalBooks = statsMapper.countBooks(null);
    long enabledBooks = statsMapper.countBooks("ENABLED");
    long availableBooks = statsMapper.sumAvailableBooks();
    long activeReaders = statsMapper.countReaders("ACTIVE");
    long borrowedCount = statsMapper.countBorrowRecords("BORROWED");
    long totalBorrowRecords = statsMapper.countBorrowRecords(null);
    return ApiResponse.ok(new OverviewStats(
        totalBooks, enabledBooks, availableBooks, activeReaders, borrowedCount, totalBorrowRecords
    ));
  }

  @GetMapping("/dashboard")
  public ApiResponse<DashboardStats> dashboard() {
    List<Map<String, Object>> raw = statsMapper.borrowDailyLast7DaysRaw();
    Map<String, Long> dailyCount = new HashMap<>();
    for (Map<String, Object> row : raw) {
      String statDate = String.valueOf(row.get("statDate"));
      long statCount = ((Number) row.get("statCount")).longValue();
      dailyCount.put(statDate, statCount);
    }

    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    List<DailyBorrowPoint> borrow7Days = new ArrayList<>();
    LocalDate today = LocalDate.now();
    for (int i = 6; i >= 0; i--) {
      String date = today.minusDays(i).format(fmt);
      borrow7Days.add(new DailyBorrowPoint(date, dailyCount.getOrDefault(date, 0L)));
    }

    return ApiResponse.ok(new DashboardStats(
        borrow7Days,
        statsMapper.categoryStockDistribution()
    ));
  }
}

