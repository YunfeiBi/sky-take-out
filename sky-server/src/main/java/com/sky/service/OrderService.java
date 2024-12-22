package com.sky.service;

import com.sky.dto.*;
import com.sky.entity.Orders;
import com.sky.result.PageResult;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

public interface OrderService {

    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 订单支付
     * @param ordersPaymentDTO
     * @return
     */
    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception;

    /**
     * 支付成功，修改订单状态
     * @param outTradeNo
     */
    void paySuccess(String outTradeNo);

    /**
     * 显示订单列表详情
     * @param id
     * @return
     */
    OrderVO showOrder(Long id);

    /**
     * 历史订单分页查询
     * @param page
     * @param pageSize
     * @param status
     * @return
     */
    PageResult pageQueryForUser(int page, int pageSize, Integer status);

    /**
     * 取消订单
     * @param id
     */
    void cancelOrder(Long id);

    /**
     *
     * @param id
     */
    void repetition(Long id);

    /**
     * 管理端订单条件查询
     * @param ordersPageQueryDTO
     * @return
     */
    PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 统计各个订单状态的数量
     * @return
     */
    OrderStatisticsVO countOrdersByStatus();

    /**
     * 接单
     * @param orders
     */
    void confirmOrder(OrdersConfirmDTO orders);

    /**
     * 拒单
     * @param order
     */
    void rejection(OrdersRejectionDTO order);

    /**
     * 派送
     * @param id
     */
    void delivery(Long id);

    /**
     * 取消订单
     * @param order
     */
    void cancelByAdmin(OrdersCancelDTO order);

    /**
     * 完成订单
     * @param id
     */
    void complete(Long id);

    /**
     * 客户催单
     * @param id
     */
    void reminder(Long id);
}
