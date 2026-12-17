package com.example.demo.module.user.vo;

import java.util.ArrayList;
import java.util.List;

/** 登录、刷新和 GET /account/me 返回的本人资料。个人主页不要复用这个对象。 */
public class AccountProfileVo {

    private String userId;
    private String loginName;
    private String username;
    private String icon;
    private String introduction;
    private String backgroundImage;
    private String email;
    private String phone;
    private String role;
    private List<String> permissions = new ArrayList<>();
    private boolean featuredEntryEnabled;
    private long commentBanEndTime;
    private boolean reviewExempt;
    private boolean mustChangePassword;
    private String locale;
    private String theme;
    private String inviteCode;
    private long fansCount;
    private long followCount;
    private long likeCount;
    private long repostsCount;
    private long registerTime;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getLoginName() { return loginName; }
    public void setLoginName(String loginName) { this.loginName = loginName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getIntroduction() { return introduction; }
    public void setIntroduction(String introduction) { this.introduction = introduction; }
    public String getBackgroundImage() { return backgroundImage; }
    public void setBackgroundImage(String backgroundImage) { this.backgroundImage = backgroundImage; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public List<String> getPermissions() { return permissions; }
    public void setPermissions(List<String> permissions) { this.permissions = permissions; }
    public boolean getFeaturedEntryEnabled() { return featuredEntryEnabled; }
    public void setFeaturedEntryEnabled(boolean featuredEntryEnabled) { this.featuredEntryEnabled = featuredEntryEnabled; }
    public long getCommentBanEndTime() { return commentBanEndTime; }
    public void setCommentBanEndTime(long commentBanEndTime) { this.commentBanEndTime = commentBanEndTime; }
    public boolean getReviewExempt() { return reviewExempt; }
    public void setReviewExempt(boolean reviewExempt) { this.reviewExempt = reviewExempt; }
    public boolean getMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
    public long getFansCount() { return fansCount; }
    public void setFansCount(long fansCount) { this.fansCount = fansCount; }
    public long getFollowCount() { return followCount; }
    public void setFollowCount(long followCount) { this.followCount = followCount; }
    public long getLikeCount() { return likeCount; }
    public void setLikeCount(long likeCount) { this.likeCount = likeCount; }
    public long getRepostsCount() { return repostsCount; }
    public void setRepostsCount(long repostsCount) { this.repostsCount = repostsCount; }
    public long getRegisterTime() { return registerTime; }
    public void setRegisterTime(long registerTime) { this.registerTime = registerTime; }
}
