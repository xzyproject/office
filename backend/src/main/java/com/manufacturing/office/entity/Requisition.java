package com.manufacturing.office.entity;

import java.time.LocalDateTime;

public class Requisition {
  private Long id;
  private Long applicantId;
  private Long deptId;
  private String status;
  private String remark;
  private Long approverId;
  private LocalDateTime approvedAt;
  private String approveNote;
  private Long fulfilledBy;
  private LocalDateTime fulfilledAt;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getApplicantId() {
    return applicantId;
  }

  public void setApplicantId(Long applicantId) {
    this.applicantId = applicantId;
  }

  public Long getDeptId() {
    return deptId;
  }

  public void setDeptId(Long deptId) {
    this.deptId = deptId;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }

  public Long getApproverId() {
    return approverId;
  }

  public void setApproverId(Long approverId) {
    this.approverId = approverId;
  }

  public LocalDateTime getApprovedAt() {
    return approvedAt;
  }

  public void setApprovedAt(LocalDateTime approvedAt) {
    this.approvedAt = approvedAt;
  }

  public String getApproveNote() {
    return approveNote;
  }

  public void setApproveNote(String approveNote) {
    this.approveNote = approveNote;
  }

  public Long getFulfilledBy() {
    return fulfilledBy;
  }

  public void setFulfilledBy(Long fulfilledBy) {
    this.fulfilledBy = fulfilledBy;
  }

  public LocalDateTime getFulfilledAt() {
    return fulfilledAt;
  }

  public void setFulfilledAt(LocalDateTime fulfilledAt) {
    this.fulfilledAt = fulfilledAt;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }
}
