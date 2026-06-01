package com.qi.aichatserver.handler;

import com.qi.aichatcommon.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result exceptionHandler(Exception e){

        log.error("异常信息:{}",e.getMessage());

        return Result.error(
                e.getMessage()
        );
    }

}