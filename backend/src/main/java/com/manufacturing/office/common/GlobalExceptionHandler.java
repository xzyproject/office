package com.manufacturing.office.common;

import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 * Controller 中抛出的异常会在这里转换成统一的 ApiResult，前端就不用处理各种不同格式的错误。
 */
@RestControllerAdvice(basePackages = "com.manufacturing.office.controller")
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  public ApiResult<Void> handleBiz(BusinessException e) {
    return ApiResult.fail(e.getCode(), e.getMessage());
  }

  @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class})
  public ApiResult<Void> handleBadRequest(Exception e) {
    return ApiResult.fail(400, "请求参数无效");
  }

  @ExceptionHandler(Exception.class)
  public ApiResult<Void> handleOther(Exception e) {
    // 兜底异常不要把堆栈、SQL、密钥等内部信息返回给前端。
    return ApiResult.fail(500, "服务器内部错误");
  }
}
