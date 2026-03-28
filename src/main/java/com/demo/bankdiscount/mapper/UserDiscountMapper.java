package com.demo.bankdiscount.mapper;

import com.demo.bankdiscount.entity.UserDiscount;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserDiscountMapper {

    @Insert("""
        INSERT INTO user_coupon
        (user_id, activity_id, status, received_at, expire_time, created_at, updated_at)
        VALUES
        (#{userId}, #{activityId}, #{status}, #{receivedAt}, #{expireTime}, #{createdAt}, #{updatedAt})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "couponId")
    int insert(UserDiscount userDiscount);

    @Select("""
        SELECT COUNT(1)
        FROM user_coupon
        WHERE user_id = #{userId}
          AND activity_id = #{activityId}
        """)
    int countByUserIdAndActivityId(@Param("userId") String userId, @Param("activityId") Long activityId);

    @Select("""
        SELECT
            c.id AS coupon_id,
            c.user_id,
            c.activity_id,
            a.activity_name,
            a.bank_name,
            a.discount_amount,
            a.threshold_amount,
            c.status,
            c.received_at,
            c.expire_time,
            c.created_at,
            c.updated_at
        FROM user_coupon c
        JOIN discount_activity a ON a.id = c.activity_id
        WHERE c.id = #{couponId}
          AND c.user_id = #{userId}
        LIMIT 1
        """)
    UserDiscount selectDetailByCouponIdAndUserId(@Param("couponId") Long couponId, @Param("userId") String userId);

    @Select("""
        SELECT
            c.id AS coupon_id,
            c.user_id,
            c.activity_id,
            a.activity_name,
            a.bank_name,
            a.discount_amount,
            a.threshold_amount,
            c.status,
            c.received_at,
            c.expire_time,
            c.created_at,
            c.updated_at
        FROM user_coupon c
        JOIN discount_activity a ON a.id = c.activity_id
        WHERE c.user_id = #{userId}
          AND c.status = 'UNUSED'
        ORDER BY c.received_at DESC
        """)
    List<UserDiscount> selectMyCoupons(@Param("userId") String userId);

    @Select("""
        <script>
        SELECT
            c.id AS coupon_id,
            c.user_id,
            c.activity_id,
            a.activity_name,
            a.bank_name,
            a.discount_amount,
            a.threshold_amount,
            c.status,
            c.received_at,
            c.expire_time,
            c.created_at,
            c.updated_at
        FROM user_coupon c
        JOIN discount_activity a ON a.id = c.activity_id
        WHERE c.user_id = #{userId}
          AND c.status IN ('USED', 'EXPIRED')
          <if test='status != null and status != ""'>
            AND c.status = #{status}
          </if>
        ORDER BY c.updated_at DESC
        </script>
        """)
    List<UserDiscount> selectHistoryCoupons(@Param("userId") String userId, @Param("status") String status);

    @Select("""
        <script>
        SELECT
            c.id AS coupon_id,
            c.user_id,
            c.activity_id,
            a.activity_name,
            a.bank_name,
            a.discount_amount,
            a.threshold_amount,
            c.status,
            c.received_at,
            c.expire_time,
            c.created_at,
            c.updated_at
        FROM user_coupon c
        JOIN discount_activity a ON a.id = c.activity_id
        <where>
            <if test='activityId != null'>
                c.activity_id = #{activityId}
            </if>
            <if test='userId != null and userId != ""'>
                AND c.user_id = #{userId}
            </if>
        </where>
        ORDER BY c.received_at DESC
        </script>
        """)
    List<UserDiscount> selectReceiveRecords(@Param("activityId") Long activityId, @Param("userId") String userId);

    @Update("""
        UPDATE user_coupon
        SET status = 'EXPIRED',
            updated_at = #{updatedAt}
        WHERE user_id = #{userId}
          AND status = 'UNUSED'
          AND expire_time < #{now}
        """)
    int expireCoupons(@Param("userId") String userId, @Param("now") LocalDateTime now, @Param("updatedAt") LocalDateTime updatedAt);

    @Update("""
        UPDATE user_coupon
        SET status = #{targetStatus},
            updated_at = #{updatedAt}
        WHERE id = #{couponId}
          AND user_id = #{userId}
          AND status = #{sourceStatus}
        """)
    int updateStatus(@Param("couponId") Long couponId,
                     @Param("userId") String userId,
                     @Param("sourceStatus") String sourceStatus,
                     @Param("targetStatus") String targetStatus,
                     @Param("updatedAt") LocalDateTime updatedAt);
}
