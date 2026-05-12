package com.manufacturing.office.dto;

import java.util.List;

public class RequisitionCreateRequest {
  private Long deptId;
  private String remark;
  private List<Line> lines;

  public Long getDeptId() {
    return deptId;
  }

  public void setDeptId(Long deptId) {
    this.deptId = deptId;
  }

  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }

  public List<Line> getLines() {
    return lines;
  }

  public void setLines(List<Line> lines) {
    this.lines = lines;
  }

  public static class Line {
    private long itemId;
    private int qtyRequested;

    public long getItemId() {
      return itemId;
    }

    public void setItemId(long itemId) {
      this.itemId = itemId;
    }

    public int getQtyRequested() {
      return qtyRequested;
    }

    public void setQtyRequested(int qtyRequested) {
      this.qtyRequested = qtyRequested;
    }
  }
}
