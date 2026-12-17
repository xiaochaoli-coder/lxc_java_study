package com.example.demo.module.user.service;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.config.AccountProperties;
import com.example.demo.module.user.mapper.AccountUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录失败次数单独提交。
 * 如果写在登录大事务里，密码错误抛出的异常会把“次数 +1”一起回滚，锁定就永远不会生效。
 */
@Service
public class AccountLoginLockService {

    private final AccountUserMapper accountUserMapper;
    private final AccountProperties accountProperties;

    public AccountLoginLockService(AccountUserMapper accountUserMapper, AccountProperties accountProperties) {
        this.accountUserMapper = accountUserMapper;
        this.accountProperties = accountProperties;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void recordFailure(String userId) {
        long now = System.currentTimeMillis();
        long lockUntil = now + accountProperties.getLogin().getLockMs();
        accountUserMapper.recordLoginFailure(userId, accountProperties.getLogin().getMaxFail(), lockUntil, now);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void clearFailure(String userId) {
        accountUserMapper.clearLoginFailure(userId, System.currentTimeMillis());
    }

    public void assertNotLocked(Long lockUntil) {
        if (lockUntil != null && lockUntil > System.currentTimeMillis()) {
            throw new BizException(ResultCode.BIZ, "登录失败次数过多，请稍后再试");
        }
    }

    public boolean lockExpired(Long lockUntil) {
        return lockUntil != null && lockUntil > 0 && lockUntil <= System.currentTimeMillis();
    }
}
