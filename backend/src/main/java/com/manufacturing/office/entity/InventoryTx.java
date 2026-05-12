package com.manufacturing.office.entity;

import java.time.LocalDateTime;

public class InventoryTx {
  private Long id;
  private Long itemId;
  private Integer delta;
  private Integer beforeQuantity;
  private Integer afterQuantity;
  private String reason;
  private Long refId;
  private Long operatorId;
  private String note;
  private LocalDateTime createdAt;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getItemId() {
    return itemId;
  }

  public void setItemId(Long itemId) {
    this.itemId = itemId;
  }

  public Integer getDelta() {
    return delta;
  }

  public void setDelta(Integer delta) {
    this.delta = delta;
  }

  public Integer getBeforeQuantity() {
    return beforeQuantity;
  }

  public void setBeforeQuantity(Integer beforeQuantity) {
    this.beforeQuantity = beforeQuantity;
  }

  public Integer getAfterQuantity() {
    return afterQuantity;
  }

  public void setAfterQuantity(Integer afterQuantity) {
    this.afterQuantity = afterQuantity;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    this.reason = reason;
  }

  public Long getRefId() {
    return refId;
  }

  public void setRefId(Long refId) {
    this.refId = refId;
  }

  public Long getOperatorId() {
    return operatorId;
  }

  public void setOperatorId(Long operatorId) {
    this.operatorId = operatorId;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}
