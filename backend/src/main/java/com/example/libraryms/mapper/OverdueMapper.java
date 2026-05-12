package com.example.libraryms.mapper;

import com.example.libraryms.dto.overdue.OverdueItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OverdueMapper {
  long count(@Param("keyword") String keyword);

  List<OverdueItem> page(@Param("keyword") String keyword,
                         @Param("offset") int offset,
                         @Param("limit") int limit);
}

