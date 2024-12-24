package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 统计时间段内的营业额
     * @param begin
     * @param end
     * @return
     */
    public TurnoverReportVO getTrunoverStatictics(LocalDate begin, LocalDate end) {
        //存放日期
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while (!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        String dates = StringUtils.join(dateList, ",");
        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList){
            //查询date内状态为'已完成'的订单金额总计
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            //select sum(amount) from orders where order_time > ? and order_time < ? and status = 5
            Map map = new HashMap();
            map.put("beginTime", beginTime);
            map.put("endTime", endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.getAmountByMap(map);
            turnover = turnover == null ? 0.0 : turnover;
            
            turnoverList.add(turnover);
        }
        String turnovers = StringUtils.join(turnoverList, ",");
        return new TurnoverReportVO(dates,turnovers);
    }

    /**
     * 统计时间段内的用户数据
     * @param begin
     * @param end
     * @return
     */
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        //存放日期
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while (!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        String dates = StringUtils.join(dateList, ",");
        //每一天的用户数量
        //select count(id) from user where create_time < ?
        List<Integer> totalUserList = new ArrayList<>();
        //每一天的新增用户数量
        //select count(id) from user where create_time > ? and create_time < ?
        List<Integer> totalNewUserList = new ArrayList<>();
        for (LocalDate date : dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map map = new HashMap();
            map.put("endTime", endTime);
            Integer userCount = userMapper.CountByMap(map);
            map.put("beginTime", beginTime);
            Integer newUserCount = userMapper.CountByMap(map);

            totalUserList.add(userCount);
            totalNewUserList.add(newUserCount);
        }
        String userStr = StringUtils.join(totalUserList, ",");
        String NewUserStr = StringUtils.join(totalNewUserList, ",");
        return new UserReportVO(dates,userStr,NewUserStr);
    }
}
