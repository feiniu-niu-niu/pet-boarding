package com.cg.service.impl;

import com.cg.domain.dto.boardingOrder.BoardingOrderDto;
import com.cg.entity.BoardingOrder;
import com.cg.entity.OrderService;
import com.cg.entity.Pet;
import com.cg.entity.Price;
import com.cg.entity.ServiceItem;
import com.cg.entity.Store;
import com.cg.mapper.BoardingOrderMapper;
import com.cg.service.IBoardingOrderService;
import com.cg.service.IOrderServiceService;
import com.cg.service.IPetService;
import com.cg.service.IPriceService;
import com.cg.service.IServiceItemService;
import com.cg.service.IStoreService;
import com.cg.utils.PriceCalculationUtils;
import com.cg.utils.R;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
@Service
public class BoardingOrderServiceImpl extends ServiceImpl<BoardingOrderMapper, BoardingOrder> implements IBoardingOrderService {

    /**
     * 订单超时时间（单位：秒）
     * 前端可以每 30 秒通过 SSE 或轮询检查一次状态
     */
    private static final long ORDER_EXPIRE_SECONDS = 15 * 60; // 15 分钟，可根据需要调整

    @Autowired
    private IPetService petService;

    @Autowired
    private IPriceService priceService;

    @Autowired
    private IServiceItemService serviceItemService;

    @Autowired
    private IOrderServiceService orderServiceService;

    @Autowired
    private IStoreService storeService;

    /**
     * 生成唯一订单号
     * 格式：BO + 时间戳(yyyyMMddHHmmss) + 随机字符串(6位)
     */
    private String generateOrderId() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        String orderId = "BO" + timestamp + randomStr;
        
        // 确保订单号唯一，如果已存在则重新生成
        int retryCount = 0;
        while (lambdaQuery().eq(BoardingOrder::getOrderId, orderId).count() > 0 && retryCount < 10) {
            randomStr = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            orderId = "BO" + timestamp + randomStr;
            retryCount++;
        }
        
