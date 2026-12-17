package com.example.demo.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/** 运营被勾选的权限包。管理员不插入行，鉴权时直接视为拥有全部。 */
@TableName("account_permission")
public class AccountPermission {

    private String userId;
    private String permissionCode;
    private Long createTime;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPermissionCode() { return permissionCode; }
    public void setPermissionCode(String permissionCode) { this.permissionCode = permissionCode; }
    public Long getCreateTime() { return createTime; }
    public void setCreateTime(Long createTime) { this.createTime = createTime; }
}
