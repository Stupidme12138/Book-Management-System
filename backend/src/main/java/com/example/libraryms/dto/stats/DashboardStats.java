package com.example.libraryms.dto.stats;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DashboardStats {
  private List<DailyBorrowPoint> borrow7Days;
  private List<NameValueStat> categoryStockPie;
}