        return orderId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R addBoardingOrder(BoardingOrderDto boardingOrderDto) {
        try {
            // 1. 参数校验
            if (boardingOrderDto.getPetId() == null) {
                return R.Failed("宠物ID不能为空");
            }
            if (boardingOrderDto.getStoreId() == null) {
                return R.Failed("门店ID不能为空");
            }
            if (boardingOrderDto.getStartDate() == null || boardingOrderDto.getEndDate() == null) {
                return R.Failed("开始时间和结束时间不能为空");
            }
            if (boardingOrderDto.getStartDate().isAfter(boardingOrderDto.getEndDate())) {
                return R.Failed("开始时间不能晚于结束时间");
            }

            // 2. 查询宠物信息
            Pet pet = petService.getById(boardingOrderDto.getPetId());
            if (pet == null) {
                return R.Failed("宠物不存在");
            }
            String petType = pet.getType();
            BigDecimal petWeight = pet.getWeight();

            // 3. 查询门店价格列表
            List<Price> prices = priceService.lambdaQuery()
                    .eq(Price::getStoreId, boardingOrderDto.getStoreId())
                    .list();

            // 4. 查询门店服务列表
            List<ServiceItem> serviceList = serviceItemService.lambdaQuery()
                    .eq(ServiceItem::getStoreId, boardingOrderDto.getStoreId().intValue())
                    .eq(ServiceItem::getIsAvailable, 1)
                    .list();

            // 5. 计算价格（使用 serviceQuantities 这个 Map 作为服务项数量映射）
            PriceCalculationUtils.PriceCalculationResult priceResult = PriceCalculationUtils.calculatePrice(
                    prices,
                    petType,
                    petWeight,
                    boardingOrderDto.getStartDate(),
                    boardingOrderDto.getEndDate(),
                    boardingOrderDto.getServiceQuantities(),
                    serviceList
            );

            // 6. 计算定金（总价的20%）
            BigDecimal depositAmount = PriceCalculationUtils.calculateDeposit(priceResult.getTotalPrice());

            // 7. 生成订单号
            String orderId = generateOrderId();

            // 8. 创建订单对象
            BoardingOrder order = new BoardingOrder();
            order.setOrderId(orderId);
            order.setUserId(boardingOrderDto.getUserId());
            order.setPetId(boardingOrderDto.getPetId());
            order.setStoreId(boardingOrderDto.getStoreId().intValue());
            if (boardingOrderDto.getCageId() != null) {
                order.setCageId(boardingOrderDto.getCageId().intValue());
            }
            order.setStartDate(boardingOrderDto.getStartDate());
            order.setEndDate(boardingOrderDto.getEndDate());
            // 目前没有额外的文字型特殊需求，先存空字符串
//            order.setSpecialNotes("");
            order.setOrderStatus(1); // 1-待确认
            order.setDepositAmount(depositAmount);
            order.setDepositPaid(0); // 0-未支付
            order.setTotalAmount(priceResult.getTotalPrice());
            // 下单时间与过期时间
            LocalDateTime now = LocalDateTime.now();
            order.setCreateTime(now);
            LocalDateTime expireTime = now.plusSeconds(ORDER_EXPIRE_SECONDS);
            order.setExpireTime(expireTime);

            // 9. 保存订单
            if (!save(order)) {
                return R.Failed("订单创建失败");
            }

            // 10. 保存订单服务项（使用 serviceQuantities 这个 Map）
            if (boardingOrderDto.getServiceQuantities() != null && !boardingOrderDto.getServiceQuantities().isEmpty()) {
                for (Map.Entry<Long, Integer> entry : boardingOrderDto.getServiceQuantities().entrySet()) {
                    Long serviceId = entry.getKey();
                    Integer quantity = entry.getValue();
                    if (quantity != null && quantity > 0) {
                        OrderService orderService = new OrderService();
                        orderService.setOrderId(orderId);
                        orderService.setServiceId(serviceId.intValue());
                        orderService.setQuantity(quantity);
                        orderServiceService.save(orderService);
                    }
                }
            }

            // 11. 返回给前端需要展示的关键信息：订单ID、总价、定金、状态、过期时间等
            Map<String, Object> result = new HashMap<>();
            result.put("orderId", orderId);
            result.put("totalPrice", order.getTotalAmount());
            result.put("depositAmount", order.getDepositAmount());
            result.put("orderStatus", order.getOrderStatus());
            result.put("deposit_paid", order.getDepositPaid());
            result.put("create_time", order.getCreateTime());
            result.put("expire_time", expireTime);
            // 剩余秒数，前端方便做倒计时/sse 判断
            long remainSeconds = java.time.Duration.between(LocalDateTime.now(), expireTime).getSeconds();
            result.put("expire_seconds", Math.max(remainSeconds, 0));
            return R.Success("订单创建成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.Failed("订单创建失败：" + e.getMessage());
        }
    }

    @Override
    public R getOrderStatus(String orderId) {
        if (!StringUtils.hasText(orderId)) {
            return R.Failed("订单号不能为空");
        }
        BoardingOrder order = getById(orderId);
        if (order == null) {
            return R.Failed("订单不存在");
        }

        LocalDateTime createTime = order.getCreateTime();
        LocalDateTime expireTime = order.getExpireTime();
        long remainSeconds = 0;
        boolean expired = false;

        if (expireTime == null && createTime != null) {
            // 兼容老数据：如果之前没有写入过期时间，则用创建时间 + 超时时间计算
            expireTime = createTime.plusSeconds(ORDER_EXPIRE_SECONDS);
        }

        if (expireTime != null) {
            remainSeconds = java.time.Duration.between(LocalDateTime.now(), expireTime).getSeconds();
            if (remainSeconds <= 0) {
                expired = true;
                remainSeconds = 0;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getOrderId());
        result.put("orderStatus", order.getOrderStatus());
        result.put("deposit_paid", order.getDepositPaid());
        result.put("totalPrice", order.getTotalAmount());
        result.put("depositAmount", order.getDepositAmount());
        result.put("create_time", order.getCreateTime());
        result.put("expire_time", expireTime);
        result.put("expire_seconds", remainSeconds);
        result.put("expired", expired);

        return R.Success("查询成功", result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cleanExpiredUnpaidOrders() {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            // 查询所有过期且未支付定金的订单
            // 条件：expireTime <= 当前时间 且 depositPaid = 0 且 orderStatus = 1（待确认）
            List<BoardingOrder> expiredOrders = lambdaQuery()
                    .le(BoardingOrder::getExpireTime, now)
                    .eq(BoardingOrder::getDepositPaid, 0)
                    .eq(BoardingOrder::getOrderStatus, 1) // 1-待确认
                    .list();
            
            if (expiredOrders == null || expiredOrders.isEmpty()) {
                return;
            }
            
            // 遍历将过期订单状态更新为0（已取消）
            for (BoardingOrder order : expiredOrders) {
                String orderId = order.getOrderId();
                
                // 更新订单状态为0（已取消）
                lambdaUpdate()
                        .eq(BoardingOrder::getOrderId, orderId)
                        .set(BoardingOrder::getOrderStatus, 0) // 0-已取消
                        .update();
            }
            
            System.out.println("清理过期未支付订单完成，共取消 " + expiredOrders.size() + " 条订单");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("清理过期未支付订单失败：" + e.getMessage());
        }
    }

    @Override
    public R getOrderListByStatus(Integer orderStatus, Long userId) {
        try {
            // 参数校验
            if (orderStatus == null) {
                return R.Failed("订单状态不能为空");
            }
            if (userId == null) {
                return R.Failed("用户ID不能为空");
            }
            
            // 验证订单状态是否有效（0-5）
            if (orderStatus < 0 || orderStatus > 5) {
                return R.Failed("订单状态无效，有效范围：0-5");
            }
            
            // 根据订单状态和用户ID查询订单列表
            List<BoardingOrder> orderList = lambdaQuery()
                    .eq(BoardingOrder::getOrderStatus, orderStatus)
                    .eq(BoardingOrder::getUserId, userId)
                    .orderByDesc(BoardingOrder::getCreateTime) // 按创建时间倒序
                    .list();
            
            if (orderList == null || orderList.isEmpty()) {
                return R.Success("查询成功，暂无数据", new java.util.ArrayList<>());
            }
            
            // 构建返回结果列表，包含订单信息和支付相关信息
            List<Map<String, Object>> resultList = new java.util.ArrayList<>();
            for (BoardingOrder order : orderList) {
                Map<String, Object> orderMap = new HashMap<>();
                orderMap.put("orderId", order.getOrderId());
                orderMap.put("userId", order.getUserId());
                orderMap.put("petId", order.getPetId());
                // 根据storeId查询门店名称
                if (order.getStoreId() != null) {
                    Store store = storeService.getById(order.getStoreId().longValue());
                    if (store != null) {
                        orderMap.put("storeName", store.getName());
                    } else {
                        orderMap.put("storeName", null);
                    }
                } else {
                    orderMap.put("storeName", null);
                }
                orderMap.put("cageId", order.getCageId());
                orderMap.put("startDate", order.getStartDate());
                orderMap.put("endDate", order.getEndDate());
                orderMap.put("orderStatus", order.getOrderStatus());
                orderMap.put("depositAmount", order.getDepositAmount());
                orderMap.put("depositPaid", order.getDepositPaid());
                orderMap.put("totalAmount", order.getTotalAmount());
                orderMap.put("finalAmount", order.getFinalAmount());
                orderMap.put("createTime", order.getCreateTime());
                orderMap.put("expireTime", order.getExpireTime());
                orderMap.put("checkinTime", order.getCheckinTime());
                orderMap.put("checkoutTime", order.getCheckoutTime());
                
                // 根据petId查询宠物信息
                if (order.getPetId() != null) {
                    Pet pet = petService.getById(order.getPetId());
                    if (pet != null) {
                        Map<String, Object> petInfo = new HashMap<>();
                        petInfo.put("petId", pet.getPetId());
                        petInfo.put("name", pet.getName());
                        petInfo.put("type", pet.getType());
                        petInfo.put("breed", pet.getBreed());
                        petInfo.put("age", pet.getAge());
                        petInfo.put("weight", pet.getWeight());
                        petInfo.put("vaccinationInfo", pet.getVaccinationInfo());
                        petInfo.put("medicalHistory", pet.getMedicalHistory());
                        petInfo.put("specialHabits", pet.getSpecialHabits());
                        petInfo.put("avatarUrl", pet.getAvatarUrl());
                        petInfo.put("createTime", pet.getCreateTime());
                        orderMap.put("petInfo", petInfo);
                    }
                }
                
                // 计算是否过期（如果订单状态为待确认）
                if (order.getOrderStatus() == 1 && order.getExpireTime() != null) {
                    LocalDateTime now = LocalDateTime.now();
                    boolean expired = now.isAfter(order.getExpireTime());
                    long remainSeconds = java.time.Duration.between(now, order.getExpireTime()).getSeconds();
                    orderMap.put("expired", expired);
                    orderMap.put("expireSeconds", Math.max(remainSeconds, 0));
                }
                
                resultList.add(orderMap);
            }
            
            return R.Success("查询成功", resultList);
        } catch (Exception e) {
            e.printStackTrace();
            return R.Failed("查询失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R payDeposit(String orderId) {
        try {
            // 参数校验
            if (!StringUtils.hasText(orderId)) {
                return R.Failed("订单号不能为空");
            }
            
            // 根据订单ID查询订单
            BoardingOrder order = getById(orderId);
            if (order == null) {
                return R.Failed("订单不存在");
            }
            
            // 业务校验：订单状态必须是待确认（1），且定金未支付（0）
            if (order.getOrderStatus() == null || order.getOrderStatus() != 1) {
                return R.Failed("订单状态不正确，无法支付定金");
            }
            if (order.getDepositPaid() != null && order.getDepositPaid() == 1) {
                return R.Failed("定金已支付，无需重复支付");
            }
            
            // 更新订单状态为2（已预约-定金已付），定金支付状态为1（已支付）
            boolean updated = lambdaUpdate()
                    .eq(BoardingOrder::getOrderId, orderId)
                    .set(BoardingOrder::getOrderStatus, 2) // 2-已预约(定金已付)
                    .set(BoardingOrder::getDepositPaid, 1) // 1-已支付
                    .update();
            
            if (!updated) {
                return R.Failed("支付定金失败，请重试");
            }
            
            return R.Success("支付定金成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.Failed("支付定金失败：" + e.getMessage());
        }
    }
}
