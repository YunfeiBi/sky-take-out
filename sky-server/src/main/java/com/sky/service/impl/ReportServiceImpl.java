package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceService  workspaceService;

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

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        //存放日期的列表
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while (!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        String dates = StringUtils.join(dateList, ",");
        //订单数列表
        List<Integer> orderCountList = new ArrayList<>();
        //有效订单数列表
        List<Integer> validOrderCountList = new ArrayList<>();
        //订单总数
        Integer totalOrderCount;
        //有效订单数
        Integer validOrderCount;
        for (LocalDate date : dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            //查询每天订单总数
            //select count(id) from orders where order_time < ? and order_time > ?
            //查询每天有效订单总数
            //select count(id) from orders where order_time < ? and order_time > ? and status = ?

            Map map = new HashMap();
            map.put("beginTime", beginTime);
            map.put("endTime", endTime);
            Integer Count = orderMapper.countOrdersByMap(map);
            map.put("status", Orders.COMPLETED);
            Integer validCount = orderMapper.countOrdersByMap(map);

            orderCountList.add(Count);
            validOrderCountList.add(validCount);
        }
        //可以不查数据库,直接累加列表数据
//        totalOrderCount = orderMapper.countByStatus(null);
//        validOrderCount = orderMapper.countByStatus(Orders.COMPLETED);
        totalOrderCount = orderCountList.stream().reduce(Integer::sum).get();
        validOrderCount = validOrderCountList.stream().reduce(Integer::sum).get();

        String orderCountListStr = StringUtils.join(orderCountList, ",");
        String validOrderCountListStr = StringUtils.join(validOrderCountList, ",");
        //订单完成率
        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0){
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }

        return new OrderReportVO(dates,orderCountListStr,validOrderCountListStr
                ,totalOrderCount,validOrderCount,orderCompletionRate);
    }

    /**
     * 菜品销量top10
     * @param begin
     * @param end
     * @return
     */
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {

        //查询菜品销量top10
        // select od.name sum(od.number) number from order_detail od ,orders o where od.order_id = o.id and o.status=5
        // and o.order_time > ? and o.order_time < ? group by od.name order by number desc limit 0,10
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        Map map = new HashMap();
        map.put("beginTime", beginTime);
        map.put("endTime", endTime);

        List<GoodsSalesDTO> top10List = orderMapper.getSalesTop10(map);
        List<String> names = top10List.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        List<Integer> numbers = top10List.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());

        return new SalesTop10ReportVO(StringUtils.join(names,","),StringUtils.join(numbers,","));
    }

    /**
     * 导出运营数据报表
     * @param response
     */
    public void exportBussinessData(HttpServletResponse response) {
        //1.查询数据库获得数据---近三十天
        LocalDate dateBegin = LocalDate.now().minusDays(30);
        LocalDate dateEnd = LocalDate.now().minusDays(1);

        BusinessDataVO businessData = workspaceService.getBusinessData(LocalDateTime.of(dateBegin, LocalTime.MIN), LocalDateTime.of(dateEnd, LocalTime.MAX));
        //2.通过POI写入到文件
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("templete/运营数据报表模板.xlsx");
        try {
            //基于模板创建文件
            XSSFWorkbook excel = new XSSFWorkbook(in);
            //获取sheet
            XSSFSheet sheet = excel.getSheetAt(0);
            //填充时间数据
            sheet.getRow(1).getCell(1).setCellValue("时间:" + dateBegin + "-" + dateEnd);
            //填充概览数据
            sheet.getRow(3).getCell(2).setCellValue(businessData.getTurnover());
            sheet.getRow(3).getCell(4).setCellValue(businessData.getOrderCompletionRate());
            sheet.getRow(3).getCell(6).setCellValue(businessData.getNewUsers());
            sheet.getRow(4).getCell(2).setCellValue(businessData.getValidOrderCount());
            sheet.getRow(4).getCell(4).setCellValue(businessData.getUnitPrice());
            //填充明细数据
            for (int i = 0; i < 30; i++) {
                LocalDate date = dateBegin.plusDays(i);
                BusinessDataVO oneData = workspaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
                XSSFRow row = sheet.getRow(i + 7);
                row.getCell(1).setCellValue(date);
                row.getCell(2).setCellValue(oneData.getTurnover());
                row.getCell(3).setCellValue(oneData.getValidOrderCount());
                row.getCell(4).setCellValue(oneData.getOrderCompletionRate());
                row.getCell(5).setCellValue(oneData.getUnitPrice());
                row.getCell(6).setCellValue(oneData.getNewUsers());
            }

            //3.通过输出流将Excel文件下载到客户端浏览器
            ServletOutputStream out = response.getOutputStream();
            excel.write(out);
            //关闭资源
            in.close();
            excel.close();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }


}
