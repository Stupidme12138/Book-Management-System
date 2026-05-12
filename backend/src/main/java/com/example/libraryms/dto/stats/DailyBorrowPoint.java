package com.example.libraryms.dto.stats;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyBorrowPoint {
  private String date;
  private long count;
}
