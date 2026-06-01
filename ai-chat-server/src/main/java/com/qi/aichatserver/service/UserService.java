package com.qi.aichatserver.service;


import com.qi.aichat.dto.UserLoginDTO;
import com.qi.aichat.entity.User;

public interface UserService {
    void register(UserLoginDTO userLoginDTO);

    User login(UserLoginDTO userLoginDTO);
}
