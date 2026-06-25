package com.sx.smarttodo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sx.smarttodo.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> listAll();
}
