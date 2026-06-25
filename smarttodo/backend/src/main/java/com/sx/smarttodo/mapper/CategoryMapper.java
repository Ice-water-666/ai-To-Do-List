package com.sx.smarttodo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sx.smarttodo.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
