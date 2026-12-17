package com.example.demo.module.user.dto;

/**
 * 资料修改。字段为 null 表示这次不改；空字符串对图片表示清空，对昵称表示非法。
 */
public class AccountUpdateRequest {

    private String icon;
    private String username;
    private String introduction;
    private String backgroundImage;

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }
}
