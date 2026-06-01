package com.qi.aichatserver.mapper;


import com.qi.aichat.dto.UserLoginDTO;
import com.qi.aichat.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("select * from user where username = #{username}")
    User getByUsername(String username);

    void insert(User user1);

    @Select("select * from user where username = #{username} and password = #{password}")
    User login(String username,String password);
}
