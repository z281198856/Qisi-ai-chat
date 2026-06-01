package com.qi.aichatserver.controller;


import com.qi.aichat.dto.UserLoginDTO;
import com.qi.aichat.entity.User;
import com.qi.aichat.vo.UserLoginVO;
import com.qi.aichatcommon.result.Result;
import com.qi.aichatcommon.utils.JwtUtils;
import com.qi.aichatserver.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@Slf4j
public class UserController {

    @Autowired
    public UserService userService;

    @PostMapping("/register")
    public Result register(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户注册");
        userService.register(userLoginDTO);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户登录");
        User user = userService.login(userLoginDTO);
        Map<String,Object> claims =new HashMap<>();
        claims.put("userId",user.getId());
        claims.put("username",user.getUsername());
        String token = JwtUtils.createToken(claims);
        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .token(token)
                .username(user.getUsername())
                .build();
        return Result.success(userLoginVO);
    }

}
