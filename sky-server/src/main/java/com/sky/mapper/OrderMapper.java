package com.sky.mapper;


import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    /**
     *插入订单数据
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 代替微信支付修改数据库状态
     * @param order
     */
    @Update("update orders set status = #{status}, pay_status = #{payStatus},checkout_time = #{checkoutTime} where number = #{number}")
    void updateStatus(Orders order);

    /**
     * 显示订单详情
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders list(Long id);

    /**
     * 订单分页查询
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据Id查询订单数据
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 统计各个状态订单的数量
     * @param status
     * @return
     */
    Integer countByStatus(Integer status);

    /**
     * 根据订单状态和下单时间查询订单
     * @param status
     * @param orderTime
     * @return
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndTimeLT(Integer status, LocalDateTime orderTime);

    /**
     * 统计某天的销售额
     * @param map
     * @return
     */
    Double getAmountByMap(Map map);

    /**
     * 根据动态条件统计订单数
     * @param map
     * @return
     */
    Integer countOrdersByMap(Map map);

    /**
     * 统计指定时间内的销量top10
     * @param map
     * @return
     */
    List<GoodsSalesDTO> getSalesTop10(Map map);
}
