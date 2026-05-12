package com.example.libraryms.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BorrowRecord {
  private Long id;
  private Long readerId;
  private String readerCardNo;
  private String readerName;
  private Long bookId;
  private String bookTitle;
  private LocalDateTime borrowTime;
  private LocalDateTime dueTime;
  private LocalDateTime returnTime;
  private String status; // BORROWED / RETURNED
  private Long operatorUserId;
  private String operatorUsername;
  private String remark;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

