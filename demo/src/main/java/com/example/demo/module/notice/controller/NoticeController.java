package com.example.demo.module.notice.controller;

import com.example.demo.common.api.R;
import com.example.demo.common.auth.CurrentUserHolder;
import com.example.demo.common.auth.RequireLogin;
import com.example.demo.module.notice.service.NoticeQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 前台只按类型查询和标记已读。产生通知的模块不提供自己的列表接口。 */
@RestController
@RequestMapping("/notice")
@RequireLogin
public class NoticeController {

    private final NoticeQueryService noticeQueryService;

    public NoticeController(NoticeQueryService noticeQueryService) {
        this.noticeQueryService = noticeQueryService;
    }

    @GetMapping("/unread-count")
    public R<Map<String, Object>> unreadCount() {
        return R.ok(noticeQueryService.unreadCount(CurrentUserHolder.get().getUserId()));
    }

    @GetMapping("/page")
    public R<Map<String, Object>> page(@RequestParam String category,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(defaultValue = "20") int size) {
        return R.ok(noticeQueryService.page(CurrentUserHolder.get().getUserId(), category, cursor, size));
    }

    @PostMapping("/read")
    public R<Void> read(@RequestBody ReadBody body) {
        noticeQueryService.read(CurrentUserHolder.get().getUserId(), Long.parseLong(body.id));
        return R.ok();
    }

    @PostMapping("/read-all")
    public R<Void> readAll(@RequestBody ReadAllBody body) {
        noticeQueryService.readAll(CurrentUserHolder.get().getUserId(), body.category);
        return R.ok();
    }

    public static class ReadBody {
        public String id;
    }

    public static class ReadAllBody {
        public String category;
    }
}
