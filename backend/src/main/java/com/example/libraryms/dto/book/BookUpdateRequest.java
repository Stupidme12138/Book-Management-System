/**
 * 图书更新请求 DTO
 * @author      Moy
 * @date        2026-04-22
 * @story       Story5 - 图书信息管理（#70746255）
 * @task        Task#70746370 - 图书信息修改、删除、查询
 */
package com.example.libraryms.dto.book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BookUpdateRequest {
  private String isbn;

  @NotBlank(message = "书名不能为空")
  private String title;

  private String coverImage;
  private String author;
  private String description;
  private String publisher;
  private LocalDate publishDate;
  private Long categoryId;
  private String subject;
  private String shelfLocation;

  @Min(value = 1, message = "馆藏数量必须 >= 1")
  private Integer totalQty;

  private String status; // ENABLED / DISABLED
}

