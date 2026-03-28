package com.demo.bankdiscount.service;

import com.demo.bankdiscount.entity.UserDiscount;

import java.util.List;

public interface DiscountService {

    Long receiveDiscount(Long activityId, String userId);

    List<UserDiscount> getMyDiscounts(String userId);

    List<UserDiscount> getHistoryDiscounts(String userId, String status);
}
