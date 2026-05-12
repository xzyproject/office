package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.entity.SupplyItem;
import com.manufacturing.office.mapper.InventoryMapper;
import com.manufacturing.office.mapper.InventoryTxMapper;
import com.manufacturing.office.mapper.ItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ItemService {

  private final ItemMapper itemMapper;
  private final InventoryMapper inventoryMapper;
  private final InventoryTxMapper inventoryTxMapper;
  private final OperationLogService operationLogService;

  public ItemService(ItemMapper itemMapper, InventoryMapper inventoryMapper,
                     InventoryTxMapper inventoryTxMapper, OperationLogService operationLogService) {
    this.itemMapper = itemMapper;
    this.inventoryMapper = inventoryMapper;
    this.inventoryTxMapper = inventoryTxMapper;
    this.operationLogService = operationLogService;
  }

  public List<Map<String, Object>> list(String keyword, Long categoryId) {
    return itemMapper.listWithCategory(keyword, categoryId);
  }

  @Transactional
  public void save(SupplyItem item, long operatorId) {
    validate(item);
    if (item.getUnit() == null || item.getUnit().isBlank()) {
      item.setUnit("件");
    }
    if (item.getSafetyStock() == null) {
      item.setSafetyStock(0);
    }
    if (item.getId() == null) {
      itemMapper.insert(item);
      inventoryMapper.insertRow(item.getId(), 0);
      operationLogService.record(operatorId, "CREATE_ITEM", "ITEM", item.getId(), "新增用品：" + item.getName());
    } else {
      itemMapper.update(item);
      operationLogService.record(operatorId, "UPDATE_ITEM", "ITEM", item.getId(), "编辑用品：" + item.getName());
    }
  }

  private void validate(SupplyItem item) {
    if (item.getName() == null || item.getName().isBlank()) {
      throw new BusinessException("用品名称不能为空");
    }
    if (item.getSku() == null || item.getSku().isBlank()) {
      throw new BusinessException("SKU 不能为空");
    }
    if (item.getCategoryId() == null) {
      throw new BusinessException("请选择分类");
    }
    if (item.getUnitPrice() == null) {
      throw new BusinessException("单价不能为空");
    }
    if (item.getUnitPrice().signum() < 0) {
      throw new BusinessException("单价不能小于 0");
    }
  }

  @Transactional
  public void delete(long id, long operatorId) {
    if (itemMapper.countLinesByItemId(id) > 0) {
      throw new BusinessException("该用品存在领用记录，无法删除");
    }
    if (inventoryTxMapper.countByItemId(id) > 0) {
      throw new BusinessException("该用品存在库存流水，无法删除");
    }
    inventoryMapper.deleteByItemId(id);
    itemMapper.deleteById(id);
    operationLogService.record(operatorId, "DELETE_ITEM", "ITEM", id, "删除用品");
  }
}
