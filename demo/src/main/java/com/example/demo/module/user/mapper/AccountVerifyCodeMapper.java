package com.example.demo.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.module.user.entity.AccountVerifyCode;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface AccountVerifyCodeMapper extends BaseMapper<AccountVerifyCode> {

    @Select("""
            SELECT * FROM account_verify_code
            WHERE channel = #{channel} AND target = #{target} AND scene = #{scene} AND used = 0
            ORDER BY create_time DESC LIMIT 1
            """)
    AccountVerifyCode selectLatestUnused(@Param("channel") String channel,
                                         @Param("target") String target,
                                         @Param("scene") String scene);

    @Update("""
            UPDATE account_verify_code SET used = 1
            WHERE channel = #{channel} AND target = #{target} AND scene = #{scene} AND used = 0
            """)
    int invalidateUnused(@Param("channel") String channel,
                         @Param("target") String target,
                         @Param("scene") String scene);
}
