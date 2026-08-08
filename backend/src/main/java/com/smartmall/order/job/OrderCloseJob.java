package com.smartmall.order.job;

import com.smartmall.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

import org.quartz.JobExecutionContext;

/**
 * 超时未支付订单自动关闭任务
 */
@Slf4j
@DisallowConcurrentExecution
public class OrderCloseJob extends QuartzJobBean {

    @Autowired
    private OrderService orderService;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        try {
            int closed = orderService.closeExpiredOrders();
            if (closed > 0) {
                log.info("自动关闭超时订单数量：{}", closed);
            }
        } catch (Exception e) {
            log.error("自动关闭超时订单失败", e);
        }
    }
}
