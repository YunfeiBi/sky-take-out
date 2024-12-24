package com.sky.service;

import com.sky.vo.*;

import java.time.LocalDate;

public interface ReportService {


    /**
     * 统计时间段内的营业额
     * @param begin
     * @param end
     * @return
     */
    TurnoverReportVO getTrunoverStatictics(LocalDate begin, LocalDate end);

    /**
     * 统计时间段内的用户数据
     * @param begin
     * @param end
     * @return
     */
    UserReportVO getUserStatistics(LocalDate begin, LocalDate end);

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end);

    /**
     * 菜品销量top10
     * @param begin
     * @param end
     * @return
     */
    SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end);
}
