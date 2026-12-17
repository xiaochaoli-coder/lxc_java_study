package com.example.demo.user;

import com.example.demo.module.notice.service.NoticeDraft;
import com.example.demo.module.notice.service.NoticePublisher;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mail.CapturingMailSender;
import com.example.demo.module.user.mapper.AccountUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户和消息的主路径。邮件在测试里不真正发出，验证码从捕获器读取。
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "account.mail.enabled=false")
class AccountAuthTest {

    private static final Pattern CODE = Pattern.compile("验证码是 (\\d{6})");

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CapturingMailSender capturingMailSender;
    @Autowired
    private AccountUserMapper accountUserMapper;
    @Autowired
    private NoticePublisher noticePublisher;

    @Test
    void loginAndMe() throws Exception {
        String token = login("user1001", "User@123456");
        mockMvc.perform(get("/account/me").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.userId").value("u_1001"))
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.featuredEntryEnabled").value(false))
                .andExpect(jsonPath("$.data.email").value("user1001@example.com"));
    }

    @Test
    void meRequiresLogin() throws Exception {
        mockMvc.perform(get("/account/me"))
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.msg").value("未登录"))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void registerWithInviteAndRejectsDuplicateName() throws Exception {
        String loginName = "reg" + Math.abs(System.nanoTime() % 1_000_000_000L);
        String email = loginName + "@example.com";
        mockMvc.perform(post("/account/verify-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"channel":"EMAIL","target":"%s","scene":"REGISTER"}
                                """.formatted(email)))
                .andExpect(jsonPath("$.code").value(200));
        Matcher matcher = CODE.matcher(capturingMailSender.lastText(email));
        if (!matcher.find()) {
            throw new AssertionError("没有捕获到验证码");
        }
        mockMvc.perform(post("/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginName":"%s","password":"Pass1234","email":"%s","emailCode":"%s","inviteCode":"INV1001","agreementAccepted":true}
                                """.formatted(loginName, email, matcher.group(1))))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.user.role").value("USER"))
                .andExpect(jsonPath("$.data.user.featuredEntryEnabled").value(false));
        AccountUser created = accountUserMapper.selectByLoginName(loginName);
        org.junit.jupiter.api.Assertions.assertEquals("u_1001", created.getInvitedByUserId());

        mockMvc.perform(post("/account/verify-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"channel":"EMAIL","target":"other.%s","scene":"REGISTER"}
                                """.formatted(email)))
                .andExpect(jsonPath("$.code").value(200));
        String otherEmail = "other." + email;
        Matcher again = CODE.matcher(capturingMailSender.lastText(otherEmail));
        if (!again.find()) {
            throw new AssertionError("没有捕获到第二次验证码");
        }
        mockMvc.perform(post("/account/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loginName":"%s","password":"Pass1234","email":"%s","emailCode":"%s","agreementAccepted":true}
                                """.formatted(loginName, otherEmail, again.group(1))))
                .andExpect(jsonPath("$.code").value(9999))
                .andExpect(jsonPath("$.msg").value("登录名已存在"));
    }

    @Test
    void wrongPasswordUsesSameMessage() throws Exception {
        mockMvc.perform(post("/account/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loginName\":\"user1001\",\"password\":\"badpass1\"}"))
                .andExpect(jsonPath("$.code").value(9999))
                .andExpect(jsonPath("$.msg").value("账号或密码错误"));
    }

    @Test
    void noticeUnreadIsSplitByCategory() throws Exception {
        String token = login("admin", "Admin@123456");
        NoticeDraft interaction = new NoticeDraft();
        interaction.setUserId("u_admin");
        interaction.setCategory("INTERACTION");
        interaction.setEventCode("FOLLOW");
        interaction.setParams(Map.of("name", "示例用户"));
        interaction.setLinkType("USER");
        interaction.setLinkId("u_1001");
        noticePublisher.publish(interaction);

        NoticeDraft trade = new NoticeDraft();
        trade.setUserId("u_admin");
        trade.setCategory("TRADE");
        trade.setEventCode("ORDER_PAID");
        trade.setParams(Map.of("orderNo", "NO1"));
        trade.setLinkType("ORDER");
        trade.setLinkId("1");
        noticePublisher.publish(trade);

        mockMvc.perform(get("/notice/unread-count").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.data.interaction").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.data.trade").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        mockMvc.perform(post("/notice/read-all")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"INTERACTION\"}"))
                .andExpect(jsonPath("$.code").value(200));

        MvcResult after = mockMvc.perform(get("/notice/page")
                        .header("Authorization", "Bearer " + token)
                        .param("category", "TRADE"))
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        org.junit.jupiter.api.Assertions.assertTrue(after.getResponse().getContentAsString().contains("NO1"));
    }

    private String login(String loginName, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/account/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loginName\":\"" + loginName + "\",\"password\":\"" + password + "\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        String body = result.getResponse().getContentAsString();
        int start = body.indexOf("\"accessToken\":\"") + "\"accessToken\":\"".length();
        return body.substring(start, body.indexOf('"', start));
    }
}
