package com.example.demo.module.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.api.ResultCode;
import com.example.demo.common.auth.CurrentUser;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.dto.AccountUpdateRequest;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mapper.AccountPermissionMapper;
import com.example.demo.module.user.mapper.AccountUserMapper;
import com.example.demo.module.user.profile.ProfileUrlChecker;
import com.example.demo.module.user.vo.AccountProfileVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户资料和社区会用到的计数更新。
 * 精选开关不在这里保存，调用方通过角色判断 {@link CurrentUser#canFeature()}。
 */
@Service
public class AccountUserService {

    private final AccountUserMapper accountUserMapper;
    private final AccountPermissionMapper accountPermissionMapper;
    private final ProfileUrlChecker profileUrlChecker;

    public AccountUserService(AccountUserMapper accountUserMapper,
                              AccountPermissionMapper accountPermissionMapper,
                              ProfileUrlChecker profileUrlChecker) {
        this.accountUserMapper = accountUserMapper;
        this.accountPermissionMapper = accountPermissionMapper;
        this.profileUrlChecker = profileUrlChecker;
    }

    public AccountUser requireByUserId(String userId) {
        AccountUser user = accountUserMapper.selectByUserId(userId);
        if (user == null) {
            throw new BizException(ResultCode.BIZ, "用户不存在");
        }
        return user;
    }

    public Map<String, AccountUser> mapByIds(Collection<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<AccountUser> users = accountUserMapper.selectList(new LambdaQueryWrapper<AccountUser>()
                .in(AccountUser::getUserId, userIds));
        Map<String, AccountUser> result = new HashMap<>();
        for (AccountUser user : users) {
            result.put(user.getUserId(), user);
        }
        return result;
    }

    /**
     * 社区互动成功后增减粉丝、关注、获赞、被转发。增量为 0 的列也会写回原值，结果与只改非零列相同。
     */
    public void changeCounts(String userId, long fansDelta, long followDelta, long likeDelta, long repostDelta) {
        int updated = accountUserMapper.changeCounts(
                userId, fansDelta, followDelta, likeDelta, repostDelta, System.currentTimeMillis());
        if (updated != 1) {
            throw new BizException(ResultCode.BIZ, "用户不存在");
        }
    }

    public AccountProfileVo currentProfile(CurrentUser currentUser) {
        return toProfile(requireByUserId(currentUser.getUserId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(CurrentUser currentUser, AccountUpdateRequest request) {
        if (request == null
                || (request.getIcon() == null
                && request.getUsername() == null
                && request.getIntroduction() == null
                && request.getBackgroundImage() == null)) {
            throw new BizException(ResultCode.BIZ, "没有可更新的资料");
        }
        AccountUser user = requireByUserId(currentUser.getUserId());
        if (request.getUsername() != null) {
            String username = request.getUsername().trim();
            if (username.isEmpty()) {
                throw new BizException(ResultCode.BIZ, "昵称不能为空");
            }
            assertCodePointLength(username, 2, 20, "昵称长度为 2 到 20 个字");
            user.setUsername(username);
        }
        if (request.getIntroduction() != null) {
            String introduction = request.getIntroduction().trim();
            assertCodePointLength(introduction, 0, 100, "简介长度不能超过 100 个字");
            user.setIntroduction(introduction);
        }
        if (request.getIcon() != null) {
            profileUrlChecker.check(request.getIcon());
            user.setIcon(request.getIcon());
        }
        if (request.getBackgroundImage() != null) {
            profileUrlChecker.check(request.getBackgroundImage());
            user.setBackgroundImage(request.getBackgroundImage());
        }
        user.setUpdateTime(System.currentTimeMillis());
        accountUserMapper.updateById(user);
    }

    public AccountProfileVo toProfile(AccountUser user) {
        AccountProfileVo profile = new AccountProfileVo();
        profile.setUserId(user.getUserId());
        profile.setLoginName(user.getLoginName());
        profile.setUsername(nullToEmpty(user.getUsername()));
        profile.setIcon(nullToEmpty(user.getIcon()));
        profile.setIntroduction(nullToEmpty(user.getIntroduction()));
        profile.setBackgroundImage(nullToEmpty(user.getBackgroundImage()));
        profile.setRole(user.getRoleCode());
        List<String> permissions = permissionCodes(user);
        profile.setPermissions(permissions);
        boolean featured = CurrentUser.ROLE_ADMIN.equals(user.getRoleCode())
                || permissions.contains(CurrentUser.COMMUNITY_CONFIG);
        profile.setFeaturedEntryEnabled(featured);
        profile.setEmail(user.getEmail());
        profile.setPhone(user.getPhone());
        profile.setReviewExempt(user.getReviewExempt() != null && user.getReviewExempt() == 1);
        profile.setMustChangePassword(user.getMustChangePassword() != null && user.getMustChangePassword() == 1);
        profile.setLocale(user.getLocale());
        profile.setTheme(user.getTheme());
        profile.setInviteCode(user.getInviteCode());
        profile.setRegisterTime(user.getCreateTime() == null ? 0L : user.getCreateTime());
        profile.setCommentBanEndTime(user.getCommentBanEndTime() == null ? 0L : user.getCommentBanEndTime());
        profile.setFansCount(zero(user.getFansCount()));
        profile.setFollowCount(zero(user.getFollowCount()));
        profile.setLikeCount(zero(user.getLikeCount()));
        profile.setRepostsCount(zero(user.getRepostsCount()));
        return profile;
    }

    public void assertCodePointLength(String text, int min, int max, String message) {
        int length = text.codePointCount(0, text.length());
        if (length < min || length > max) {
            throw new BizException(ResultCode.BIZ, message);
        }
    }

    private List<String> permissionCodes(AccountUser user) {
        if (CurrentUser.ROLE_ADMIN.equals(user.getRoleCode())) {
            return List.of(
                    CurrentUser.COMMUNITY_AUDIT,
                    CurrentUser.COMMUNITY_CONFIG,
                    CurrentUser.PRODUCT,
                    CurrentUser.ORDER,
                    CurrentUser.BUFF,
                    CurrentUser.USER_ADMIN);
        }
        List<String> codes = accountPermissionMapper.selectCodes(user.getUserId());
        return codes == null ? new ArrayList<>() : codes;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private long zero(Long value) {
        return value == null ? 0L : value;
    }
}
