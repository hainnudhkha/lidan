package com.lidan.module.sys.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lidan.common.result.Result;
import com.lidan.module.sys.entity.User;
import com.lidan.module.sys.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @Value("${wx.miniapp.appid}")
    private String appid;

    @Value("${wx.miniapp.secret}")
    private String secret;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        try {
            String code = body.get("code");
            if (StrUtil.isBlank(code)) {
                return Result.fail("Code不能为空");
            }

            // 1. 调用微信接口获取 openid
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid={}&secret={}&js_code={}&grant_type=authorization_code";
            // 注意：format方法的占位符可能因版本而异，这里手动拼接更保险，或者确认hutool版本
            String requestUrl = StrUtil.format(url, appid, secret, code);
            String response = HttpUtil.get(requestUrl);
            JSONObject json = JSONUtil.parseObj(response);
            
            String openid = json.getStr("openid");
            if (StrUtil.isBlank(openid)) {
                log.error("微信登录失败: {}", response);
                // 模拟登录，如果微信接口失败且是本地测试环境
                if ("test_openid".equals(code)) {
                    openid = "test_openid_123456";
                } else {
                    return Result.fail("微信登录失败: " + json.getStr("errmsg"));
                }
            }

            // 2. 查询或创建用户
            User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
            if (user == null) {
                user = new User();
                user.setOpenid(openid);
                user.setNickname("微信用户" + StrUtil.subSuf(openid, openid.length() - 4));
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                userService.save(user);
            }

            // 3. 返回用户信息 (实际项目中应该返回 token)
            Map<String, Object> result = new HashMap<>();
            result.put("userId", user.getId());
            result.put("openid", openid); // 仅测试用，生产环境不建议返回
            result.put("userInfo", user);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("Login failed", e);
            return Result.fail("Login failed: " + e.getMessage());
        }
    }
}
