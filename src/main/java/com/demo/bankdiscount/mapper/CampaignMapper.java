package com.demo.bankdiscount.mapper;

import com.demo.bankdiscount.entity.BankDiscountCampaign;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CampaignMapper {

    @Insert("""
        INSERT INTO discount_activity
        (activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at)
        VALUES
        (#{activityName}, #{bankName}, #{discountAmount}, #{thresholdAmount}, #{totalStock}, #{remainStock}, #{perUserLimit}, #{startTime}, #{endTime}, #{status}, #{createdAt}, #{updatedAt})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BankDiscountCampaign campaign);

    @Select("""
        <script>
        SELECT id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at
        FROM discount_activity
        <where>
            <if test='status != null and status != ""'>
                status = #{status}
            </if>
            <if test='activityName != null and activityName != ""'>
                AND activity_name LIKE CONCAT('%', #{activityName}, '%')
            </if>
        </where>
        ORDER BY id DESC
        </script>
        """)
    List<BankDiscountCampaign> selectAll(@Param("status") String status, @Param("activityName") String activityName);

    @Select("""
        SELECT id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at
        FROM discount_activity
        WHERE status = 'ENABLED'
          AND start_time <= #{now}
          AND end_time >= #{now}
          AND remain_stock > 0
        ORDER BY id DESC
        """)
    List<BankDiscountCampaign> selectAvailableList(@Param("now") LocalDateTime now);

    @Select("""
        SELECT id, activity_name, bank_name, discount_amount, threshold_amount, total_stock, remain_stock, per_user_limit, start_time, end_time, status, created_at, updated_at
        FROM discount_activity
        WHERE id = #{id}
        LIMIT 1
        """)
    BankDiscountCampaign selectById(@Param("id") Long id);

    @Update("""
        UPDATE discount_activity
        SET remain_stock = remain_stock - 1,
            updated_at = #{updatedAt}
        WHERE id = #{id}
          AND remain_stock > 0
        """)
    int deductStock(@Param("id") Long id, @Param("updatedAt") LocalDateTime updatedAt);

    @Update("""
        UPDATE discount_activity
        SET status = #{status},
            updated_at = #{updatedAt}
        WHERE id = #{id}
        """)
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("updatedAt") LocalDateTime updatedAt);
}
