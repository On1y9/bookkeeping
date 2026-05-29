package com.bookkeeping.mapper;

import com.bookkeeping.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    @Insert("INSERT INTO user(username, password) VALUES(#{username}, #{password})")
    int insert(User user);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Integer id);

    @Update("UPDATE user SET password = #{password} WHERE id = #{id}")
    int updatePassword(User user);

    @Select("SELECT id, username, role FROM user ORDER BY id")
    List<User> findAll();

    @Delete("DELETE FROM user WHERE id = #{id}")
    int delete(Integer id);

    @Update("UPDATE user SET role = IF(role='admin', 'user', 'admin') WHERE id = #{id}")
    int toggleRole(Integer id);
}
