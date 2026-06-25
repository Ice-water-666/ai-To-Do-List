package com.sx.smarttodo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sx.smarttodo.entity.Todo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TodoMapper extends BaseMapper<Todo> {
}
