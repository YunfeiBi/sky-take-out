package com.sky.controller.admin;

import com.sky.dto.*;
import com.sky.entity.Orders;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/order")
@Api(tags = "管理端订单接口")
@Slf4j
public class OrderController {
    @Autowired
    private OrderService orderService;

    /**
     * 订单分页条件查询
     * @param ordersPageQueryDTO
     * @return
     */
    @GetMapping("/conditionSearch")
    @ApiOperation("订单分页条件查询")
    public Result<PageResult> showOrders(OrdersPageQueryDTO ordersPageQueryDTO){
        log.info("订单分页条件查询:{}",ordersPageQueryDTO);
        PageResult pageResult = orderService.conditionSearch(ordersPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 统计各个订单状态的数量
     * @return
     */
    @GetMapping("/statistics")
    @ApiOperation("统计各个订单状态的数量")
    public Result<OrderStatisticsVO> countOrderStatistics(){
        log.info("统计各个订单状态的数量...");
        OrderStatisticsVO orderStatisticsVO = orderService.countOrdersByStatus();
        return Result.success(orderStatisticsVO);
    }

    /**
     * 查看订单详情
     * @param id
     * @return
     */
    @GetMapping("/details/{id}")
    @ApiOperation("查看订单详情")
    public Result<OrderVO> showOrderDetail(@PathVariable Long id){
        log.info("查看订单详情....");
        OrderVO orderVO = orderService.showOrder(id);
        return Result.success(orderVO);
    }

    /**
     * 接单
     * @param orders
     * @return
     */
    @PutMapping("/confirm")
    @ApiOperation("接单")
    public Result confirmOrder(@RequestBody OrdersConfirmDTO orders){
        log.info("接单....");
        orderService.confirmOrder(orders);
        return Result.success();
    }

    /**
     * 拒单
     * @param order
     * @return
     */
    @PutMapping("/rejection")
    @ApiOperation("拒单")
    public Result rejectOrder(@RequestBody OrdersRejectionDTO order){
        log.info("拒单....");
        orderService.rejection(order);
        return Result.success();
    }

    /**
     * 派送
     * @param id
     * @return
     */
    @PutMapping("/delivery/{id}")
    @ApiOperation("派送")
    public Result deliveryOrder(@PathVariable Long id){
        log.info("派送....");
        orderService.delivery(id);
        return Result.success();
    }

    /**
     * 取消订单
     * @param order
     * @return
     */
    @PutMapping("/cancel")
    @ApiOperation("取消订单")
    public Result cancelOrder(@RequestBody OrdersCancelDTO order){
        log.info("取消订单....");
        orderService.cancelByAdmin(order);
        return Result.success();
    }

    /**
     * 完成订单
     * @param id
     * @return
     */
    @PutMapping("/complete/{id}")
    @ApiOperation("完成订单")
    public Result completeOrder(@PathVariable Long id){
        log.info("完成订单....");
        orderService.complete(id);
        return Result.success();
    }
}
