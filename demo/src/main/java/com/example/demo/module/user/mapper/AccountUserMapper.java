package com.example.demo.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.module.user.entity.AccountUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 用户表访问。
 * 登录失败次数和社区计数用 SQL 原地更新，避免先读再写时把并发的另一次修改覆盖掉。
 */
public interface AccountUserMapper extends BaseMapper<AccountUser> {

    @Select("SELECT * FROM account_user WHERE login_name = #{loginName} LIMIT 1")
    AccountUser selectByLoginName(@Param("loginName") String loginName);

    @Select("SELECT * FROM account_user WHERE user_id = #{userId} LIMIT 1")
    AccountUser selectByUserId(@Param("userId") String userId);

    @Select("SELECT * FROM account_user WHERE email = #{email} LIMIT 1")
    AccountUser selectByEmail(@Param("email") String email);

    @Select("SELECT * FROM account_user WHERE phone = #{phone} LIMIT 1")
    AccountUser selectByPhone(@Param("phone") String phone);

    @Select("SELECT * FROM account_user WHERE invite_code = #{inviteCode} LIMIT 1")
    AccountUser selectByInviteCode(@Param("inviteCode") String inviteCode);

    /**
     * MySQL 的 SET 子句都按更新前的列值计算，所以 lock_until 判断要写成 login_fail_count + 1。
     */
    @Update("""
            UPDATE account_user
            SET login_fail_count = login_fail_count + 1,
                lock_until = CASE
                    WHEN login_fail_count + 1 >= #{maxFail} THEN #{lockUntil}
                    ELSE lock_until
                END,
                update_time = #{now}
            WHERE user_id = #{userId}
            """)
    int recordLoginFailure(@Param("userId") String userId,
                           @Param("maxFail") int maxFail,
                           @Param("lockUntil") long lockUntil,
                           @Param("now") long now);

    @Update("""
            UPDATE account_user
            SET login_fail_count = 0,
                lock_until = 0,
                update_time = #{now}
            WHERE user_id = #{userId}
            """)
    int clearLoginFailure(@Param("userId") String userId, @Param("now") long now);

    /**
     * 社区模块点赞、关注时调用。GREATEST 保证计数不会被减成负数。
     */
    @Update("""
            UPDATE account_user
            SET fans_count = GREATEST(fans_count + #{fansDelta}, 0),
                follow_count = GREATEST(follow_count + #{followDelta}, 0),
                like_count = GREATEST(like_count + #{likeDelta}, 0),
                reposts_count = GREATEST(reposts_count + #{repostDelta}, 0),
                update_time = #{now}
            WHERE user_id = #{userId}
            """)
    int changeCounts(@Param("userId") String userId,
                     @Param("fansDelta") long fansDelta,
                     @Param("followDelta") long followDelta,
                     @Param("likeDelta") long likeDelta,
                     @Param("repostDelta") long repostDelta,
                     @Param("now") long now);
}
