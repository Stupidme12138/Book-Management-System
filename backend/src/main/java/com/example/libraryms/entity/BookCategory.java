/**
 * 图书分类实体类
 * @author      Moy
 * @date        2026-04-22
 * @story       Story5 - 图书信息管理（#70746255）
 * @task        Task#70746372 - 图书分类管理
 */
package com.example.libraryms.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookCategory {
  private Long id;
  private String name;
  private String subject;
  private String description;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}

