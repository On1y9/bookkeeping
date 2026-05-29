package com.bookkeeping.mapper;

import com.bookkeeping.entity.Bill;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BillMapper {

    @Select("<script>" +
            "SELECT * FROM bill WHERE user_id = #{userId}" +
            "<if test='type != null and type != \"\"'> AND type = #{type}</if>" +
            "<if test='category != null and category != \"\"'> AND category = #{category}</if>" +
            "<if test='startDate != null and startDate != \"\"'> AND date &gt;= #{startDate}</if>" +
            "<if test='endDate != null and endDate != \"\"'> AND date &lt;= #{endDate}</if>" +
            " ORDER BY date DESC" +
            " LIMIT #{offset}, #{size}" +
            "</script>")
    List<Bill> findAll(@Param("userId") Integer userId,
                       @Param("type") String type,
                       @Param("category") String category,
                       @Param("startDate") String startDate,
                       @Param("endDate") String endDate,
                       @Param("offset") int offset,
                       @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM bill WHERE user_id = #{userId}" +
            "<if test='type != null and type != \"\"'> AND type = #{type}</if>" +
            "<if test='category != null and category != \"\"'> AND category = #{category}</if>" +
            "<if test='startDate != null and startDate != \"\"'> AND date &gt;= #{startDate}</if>" +
            "<if test='endDate != null and endDate != \"\"'> AND date &lt;= #{endDate}</if>" +
            "</script>")
    int count(@Param("userId") Integer userId,
              @Param("type") String type,
              @Param("category") String category,
              @Param("startDate") String startDate,
              @Param("endDate") String endDate);

    @Insert("INSERT INTO bill(type, category, amount, date, note, user_id) VALUES(#{type}, #{category}, #{amount}, #{date}, #{note}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Bill bill);

    @Update("UPDATE bill SET type=#{type}, category=#{category}, amount=#{amount}, date=#{date}, note=#{note} WHERE id=#{id} AND user_id=#{userId}")
    int update(Bill bill);

    @Delete("DELETE FROM bill WHERE id=#{id} AND user_id=#{userId}")
    int delete(@Param("id") Integer id, @Param("userId") Integer userId);

    @Select("<script>" +
            "SELECT type, SUM(amount) as total FROM bill WHERE user_id = #{userId}" +
            "<if test='startDate != null and startDate != \"\"'> AND date &gt;= #{startDate}</if>" +
            "<if test='endDate != null and endDate != \"\"'> AND date &lt;= #{endDate}</if>" +
            " GROUP BY type" +
            "</script>")
    List<java.util.Map<String, Object>> getTypeSum(@Param("userId") Integer userId,
                                                    @Param("startDate") String startDate,
                                                    @Param("endDate") String endDate);

    @Select("<script>" +
            "SELECT category, SUM(amount) as total FROM bill WHERE user_id = #{userId} AND type='支出'" +
            "<if test='startDate != null and startDate != \"\"'> AND date &gt;= #{startDate}</if>" +
            "<if test='endDate != null and endDate != \"\"'> AND date &lt;= #{endDate}</if>" +
            " GROUP BY category" +
            "</script>")
    List<java.util.Map<String, Object>> getCategoryExpense(@Param("userId") Integer userId,
                                                            @Param("startDate") String startDate,
                                                            @Param("endDate") String endDate);
}
