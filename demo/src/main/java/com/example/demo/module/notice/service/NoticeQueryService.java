package com.example.demo.module.notice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.notice.entity.SiteNotice;
import com.example.demo.module.notice.mapper.SiteNoticeMapper;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mapper.AccountUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NoticeQueryService {

    private final SiteNoticeMapper siteNoticeMapper;
    private final AccountUserMapper accountUserMapper;
    private final ObjectMapper objectMapper;

    public NoticeQueryService(SiteNoticeMapper siteNoticeMapper,
                              AccountUserMapper accountUserMapper,
                              ObjectMapper objectMapper) {
        this.siteNoticeMapper = siteNoticeMapper;
        this.accountUserMapper = accountUserMapper;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> unreadCount(String userId) {
        int interaction = 0;
        int buff = 0;
        int trade = 0;
        for (Map<String, Object> row : siteNoticeMapper.countUnread(userId)) {
            String category = String.valueOf(row.get("category"));
            int total = ((Number) row.get("total")).intValue();
            if ("INTERACTION".equals(category)) {
                interaction = total;
            } else if ("BUFF".equals(category)) {
                buff = total;
            } else if ("TRADE".equals(category)) {
                trade = total;
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("interaction", interaction);
        result.put("buff", buff);
        result.put("trade", trade);
        result.put("total", interaction + buff + trade);
        return result;
    }

    public Map<String, Object> page(String userId, String category, String cursor, int size) {
        requireCategory(category);
        int limit = size <= 0 ? 20 : Math.min(size, 50);
        LambdaQueryWrapper<SiteNotice> query = new LambdaQueryWrapper<SiteNotice>()
                .eq(SiteNotice::getUserId, userId)
                .eq(SiteNotice::getCategory, category)
                .orderByDesc(SiteNotice::getUpdateTime)
                .orderByDesc(SiteNotice::getId)
                .last("LIMIT " + (limit + 1));
        if (cursor != null && !cursor.isBlank()) {
            String[] parts = cursor.split("_", 2);
            if (parts.length != 2) {
                throw new BizException(ResultCode.BIZ, "通知类型无效");
            }
            long updateTime = Long.parseLong(parts[0]);
            long id = Long.parseLong(parts[1]);
            query.and(wrapper -> wrapper.lt(SiteNotice::getUpdateTime, updateTime)
                    .or(one -> one.eq(SiteNotice::getUpdateTime, updateTime).lt(SiteNotice::getId, id)));
        }
        List<SiteNotice> rows = siteNoticeMapper.selectList(query);
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        boolean english = english(userId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (SiteNotice row : rows) {
            list.add(toItem(row, english));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        if (!hasMore || rows.isEmpty()) {
            result.put("nextCursor", null);
        } else {
            SiteNotice last = rows.get(rows.size() - 1);
            result.put("nextCursor", last.getUpdateTime() + "_" + last.getId());
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void read(String userId, long id) {
        SiteNotice row = siteNoticeMapper.selectById(id);
        if (row == null || !userId.equals(row.getUserId())) {
            throw new BizException(ResultCode.BIZ, "通知不存在");
        }
        if (row.getReadFlag() != null && row.getReadFlag() == 1) {
            return;
        }
        row.setReadFlag(1);
        row.setReadTime(System.currentTimeMillis());
        siteNoticeMapper.updateById(row);
    }

    @Transactional(rollbackFor = Exception.class)
    public void readAll(String userId, String category) {
        requireCategory(category);
        siteNoticeMapper.readAll(userId, category, System.currentTimeMillis());
    }

    private void requireCategory(String category) {
        if (!NoticePublisher.CATEGORIES.contains(category)) {
            throw new BizException(ResultCode.BIZ, "通知类型无效");
        }
    }

    private boolean english(String userId) {
        AccountUser user = accountUserMapper.selectByUserId(userId);
        return user != null && "en".equals(user.getLocale());
    }

    private Map<String, Object> toItem(SiteNotice row, boolean english) {
        Map<String, Object> params = readParams(row.getParamsJson());
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", String.valueOf(row.getId()));
        item.put("category", row.getCategory());
        item.put("eventCode", row.getEventCode());
        item.put("summary", NoticeTemplateRenderer.render(row.getEventCode(), params, english));
        item.put("linkType", row.getLinkType());
        item.put("linkId", row.getLinkId());
        item.put("read", row.getReadFlag() != null && row.getReadFlag() == 1);
        item.put("time", row.getUpdateTime());
        return item;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> readParams(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (JacksonException exception) {
            return Map.of();
        }
    }
}
