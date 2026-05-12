package com.manufacturing.office.common;

/**
 * 业务异常。
 * 当业务规则不允许继续执行时抛出，例如库存不足、无权限、申请单不存在。
 */
public class BusinessException extends RuntimeException {
  private final int code;

  /**
   * 默认按 400 处理，表示请求内容或业务状态不符合要求。
   */
  public BusinessException(String message) {
    this(400, message);
  }

  public BusinessException(int code, String message) {
    super(message);
    this.code = code;
  }

  public int getCode() {
    return code;
  }
}
