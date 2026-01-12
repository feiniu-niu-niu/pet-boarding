package com.cg.schedule;

import com.cg.service.IBoardingOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单清理定时任务
 * 每30秒执行一次，清理过期且未支付定金的订单
 *
 * @author zeng
 * @since 2025-12-30
 */
@Component
public class OrderCleanupSchedule {

    @Autowired
    private IBoardingOrderService boardingOrderService;

    /**
     * 定时清理过期且未支付定金的订单
     * 每30秒执行一次（与前端SSE轮询频率一致）
     * cron表达式：0/30 * * * * ? 表示每30秒执行一次
     */
    @Scheduled(cron = "0/30 * * * * ?")
    public void cleanExpiredOrders() {
        boardingOrderService.cleanExpiredUnpaidOrders();
    }
}

