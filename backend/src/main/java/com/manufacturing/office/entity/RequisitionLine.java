package com.manufacturing.office.entity;

public class RequisitionLine {
  private Long id;
  private Long requisitionId;
  private Long itemId;
  private Integer qtyRequested;
  private Integer qtyApproved;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getRequisitionId() {
    return requisitionId;
  }

  public void setRequisitionId(Long requisitionId) {
    this.requisitionId = requisitionId;
  }

  public Long getItemId() {
    return itemId;
  }

  public void setItemId(Long itemId) {
    this.itemId = itemId;
  }

  public Integer getQtyRequested() {
    return qtyRequested;
  }

  public void setQtyRequested(Integer qtyRequested) {
    this.qtyRequested = qtyRequested;
  }

  public Integer getQtyApproved() {
    return qtyApproved;
  }

  public void setQtyApproved(Integer qtyApproved) {
    this.qtyApproved = qtyApproved;
  }
}
