package com.example.libraryms.dto.readerAuth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReaderMeResponse {
  private Long id;
  private String cardNo;
  private String name;
  private String role;
}