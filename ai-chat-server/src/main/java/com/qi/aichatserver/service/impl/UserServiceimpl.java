package com.qi.aichatserver.service.impl;

import com.qi.aichat.dto.UserLoginDTO;
import com.qi.aichat.entity.User;
import com.qi.aichatserver.mapper.UserMapper;
import com.qi.aichatserver.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceimpl implements UserService {
    @Autowired
    public UserMapper userMapper;

    @Override
    public void register(UserLoginDTO userLoginDTO) {
        User user = userMapper.getByUsername(userLoginDTO.getUsername());
        if (user!=null) {
            throw new RuntimeException("用户名已存在");
        } else {
            User user1 = new User();
            user1.setUsername(userLoginDTO.getUsername());
            user1.setPassword(userLoginDTO.getPassword());
            user1.setCreateTime(LocalDateTime.now());
            userMapper.insert(user1);
        }

    }

    @Override
    public User login(UserLoginDTO userLoginDTO) {
        User user = userMapper.login(userLoginDTO.getUsername(),userLoginDTO.getPassword());
        if (user==null) {
            throw new RuntimeException("用户名或密码不正确.");
        }
        return user;
    }
}
