package com.example.libraryms.mapper;

import com.example.libraryms.dto.stats.NameValueStat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface StatsMapper {
  long countBooks(@Param("status") String status);
  long sumAvailableBooks();
  long countReaders(@Param("status") String status);
  long countBorrowRecords(@Param("status") String status);
  List<Map<String, Object>> borrowDailyLast7DaysRaw();
  List<NameValueStat> categoryStockDistribution();
}

