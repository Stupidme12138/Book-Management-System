/**
 * 图书实体类
 * @author      Moy
 * @date        2026-04-22
 * @story       Story5 - 图书信息管理（#70746255）
 * @task        Task#70746275 - 图书信息录入
 */
package com.example.libraryms.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Book {
  private Long id;
  private String isbn;
  private String title;
  private String coverImage;
  private String author;
  private String description;
  private String publisher;
  private LocalDate publishDate;
  private Long categoryId;
  private String subject;
  private String shelfLocation;
  private Integer totalQty;
  private Integer availableQty;
  private String status; // ENABLED / DISABLED
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

