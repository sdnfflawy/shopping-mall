package com.company.shop.common;

/** 모든 API 응답 공통 형식: { success, message, data } (광고캐시백과 동일) */
public class ApiResponse<T> {
    
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> r = new ApiResponse<T>();
        r.success = true;
        r.data = data;
        return r;
    }

    public static ApiResponse<Void> done(String message) {
        ApiResponse<Void> r = new ApiResponse<Void>();
        r.success = true;
        r.message = message;
        return r;
    }

    public static ApiResponse<Void> fail(String message) {
        ApiResponse<Void> r = new ApiResponse<Void>();
        r.success = false;
        r.message = message;
        return r;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
	
}