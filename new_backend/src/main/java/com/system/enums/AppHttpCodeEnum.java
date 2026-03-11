package com.system.enums;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.system.entity.ResponseResult;

public enum AppHttpCodeEnum {
    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权或token已过期"),
    FORBIDDEN(403, "无权限操作"),

    // 业务规则错误
    OPERATION_NOT_ALLOWED(406, "操作不允许"),

    // 数据相关
    DATA_NOT_FOUND(404, "数据不存在"),
    DUPLICATE_RECORD(409, "数据已存在"),

    // 用户相关
    USERNAME_EXIST(409001, "用户名已存在"),
    ACCOUNT_EXIST(409002, "账号已存在"),
    PHONE_EXIST(409003, "手机号已存在"),
    EMAIL_EXIST(409004, "邮箱已存在"),
    LOGIN_ERROR(401001, "用户名或密码错误"),
    OLD_PASSWORD_ERROR(400001, "旧密码输入错误"),

    // 系统错误
    SYSTEM_ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂时不可用"),
    PARAM_REQUIRED(402, "不能为空"),
    NO_OPERATOR_AUTH(401, "无权限"),
    PARAM_ERROR(406, "参数错误"),
    PARAM_INVALID(406,"数据不存在" ),
    DATA_NOT_EXIST(405,"记录不存在" ),
    DATA_EXIST(405,"数据已经存在" ),
    QUESTIONNAIRE_NOT_PUBLISHED(400,"问卷未发布" ),
    QUESTIONNAIRE_ALREADY_SUBMITTED(405,"已经提交过问卷" ),
    INVALID_TOKEN(400, "无效token"), NEED_LOGIN(400,"请先登录" ), REQUIRED_PARAM_MISSING(400, "请填写内容");


    private final int code;
    private final String msg;

    AppHttpCodeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    /**
     * 使用枚举自带的错误消息
     */
    public ResponseResult errorResult() {
        return ResponseResult.errorResult(this.code, this.msg);
    }

    /**
     * 使用自定义错误消息
     */
    public ResponseResult errorResult(String customMsg) {
        return ResponseResult.errorResult(this.code, StringUtils.isNotBlank(customMsg) ? customMsg : this.msg);
    }
}