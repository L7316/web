package com.shiguang.waimai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户端登录返回
 *
 * isNewUser 这个字段：同一个接口既处理登录也处理注册，
 * 前端需要知道该提示「登录成功」还是「欢迎新用户，已自动注册」。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginVO {

    private String token;

    private Long id;

    private String phone;

    private String name;

    /** true 表示这次是首次登录、刚刚自动注册 */
    private Boolean isNewUser;
}
