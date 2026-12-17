package com.example.demo.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.module.user.entity.AccountSession;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface AccountSessionMapper extends BaseMapper<AccountSession> {

    @Select("SELECT * FROM account_session WHERE refresh_hash = #{refreshHash} LIMIT 1")
    AccountSession selectByRefreshHash(@Param("refreshHash") String refreshHash);

    @Update("UPDATE account_session SET revoked = 1 WHERE user_id = #{userId} AND revoked = 0")
    int revokeActiveByUserId(@Param("userId") String userId);

    /** 继续访问时，把还没过期的会话从现在再延长。已经过期的不复活。 */
    @Update("""
            UPDATE account_session
            SET expires_at = #{expiresAt}, last_access_time = #{now}
            WHERE user_id = #{userId} AND revoked = 0 AND expires_at > #{now}
            """)
    int slideActive(@Param("userId") String userId, @Param("expiresAt") long expiresAt, @Param("now") long now);
}
