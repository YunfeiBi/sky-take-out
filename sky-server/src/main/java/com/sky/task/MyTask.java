package com.sky.task;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hpsf.Date;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;



/**
 * 自定义定时任务类
 */
@Slf4j
@Component
public class MyTask {

    //@Scheduled(cron = "0/5 * * * * *")
    private void executeTask(){
        log.info("MyTask executing...",new Date());
    }
}
