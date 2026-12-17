package com.example.demo.module.notice.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.notice.entity.SiteNotice;
import com.example.demo.module.notice.mapper.SiteNoticeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Set;

/** 社区、Buff、商城写入通知的唯一入口。调用方应放在自己的业务事务里。 */
@Service
public class NoticePublisher {

    public static final Set<String> CATEGORIES = Set.of("INTERACTION", "BUFF", "TRADE");

    private final SiteNoticeMapper siteNoticeMapper;
    private final ObjectMapper objectMapper;

    public NoticePublisher(SiteNoticeMapper siteNoticeMapper, ObjectMapper objectMapper) {
        this.siteNoticeMapper = siteNoticeMapper;
        this.objectMapper = objectMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public void publish(NoticeDraft draft) {
        validate(draft, false);
        long now = System.currentTimeMillis();
        SiteNotice row = toRow(draft, now);
        siteNoticeMapper.insert(row);
    }

    @Transactional(rollbackFor = Exception.class)
    public void merge(NoticeDraft draft) {
        validate(draft, true);
        siteNoticeMapper.merge(
                IdWorker.getId(),
                draft.getUserId(),
                draft.getCategory(),
                draft.getEventCode(),
                toJson(draft.getParams()),
                draft.getLinkType(),
                draft.getLinkId() == null ? "" : draft.getLinkId(),
                draft.getAggregateKey(),
                System.currentTimeMillis());
    }

    private void validate(NoticeDraft draft, boolean merge) {
        if (draft == null || draft.getUserId() == null || !CATEGORIES.contains(draft.getCategory())) {
            throw new BizException(ResultCode.BIZ, "通知类型无效");
        }
        NoticeTemplateRenderer.requireKnown(draft.getEventCode());
        if (draft.getLinkType() == null || draft.getLinkType().isBlank()) {
            throw new BizException(ResultCode.BIZ, "通知类型无效");
        }
        boolean hasKey = draft.getAggregateKey() != null && !draft.getAggregateKey().isBlank();
        if (merge && !hasKey) {
            throw new BizException(ResultCode.BIZ, "通知类型无效");
        }
        if (!merge && hasKey) {
            throw new BizException(ResultCode.BIZ, "通知类型无效");
        }
    }

    private SiteNotice toRow(NoticeDraft draft, long now) {
        SiteNotice row = new SiteNotice();
        row.setId(IdWorker.getId());
        row.setUserId(draft.getUserId());
        row.setCategory(draft.getCategory());
        row.setEventCode(draft.getEventCode());
        row.setParamsJson(toJson(draft.getParams()));
        row.setLinkType(draft.getLinkType());
        row.setLinkId(draft.getLinkId() == null ? "" : draft.getLinkId());
        row.setAggregateKey(null);
        row.setReadFlag(0);
        row.setCreateTime(now);
        row.setUpdateTime(now);
        row.setReadTime(0L);
        return row;
    }

    private String toJson(Map<String, Object> params) {
        try {
            return objectMapper.writeValueAsString(params == null ? Map.of() : params);
        } catch (JacksonException exception) {
            throw new BizException(ResultCode.BIZ, "通知类型无效");
        }
    }
}
