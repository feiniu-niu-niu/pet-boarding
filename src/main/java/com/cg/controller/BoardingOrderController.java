package com.cg.controller;


import com.cg.domain.dto.boardingOrder.BoardingOrderDto;
import com.cg.entity.Pet;
import com.cg.service.IBoardingOrderService;
import com.cg.service.IPetService;
import com.cg.utils.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
@RestController
@RequestMapping("/boarding-order")
@Api(value = "BoardingOrderController",tags = "BoardingOrder Management")
public class BoardingOrderController {
    @Autowired
    private IBoardingOrderService boardingOrderService;
    @ApiOperation(value = "创建支付订单")
    @PostMapping("/addBoardingOrder")
    public R addBoardingOrder(@RequestBody BoardingOrderDto boardingOrderDto) {
        return boardingOrderService.addBoardingOrder(boardingOrderDto);
    }

    @ApiOperation(value = "查询订单状态/剩余时间")
    @GetMapping("/status/{orderId}")
    public R getOrderStatus(@PathVariable("orderId") String orderId) {
        return boardingOrderService.getOrderStatus(orderId);
    }

    @ApiOperation(value = "根据订单状态和用户ID获取订单列表（支付列表）")
    @GetMapping("/boardingOrderList")
    public R getOrderListByStatus(
            @RequestParam("orderStatus") Integer orderStatus,
            @RequestParam("userId") Long userId) {
        return boardingOrderService.getOrderListByStatus(orderStatus, userId);
    }

    @ApiOperation(value = "订单状态待支付->支付定金")
    @PostMapping("/payDeposit/{orderId}")
    public R payDeposit(@PathVariable("orderId") String orderId) {
        return boardingOrderService.payDeposit(orderId);
    }
}
