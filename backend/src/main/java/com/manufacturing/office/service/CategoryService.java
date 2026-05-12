package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.entity.SupplyCategory;
import com.manufacturing.office.mapper.CategoryMapper;
import com.manufacturing.office.mapper.ItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

  private final CategoryMapper categoryMapper;
  private final ItemMapper itemMapper;
  private final OperationLogService operationLogService;

  public CategoryService(CategoryMapper categoryMapper, ItemMapper itemMapper,
                         OperationLogService operationLogService) {
    this.categoryMapper = categoryMapper;
    this.itemMapper = itemMapper;
    this.operationLogService = operationLogService;
  }

  public List<SupplyCategory> list(String keyword) {
    return categoryMapper.listAll(keyword);
  }

  @Transactional
  public void save(SupplyCategory c, long operatorId) {
    if (c.getName() == null || c.getName().isBlank()) {
      throw new BusinessException("分类名称不能为空");
    }
    if (c.getSortOrder() == null) {
      c.setSortOrder(0);
    }
    if (c.getId() == null) {
      categoryMapper.insert(c);
      operationLogService.record(operatorId, "CREATE_CATEGORY", "CATEGORY", c.getId(), "新增分类：" + c.getName());
    } else {
      categoryMapper.update(c);
      operationLogService.record(operatorId, "UPDATE_CATEGORY", "CATEGORY", c.getId(), "编辑分类：" + c.getName());
    }
  }

  @Transactional
  public void delete(long id, long operatorId) {
    if (itemMapper.countByCategory(id) > 0) {
      throw new BusinessException("分类下仍有用品，无法删除");
    }
    categoryMapper.deleteById(id);
    operationLogService.record(operatorId, "DELETE_CATEGORY", "CATEGORY", id, "删除分类");
  }
}
