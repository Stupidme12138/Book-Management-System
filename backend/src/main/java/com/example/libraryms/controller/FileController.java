package com.example.libraryms.controller;

import com.example.libraryms.common.ApiResponse;
import com.example.libraryms.service.AliOssService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {
  private final AliOssService aliOssService;

  public FileController(AliOssService aliOssService) {
    this.aliOssService = aliOssService;
  }

  @PostMapping("/cover")
  @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
  public ApiResponse<String> uploadCover(@RequestParam("file") MultipartFile file) {
    return ApiResponse.ok(aliOssService.uploadBookCover(file));
  }
}
