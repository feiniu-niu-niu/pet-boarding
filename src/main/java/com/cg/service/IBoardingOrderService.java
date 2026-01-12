package com.cg.service;

import com.cg.domain.dto.boardingOrder.BoardingOrderDto;
import com.cg.entity.BoardingOrder;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cg.utils.R;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
public interface IBoardingOrderService extends IService<BoardingOrder> {

    R addBoardingOrder(BoardingOrderDto boardingOrderDto);

    /**
     * 查询订单状态（含过期时间与剩余秒数）
     * @param orderId 订单号
     * @return R
     */
    R getOrderStatus(String orderId);

    /**
     * 清理过期且未支付定金的订单
     * 删除订单及其关联的订单服务项
     */
    void cleanExpiredUnpaidOrders();

    /**
     * 根据订单状态和用户ID获取订单列表（支付列表）
     * @param orderStatus 订单状态: 1-待确认, 2-已预约(定金已付), 3-寄养中(已入托), 4-待结算, 5-已完成, 0-已取消
     * @param userId 用户ID
     * @return R
     */
    R getOrderListByStatus(Integer orderStatus, Long userId);

    R payDeposit(String orderId);
}
