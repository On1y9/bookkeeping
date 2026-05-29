package com.bookkeeping.mapper;

import com.bookkeeping.entity.Budget;
import org.apache.ibatis.annotations.*;

@Mapper
public interface BudgetMapper {

    @Select("SELECT * FROM budget WHERE user_id = #{userId} AND month = #{month}")
    Budget findByUserAndMonth(@Param("userId") Integer userId, @Param("month") String month);

    @Insert("INSERT INTO budget(user_id, month, amount) VALUES(#{userId}, #{month}, #{amount}) " +
            "ON DUPLICATE KEY UPDATE amount = #{amount}")
    int save(Budget budget);
}
