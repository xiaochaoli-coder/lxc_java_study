package com.example.demo.module.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.module.notice.entity.SiteNotice;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface SiteNoticeMapper extends BaseMapper<SiteNotice> {

    @Insert("""
            INSERT INTO site_notice (
              id, user_id, category, event_code, params_json, link_type, link_id,
              aggregate_key, read_flag, create_time, update_time, read_time
            ) VALUES (
              #{id}, #{userId}, #{category}, #{eventCode}, #{paramsJson}, #{linkType}, #{linkId},
              #{aggregateKey}, 0, #{now}, #{now}, 0
            ) AS incoming
            ON DUPLICATE KEY UPDATE
              event_code = incoming.event_code,
              params_json = incoming.params_json,
              link_type = incoming.link_type,
              link_id = incoming.link_id,
              read_flag = 0,
              update_time = incoming.update_time,
              read_time = 0
            """)
    int merge(@Param("id") long id,
              @Param("userId") String userId,
              @Param("category") String category,
              @Param("eventCode") String eventCode,
              @Param("paramsJson") String paramsJson,
              @Param("linkType") String linkType,
              @Param("linkId") String linkId,
              @Param("aggregateKey") String aggregateKey,
              @Param("now") long now);

    @Select("""
            SELECT category, COUNT(*) AS total FROM site_notice
            WHERE user_id = #{userId} AND read_flag = 0
            GROUP BY category
            """)
    java.util.List<java.util.Map<String, Object>> countUnread(@Param("userId") String userId);

    @Update("""
            UPDATE site_notice SET read_flag = 1, read_time = #{now}
            WHERE user_id = #{userId} AND category = #{category} AND read_flag = 0
            """)
    int readAll(@Param("userId") String userId, @Param("category") String category, @Param("now") long now);
}
