package com.demo.bankdiscount.service;

import com.demo.bankdiscount.dto.PayOrderRequest;
import com.demo.bankdiscount.dto.RefundOrderRequest;
import com.demo.bankdiscount.dto.SubmitOrderRequest;
import com.demo.bankdiscount.entity.OrderInfo;

import java.util.List;

public interface OrderService {

    OrderInfo submitOrder(SubmitOrderRequest request, String userId);

    OrderInfo payOrder(String orderNo, PayOrderRequest request, String userId);

    OrderInfo cancelOrder(String orderNo, String userId);

    OrderInfo refundOrder(String orderNo, RefundOrderRequest request, String userId);

    OrderInfo getOrder(String orderNo, String userId);

    List<OrderInfo> listOrders();
}