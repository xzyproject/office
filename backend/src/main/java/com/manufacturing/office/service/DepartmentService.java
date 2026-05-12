package com.manufacturing.office.service;

import com.manufacturing.office.common.BusinessException;
import com.manufacturing.office.entity.Department;
import com.manufacturing.office.mapper.DepartmentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

  private final DepartmentMapper departmentMapper;
  private final OperationLogService operationLogService;

  public DepartmentService(DepartmentMapper departmentMapper, OperationLogService operationLogService) {
    this.departmentMapper = departmentMapper;
    this.operationLogService = operationLogService;
  }

  public List<Department> list() {
    return departmentMapper.listAll();
  }

  @Transactional
  public void save(Department department, long operatorId) {
    if (department.getName() == null || department.getName().isBlank()) {
      throw new BusinessException("部门名称不能为空");
    }
    if (department.getCode() == null || department.getCode().isBlank()) {
      throw new BusinessException("部门编码不能为空");
    }
    if (department.getId() == null) {
      departmentMapper.insert(department);
      operationLogService.record(operatorId, "CREATE_DEPARTMENT", "DEPARTMENT", department.getId(), "新增部门：" + department.getName());
    } else {
      departmentMapper.update(department);
      operationLogService.record(operatorId, "UPDATE_DEPARTMENT", "DEPARTMENT", department.getId(), "编辑部门：" + department.getName());
    }
  }

  @Transactional
  public void delete(long id, long operatorId) {
    if (departmentMapper.countUsers(id) > 0) {
      throw new BusinessException("部门下存在用户，无法删除");
    }
    departmentMapper.deleteById(id);
    operationLogService.record(operatorId, "DELETE_DEPARTMENT", "DEPARTMENT", id, "删除部门");
  }
}
