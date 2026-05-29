package com.bookkeeping.mapper;

import com.bookkeeping.entity.Reminder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReminderMapper {

    @Select("SELECT * FROM reminder WHERE user_id = #{userId} ORDER BY remind_date ASC")
    List<Reminder> findByUserId(Integer userId);

    @Select("SELECT * FROM reminder WHERE user_id = #{userId} AND done = 0 AND remind_date >= CURDATE() ORDER BY remind_date ASC LIMIT 5")
    List<Reminder> findUpcoming(Integer userId);

    @Insert("INSERT INTO reminder(user_id, title, content, remind_date) VALUES(#{userId}, #{title}, #{content}, #{remindDate})")
    int insert(Reminder reminder);

    @Update("UPDATE reminder SET title=#{title}, content=#{content}, remind_date=#{remindDate} WHERE id=#{id}")
    int update(Reminder reminder);

    @Update("UPDATE reminder SET done = #{done} WHERE id = #{id}")
    int toggleDone(@Param("id") Integer id, @Param("done") Integer done);

    @Delete("DELETE FROM reminder WHERE id = #{id}")
    int delete(Integer id);
}
