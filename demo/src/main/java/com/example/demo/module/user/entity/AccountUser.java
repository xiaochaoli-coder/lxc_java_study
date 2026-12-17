package com.example.demo.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/** 用户表 account_user。一个账号对应一个人，社区和商城都用 userId 关联。 */
@TableName("account_user")
public class AccountUser {

    @TableId
    private Long id;
    private String userId;
    private String loginName;
    private String passwordHash;
    private String username;
    private String icon;
    private String introduction;
    private String backgroundImage;
    private String email;
    private String phone;
    private String roleCode;
    private Integer status;
    private Long commentBanEndTime;
    private Integer reviewExempt;
    private Integer normAccepted;
    private String inviteCode;
    private String invitedByUserId;
    private String locale;
    private String theme;
    private Integer mustChangePassword;
    private Long fansCount;
    private Long followCount;
    private Long likeCount;
    private Long repostsCount;
    private Integer tokenVersion;
    private Integer loginFailCount;
    private Long lockUntil;
    private Long createTime;
    private Long updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getLoginName() { return loginName; }
    public void setLoginName(String loginName) { this.loginName = loginName; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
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
    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Long getCommentBanEndTime() { return commentBanEndTime; }
    public void setCommentBanEndTime(Long commentBanEndTime) { this.commentBanEndTime = commentBanEndTime; }
    public Integer getReviewExempt() { return reviewExempt; }
    public void setReviewExempt(Integer reviewExempt) { this.reviewExempt = reviewExempt; }
    public Integer getNormAccepted() { return normAccepted; }
    public void setNormAccepted(Integer normAccepted) { this.normAccepted = normAccepted; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
    public String getInvitedByUserId() { return invitedByUserId; }
    public void setInvitedByUserId(String invitedByUserId) { this.invitedByUserId = invitedByUserId; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public Integer getMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(Integer mustChangePassword) { this.mustChangePassword = mustChangePassword; }
    public Long getFansCount() { return fansCount; }
    public void setFansCount(Long fansCount) { this.fansCount = fansCount; }
    public Long getFollowCount() { return followCount; }
    public void setFollowCount(Long followCount) { this.followCount = followCount; }
    public Long getLikeCount() { return likeCount; }
    public void setLikeCount(Long likeCount) { this.likeCount = likeCount; }
    public Long getRepostsCount() { return repostsCount; }
    public void setRepostsCount(Long repostsCount) { this.repostsCount = repostsCount; }
    public Integer getTokenVersion() { return tokenVersion; }
    public void setTokenVersion(Integer tokenVersion) { this.tokenVersion = tokenVersion; }
    public Integer getLoginFailCount() { return loginFailCount; }
    public void setLoginFailCount(Integer loginFailCount) { this.loginFailCount = loginFailCount; }
    public Long getLockUntil() { return lockUntil; }
    public void setLockUntil(Long lockUntil) { this.lockUntil = lockUntil; }
    public Long getCreateTime() { return createTime; }
    public void setCreateTime(Long createTime) { this.createTime = createTime; }
    public Long getUpdateTime() { return updateTime; }
    public void setUpdateTime(Long updateTime) { this.updateTime = updateTime; }
}
