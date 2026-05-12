package com.example.libraryms.dto.overdue;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OverdueItem {
  private Long recordId;
  private Long readerId;
  private String readerCardNo;
  private String readerName;
  private Long bookId;
  private String bookTitle;
  private LocalDateTime borrowTime;
  private LocalDateTime dueTime;
  private Long overdueDays;
}

