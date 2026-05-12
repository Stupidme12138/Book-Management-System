package com.example.libraryms.dto.stats;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NameValueStat {
  private String name;
  private long value;
}
