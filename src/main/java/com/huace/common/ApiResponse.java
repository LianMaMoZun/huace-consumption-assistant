package com.huace.common;

public class ApiResponse<T> {

    // 请求是否成功
    private boolean success;

    // 返回提示信息
    private String message;

    // 返回的实际业务数据
    private T data;

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // Getter：获取请求是否成功
    public boolean isSuccess() {
        return success;
    }

    // Setter：修改请求是否成功
    public void setSuccess(boolean success) {
        this.success = success;
    }

    // Getter：获取提示信息
    public String getMessage() {
        return message;
    }

    // Setter：修改提示信息
    public void setMessage(String message) {
        this.message = message;
    }

    // Getter：获取实际业务数据
    public T getData() {
        return data;
    }

    // Setter：修改实际业务数据
    public void setData(T data) {
        this.data = data;
    }

    // 创建成功响应
    public static <T> ApiResponse<T> success(T data) {
        /*  ApiResponse<T>：表示success这个方法返回一个 ApiResponse 对象，其中存放的数据类型是 T。与static <T>声明方法的泛型相同。
        static <T>：因为类级别的 T 属于泛型类的具体对象类型。static 方法属于类本身，不依赖某个具体对象。静态方法不能直接使用类级别的泛型。
        所以需要在static后声明泛型。表示这个静态方法可以适配不同数据类型。*/
        return new ApiResponse<>(true, "操作成功", data);
        /*  <> 叫作菱形运算符。作用是让 Java 编译器自动推断泛型类型。*/
    }

    // 创建失败响应
    public static <T> ApiResponse<T> failure(String message) {
        return new ApiResponse<>(false, message, null);
    }

}