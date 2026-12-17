package com.example.demo.module.notice.service;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;

import java.util.Map;
import java.util.Set;

/** 按事件码和语言拼摘要。昵称、原因等参数原样填入，不翻译。 */
public final class NoticeTemplateRenderer {

    public static final Set<String> EVENTS = Set.of(
            "COMMENT", "REPLY", "MENTION", "LIKE", "TIP", "REPOST", "FOLLOW",
            "POST_APPROVED", "POST_REJECTED", "POST_OFFLINE", "POST_FEATURED",
            "GAME_ACCEPTED", "GAME_REJECTED", "REPORT_RESULT", "ANSWER_ACCEPTED",
            "BUFF_ADJUST", "BUFF_EXPIRE_SOON", "BUFF_EXPIRED", "BUFF_FROZEN", "BUFF_UNFROZEN",
            "ORDER_PAID", "ORDER_CLOSED", "ORDER_SHIPPED", "ORDER_AUTO_CONFIRM_SOON",
            "ORDER_FINISHED", "REFUND_DONE", "AFTER_SALE_REJECTED");

    private NoticeTemplateRenderer() {
    }

    public static void requireKnown(String eventCode) {
        if (!EVENTS.contains(eventCode)) {
            throw new BizException(ResultCode.BIZ, "通知类型无效");
        }
    }

    public static String render(String eventCode, Map<String, Object> params, boolean english) {
        requireKnown(eventCode);
        String name = text(params, "name");
        String names = text(params, "names");
        String excerpt = text(params, "excerpt");
        String reason = text(params, "reason");
        String amount = text(params, "amount");
        String extra = text(params, "extraCount");
        String orderNo = text(params, "orderNo");
        String carrier = text(params, "carrier");
        String trackingNo = text(params, "trackingNo");
        String expireDate = text(params, "expireDate");
        String result = text(params, "result");
        if (english) {
            return switch (eventCode) {
                case "COMMENT" -> name + " commented on your post: " + excerpt;
                case "REPLY" -> name + " replied to your comment: " + excerpt;
                case "MENTION" -> name + " mentioned you";
                case "LIKE" -> names + (extra.isEmpty() || "0".equals(extra) ? " liked your post" : " and " + extra + " others liked your post");
                case "TIP" -> name + " tipped your post " + amount + " Buff";
                case "REPOST" -> names + " reposted your post";
                case "FOLLOW" -> name + " followed you";
                case "POST_APPROVED" -> "Your post was approved";
                case "POST_REJECTED" -> "Your post was rejected: " + reason;
                case "POST_OFFLINE" -> "Your post was taken down: " + reason;
                case "POST_FEATURED" -> "Your post was featured";
                case "GAME_ACCEPTED" -> "Your game request was accepted";
                case "GAME_REJECTED" -> "Your game request was rejected: " + reason;
                case "REPORT_RESULT" -> "Report result: " + result;
                case "ANSWER_ACCEPTED" -> "Your answer was accepted";
                case "BUFF_ADJUST" -> "Buff adjusted by " + amount + ": " + reason;
                case "BUFF_EXPIRE_SOON" -> amount + " Buff will expire on " + expireDate;
                case "BUFF_EXPIRED" -> amount + " Buff expired";
                case "BUFF_FROZEN" -> "Buff account frozen: " + reason;
                case "BUFF_UNFROZEN" -> "Buff account unfrozen";
                case "ORDER_PAID" -> "Payment received for order " + orderNo;
                case "ORDER_CLOSED" -> "Order " + orderNo + " was closed";
                case "ORDER_SHIPPED" -> "Order " + orderNo + " shipped via " + carrier + " " + trackingNo;
                case "ORDER_AUTO_CONFIRM_SOON" -> "Order " + orderNo + " will be confirmed in 3 days";
                case "ORDER_FINISHED" -> "Order " + orderNo + " is complete";
                case "REFUND_DONE" -> "Refund completed for order " + orderNo;
                case "AFTER_SALE_REJECTED" -> "After-sale rejected: " + reason;
                default -> eventCode;
            };
        }
        return switch (eventCode) {
            case "COMMENT" -> name + " 评论了你的帖子：" + excerpt;
            case "REPLY" -> name + " 回复了你的评论：" + excerpt;
            case "MENTION" -> name + " 提到了你";
            case "LIKE" -> names + (extra.isEmpty() || "0".equals(extra) ? " 赞了你的帖子" : " 和其他 " + extra + " 人赞了你的帖子");
            case "TIP" -> name + " 打赏了你的帖子 " + amount + " Buff";
            case "REPOST" -> names + " 转发了你的帖子";
            case "FOLLOW" -> name + " 关注了你";
            case "POST_APPROVED" -> "你的帖子已通过审核";
            case "POST_REJECTED" -> "你的帖子未通过审核：" + reason;
            case "POST_OFFLINE" -> "你的帖子已下架：" + reason;
            case "POST_FEATURED" -> "你的帖子被设为精选";
            case "GAME_ACCEPTED" -> "游戏收录申请已通过";
            case "GAME_REJECTED" -> "游戏收录申请被驳回：" + reason;
            case "REPORT_RESULT" -> "举报处理结果：" + result;
            case "ANSWER_ACCEPTED" -> "你的回答被采纳";
            case "BUFF_ADJUST" -> "Buff 调整 " + amount + "：" + reason;
            case "BUFF_EXPIRE_SOON" -> amount + " Buff 将于 " + expireDate + " 过期";
            case "BUFF_EXPIRED" -> amount + " Buff 已到期清零";
            case "BUFF_FROZEN" -> "Buff 账户已冻结：" + reason;
            case "BUFF_UNFROZEN" -> "Buff 账户已解除冻结";
            case "ORDER_PAID" -> "订单 " + orderNo + " 支付成功";
            case "ORDER_CLOSED" -> "订单 " + orderNo + " 已关闭";
            case "ORDER_SHIPPED" -> "订单 " + orderNo + " 已发货，" + carrier + " " + trackingNo;
            case "ORDER_AUTO_CONFIRM_SOON" -> "订单 " + orderNo + " 还有 3 天将自动确认收货";
            case "ORDER_FINISHED" -> "订单 " + orderNo + " 已确认收货";
            case "REFUND_DONE" -> "订单 " + orderNo + " 退款完成";
            case "AFTER_SALE_REJECTED" -> "售后被驳回：" + reason;
            default -> eventCode;
        };
    }

    private static String text(Map<String, Object> params, String key) {
        if (params == null || params.get(key) == null) {
            return "";
        }
        return String.valueOf(params.get(key));
    }
}
