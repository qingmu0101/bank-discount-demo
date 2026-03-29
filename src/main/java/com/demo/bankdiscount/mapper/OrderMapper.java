package com.demo.bankdiscount.mapper;

import com.demo.bankdiscount.entity.OrderInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("""
        INSERT INTO trade_order
        (order_no, user_id, origin_amount, coupon_id, pay_bank_name, discount_amount, pay_amount, status, pay_time, refund_time, created_at, updated_at)
        VALUES
        (#{orderNo}, #{userId}, #{originAmount}, #{couponId}, #{payBankName}, #{discountAmount}, #{payAmount}, #{status}, #{payTime}, #{refundTime}, #{createdAt}, #{updatedAt})
        """)
    int insert(OrderInfo orderInfo);

    @Select("""
        SELECT
            o.order_no,
            o.user_id,
            o.origin_amount,
            o.coupon_id,
            o.pay_bank_name,
            o.discount_amount,
            o.pay_amount,
            o.status,
            o.pay_time,
            o.refund_time,
            o.created_at,
            o.updated_at,
            c.activity_id,
            a.activity_name,
            a.bank_name
        FROM trade_order o
        LEFT JOIN user_coupon c ON c.id = o.coupon_id
        LEFT JOIN discount_activity a ON a.id = c.activity_id
        WHERE o.order_no = #{orderNo}
        LIMIT 1
        """)
    OrderInfo selectByOrderNo(@Param("orderNo") String orderNo);

    @Select("""
        SELECT
            o.order_no,
            o.user_id,
            o.origin_amount,
            o.coupon_id,
            o.pay_bank_name,
            o.discount_amount,
            o.pay_amount,
            o.status,
            o.pay_time,
            o.refund_time,
            o.created_at,
            o.updated_at,
            c.activity_id,
            a.activity_name,
            a.bank_name
        FROM trade_order o
        LEFT JOIN user_coupon c ON c.id = o.coupon_id
        LEFT JOIN discount_activity a ON a.id = c.activity_id
        ORDER BY o.created_at DESC
        """)
    List<OrderInfo> selectAll();

    @Select("""
        <script>
        SELECT
            o.order_no,
            o.user_id,
            o.origin_amount,
            o.coupon_id,
            o.pay_bank_name,
            o.discount_amount,
            o.pay_amount,
            o.status,
            o.pay_time,
            o.refund_time,
            o.created_at,
            o.updated_at,
            c.activity_id,
            a.activity_name,
            a.bank_name
        FROM trade_order o
        JOIN user_coupon c ON c.id = o.coupon_id
        JOIN discount_activity a ON a.id = c.activity_id
        <where>
            <if test='activityId != null'>
                c.activity_id = #{activityId}
            </if>
            <if test='userId != null and userId != ""'>
                AND o.user_id = #{userId}
            </if>
            <if test='status != null and status != ""'>
                AND o.status = #{status}
            </if>
        </where>
        ORDER BY o.created_at DESC
        </script>
        """)
    List<OrderInfo> selectUseRecords(@Param("activityId") Long activityId,
                                     @Param("userId") String userId,
                                     @Param("status") String status);

    @Update("""
        UPDATE trade_order
        SET coupon_id = #{couponId},
            pay_bank_name = #{payBankName},
            discount_amount = #{discountAmount},
            pay_amount = #{payAmount},
            status = 'PAID',
            pay_time = #{payTime},
            updated_at = #{updatedAt}
        WHERE order_no = #{orderNo}
          AND user_id = #{userId}
          AND status = 'PENDING_PAY'
        """)
    int markPaid(@Param("orderNo") String orderNo,
                 @Param("userId") String userId,
                 @Param("couponId") Long couponId,
                 @Param("payBankName") String payBankName,
                 @Param("discountAmount") BigDecimal discountAmount,
                 @Param("payAmount") BigDecimal payAmount,
                 @Param("payTime") LocalDateTime payTime,
                 @Param("updatedAt") LocalDateTime updatedAt);

    @Update("""
        UPDATE trade_order
        SET status = 'REFUNDED',
            refund_time = #{refundTime},
            updated_at = #{updatedAt}
        WHERE order_no = #{orderNo}
          AND user_id = #{userId}
          AND status = 'PAID'
        """)
    int markRefunded(@Param("orderNo") String orderNo,
                     @Param("userId") String userId,
                     @Param("refundTime") LocalDateTime refundTime,
                     @Param("updatedAt") LocalDateTime updatedAt);

    @Update("""
        UPDATE trade_order
        SET status = 'CANCELED',
            updated_at = #{updatedAt}
        WHERE order_no = #{orderNo}
          AND user_id = #{userId}
          AND status = 'PENDING_PAY'
        """)
    int markCanceled(@Param("orderNo") String orderNo,
                     @Param("userId") String userId,
                     @Param("updatedAt") LocalDateTime updatedAt);
}