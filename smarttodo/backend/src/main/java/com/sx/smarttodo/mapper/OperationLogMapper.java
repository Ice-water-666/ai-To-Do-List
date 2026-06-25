package com.sx.smarttodo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sx.smarttodo.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
