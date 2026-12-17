package com.example.demo.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.module.user.entity.AccountPermission;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AccountPermissionMapper extends BaseMapper<AccountPermission> {

    @Select("SELECT permission_code FROM account_permission WHERE user_id = #{userId}")
    List<String> selectCodes(@Param("userId") String userId);
}
