package com.manufacturing.office.common;

/**
 * 后端统一返回格式。
 * 前端会根据 code 判断请求是否成功，再读取 data 中的真正业务数据。
 */
public class ApiResult<T> {
  private int code;
  private String message;
  private T data;

  /**
   * 成功响应：约定 code=0 表示成功。
   */
  public static <T> ApiResult<T> ok(T data) {
    ApiResult<T> r = new ApiResult<>();
    r.code = 0;
    r.message = "ok";
    r.data = data;
    return r;
  }

  /**
   * 没有业务数据时使用的成功响应，例如删除成功、提交成功。
   */
  public static ApiResult<Void> ok() {
    return ok(null);
  }

  /**
   * 失败响应：code 可用来区分 400 参数错误、401 未登录、403 无权限等情况。
   */
  public static <T> ApiResult<T> fail(int code, String message) {
    ApiResult<T> r = new ApiResult<>();
    r.code = code;
    r.message = message;
    return r;
  }

  public int getCode() {
    return code;
  }

  public String getMessage() {
    return message;
  }

  public T getData() {
    return data;
  }
}
