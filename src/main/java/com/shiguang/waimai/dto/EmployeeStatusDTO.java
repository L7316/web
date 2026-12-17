package com.shiguang.waimai.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 批量停用 / 启用账号参数
 *
 * ids    —— 要操作的账号 id 集合（前端勾选的行）
 * status —— 目标状态：1 启用 / 0 禁用（批量停用传 0）
 */
@Data
public class EmployeeStatusDTO {

    @NotEmpty(message = "请选择要操作的账号")
    private List<Long> ids;

    @NotNull(message = "请指定状态")
    private Integer status;
}
