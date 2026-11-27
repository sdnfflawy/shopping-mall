package com.company.shop.common;

/** 업무 규칙 위반 등 사용자에게 메시지를 보여줄 예외. status 기본 200(+success=false), 인증/권한은 401/403. */
public class BizException extends RuntimeException {
    
    private final int status;

    public BizException(String message) {
        this(200, message);
    }

    public BizException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }

}