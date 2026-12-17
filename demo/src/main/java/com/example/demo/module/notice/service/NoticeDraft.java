package com.example.demo.module.notice.service;

import java.util.Map;

/** 其他模块发布通知时传入的内容。消息模块不解释业务，只保存并按类型查询。 */
public class NoticeDraft {

    private String userId;
    private String category;
    private String eventCode;
    private Map<String, Object> params;
    private String linkType;
    private String linkId;
    private String aggregateKey;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getEventCode() { return eventCode; }
    public void setEventCode(String eventCode) { this.eventCode = eventCode; }
    public Map<String, Object> getParams() { return params; }
    public void setParams(Map<String, Object> params) { this.params = params; }
    public String getLinkType() { return linkType; }
    public void setLinkType(String linkType) { this.linkType = linkType; }
    public String getLinkId() { return linkId; }
    public void setLinkId(String linkId) { this.linkId = linkId; }
    public String getAggregateKey() { return aggregateKey; }
    public void setAggregateKey(String aggregateKey) { this.aggregateKey = aggregateKey; }
}
