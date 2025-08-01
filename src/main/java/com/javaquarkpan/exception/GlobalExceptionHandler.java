package com.javaquarkpan.exception;


import cn.hutool.core.util.StrUtil;
import com.javaquarkpan.response.RestResponse;
import com.javaquarkpan.service.QuarkPanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

import javax.annotation.Resource;
import java.util.Map;


/**
 * @description: 异常处理
 * @author: hwk
 **/
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Resource
    private QuarkPanService quarkPanService;

    /**
     * 处理ServiceException
     */
    @ExceptionHandler(ServiceException.class)
    @ResponseStatus(HttpStatus.OK)
    public RestResponse handleServiceException(ServiceException e) {
        return RestResponse.error(e.getCodeEnum().getCode(), e.getMsg());
    }


    /**
     * 404异常捕获
     *
     * @param e
     * @return
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public RestResponse handlerNoFoundException(NoHandlerFoundException e) {
        return RestResponse.error(HttpStatus.NOT_FOUND.value(), "路径不存在，请检查路径是否正确");
    }

    /**
     * 405 错误的请求方式捕获
     *
     * @param e
     * @return
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public RestResponse methodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        return RestResponse.error(HttpStatus.METHOD_NOT_ALLOWED.value(), "不支持" + e.getMethod() + "请求");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public RestResponse handleDuplicateKeyException(DuplicateKeyException e) {
        log.error(e.getMessage(), e);
        return RestResponse.error("数据库中已存在该记录");
    }

    /**
     * post请求捕获body无参数异常
     *
     * @param e
     * @return
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public RestResponse httpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.error(e.getMessage(), e);
        return RestResponse.error("请在body传入参数");
    }

    /**
     * 非空捕获
     *
     * @param
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return RestResponse.error(errorMessage);
    }

    @ExceptionHandler(Exception.class)
    public RestResponse handleException(Exception e) {
        log.error(e.getMessage(), e);
        return RestResponse.error();
    }

}
