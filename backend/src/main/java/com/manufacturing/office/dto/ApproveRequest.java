package com.manufacturing.office.dto;

import java.util.List;

public class ApproveRequest {
  private List<LineApprove> lines;
  private String approveNote;

  public List<LineApprove> getLines() {
    return lines;
  }

  public void setLines(List<LineApprove> lines) {
    this.lines = lines;
  }

  public String getApproveNote() {
    return approveNote;
  }

  public void setApproveNote(String approveNote) {
    this.approveNote = approveNote;
  }

  public static class LineApprove {
    private long lineId;
    private Integer qtyApproved;

    public long getLineId() {
      return lineId;
    }

    public void setLineId(long lineId) {
      this.lineId = lineId;
    }

    public Integer getQtyApproved() {
      return qtyApproved;
    }

    public void setQtyApproved(Integer qtyApproved) {
      this.qtyApproved = qtyApproved;
    }
  }
}
