package com.smartmall.config;

import com.smartmall.order.job.OrderCloseJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Quartz 定时任务配置
 */
@Configuration
public class QuartzConfig {

    /**
     * 超时关单任务：每分钟执行一次
     */
    @Bean
    public JobDetail orderCloseJobDetail() {
        return JobBuilder.newJob(OrderCloseJob.class)
                .withIdentity("orderCloseJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger orderCloseTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(orderCloseJobDetail())
                .withIdentity("orderCloseTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0/1 * * * ?"))
                .build();
    }
}
