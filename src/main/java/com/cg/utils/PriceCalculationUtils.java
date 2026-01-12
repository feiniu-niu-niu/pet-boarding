package com.cg.utils;

import com.cg.entity.Price;
import com.cg.entity.ServiceItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

/**
 * 价格计算工具类
 * 根据前端的价格计算方法实现后端逻辑
 *
 * @author zeng
 * @since 2025-12-30
 */
public class PriceCalculationUtils {

    /**
     * 根据宠物体重判断宠物大小
     * @param weight 宠物体重（kg）
     * @return 宠物大小：'小型' | '中型' | '大型'
     */
    public static String getPetSizeByWeight(BigDecimal weight) {
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            return "小型";
        }
        double weightValue = weight.doubleValue();
        if (weightValue <= 10) {
            return "小型";
        } else if (weightValue <= 25) {
            return "中型";
        } else {
            return "大型";
        }
    }

    /**
     * 匹配价格信息
     * @param prices 价格列表
     * @param petType 宠物类型（如：狗、猫）
     * @param petSize 宠物大小（如：小型、中型、大型）
     * @return 匹配的价格信息，如果找不到则返回 null
     */
    public static Price matchPriceInfo(List<Price> prices, String petType, String petSize) {
        if (prices == null || prices.isEmpty()) {
            return null;
        }

        // 优先匹配：宠物类型 + 宠物大小
        Price matched = prices.stream()
                .filter(price -> petType.equals(price.getPetCategory()) && petSize.equals(price.getPetSize()))
                .findFirst()
                .orElse(null);

        if (matched != null) {
            return matched;
        }

        // 次优匹配：宠物类型 + "任意"大小
        matched = prices.stream()
                .filter(price -> petType.equals(price.getPetCategory()) &&
                        ("任意".equals(price.getPetSize()) || "全部".equals(price.getPetSize()) || price.getPetSize() == null))
                .findFirst()
                .orElse(null);

        if (matched != null) {
            return matched;
        }

        // 再次匹配：只匹配宠物类型（忽略大小）
        matched = prices.stream()
                .filter(price -> petType.equals(price.getPetCategory()))
                .findFirst()
                .orElse(null);

        if (matched != null) {
            return matched;
        }

        // 最后匹配：任意类型 + 匹配大小
        matched = prices.stream()
                .filter(price -> ("任意".equals(price.getPetCategory()) ||
                        "全部".equals(price.getPetCategory()) || price.getPetCategory() == null) &&
                        petSize.equals(price.getPetSize()))
                .findFirst()
                .orElse(null);

        if (matched != null) {
            return matched;
        }

        // 如果都匹配不上，返回第一个价格（作为默认）
        return prices.get(0);
    }

    /**
     * 计算天数（向上取整）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 天数
     */
    public static int calculateDays(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        if (endTime.isBefore(startTime)) {
            return 0;
        }
        // 计算小时差（包含小数），与前端 dayjs.diff(start, 'hour', true) 对齐
        Duration duration = Duration.between(startTime, endTime);
        double hours = duration.toMinutes() / 60.0;
        // 如果不足一天，按一天计算
        int days = (int) Math.ceil(hours / 24.0);
        return days > 0 ? days : 1;
    }

    /**
     * 计算服务项总价
     * @param serviceQuantities 服务项数量映射 { serviceId: quantity }
     * @param serviceList 服务项列表
     * @return 服务项总价
     */
    public static BigDecimal calculateServicePrice(
            java.util.Map<Long, Integer> serviceQuantities,
            List<ServiceItem> serviceList) {
        BigDecimal total = BigDecimal.ZERO;
        if (serviceQuantities == null || serviceQuantities.isEmpty() || serviceList == null) {
            return total;
        }

        for (java.util.Map.Entry<Long, Integer> entry : serviceQuantities.entrySet()) {
            Long serviceId = entry.getKey();
            Integer quantity = entry.getValue();
            if (quantity != null && quantity > 0) {
                ServiceItem service = serviceList.stream()
                        .filter(s -> serviceId.equals(Long.valueOf(s.getServiceId())))
                        .findFirst()
                        .orElse(null);
                if (service != null && service.getPrice() != null) {
                    total = total.add(service.getPrice().multiply(BigDecimal.valueOf(quantity)));
                }
            }
        }
        return total;
    }

    /**
     * 价格计算结果
     */
    public static class PriceCalculationResult {
        private BigDecimal basePrice; // 基础价格（住宿价格）
        private BigDecimal servicePrice; // 服务价格
        private BigDecimal totalPrice; // 总价格
        private int days; // 天数
        private BigDecimal pricePerDay; // 每日价格
        private Price matchedPriceInfo; // 匹配的价格信息

        public BigDecimal getBasePrice() {
            return basePrice;
        }

        public void setBasePrice(BigDecimal basePrice) {
            this.basePrice = basePrice;
        }

        public BigDecimal getServicePrice() {
            return servicePrice;
        }

        public void setServicePrice(BigDecimal servicePrice) {
            this.servicePrice = servicePrice;
        }

        public BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }

        public int getDays() {
            return days;
        }

        public void setDays(int days) {
            this.days = days;
        }

        public BigDecimal getPricePerDay() {
            return pricePerDay;
        }

        public void setPricePerDay(BigDecimal pricePerDay) {
            this.pricePerDay = pricePerDay;
        }

        public Price getMatchedPriceInfo() {
            return matchedPriceInfo;
        }

        public void setMatchedPriceInfo(Price matchedPriceInfo) {
            this.matchedPriceInfo = matchedPriceInfo;
        }
    }

    /**
     * 计算总价格
     * @param prices 门店价格列表
     * @param petType 宠物类型
     * @param petWeight 宠物体重（kg）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param serviceQuantities 服务项数量映射
     * @param serviceList 服务项列表
     * @return 价格计算结果
     */
    public static PriceCalculationResult calculatePrice(
            List<Price> prices,
            String petType,
            BigDecimal petWeight,
            LocalDateTime startTime,
            LocalDateTime endTime,
            java.util.Map<Long, Integer> serviceQuantities,
            List<ServiceItem> serviceList) {

        PriceCalculationResult result = new PriceCalculationResult();
        result.setBasePrice(BigDecimal.ZERO);
        result.setServicePrice(BigDecimal.ZERO);
        result.setTotalPrice(BigDecimal.ZERO);
        result.setDays(0);
        result.setPricePerDay(BigDecimal.ZERO);

        // 计算天数
        if (startTime != null && endTime != null) {
            result.setDays(calculateDays(startTime, endTime));
        }

        // 匹配价格信息
        if (petType != null && petWeight != null && prices != null && !prices.isEmpty()) {
            String petSize = getPetSizeByWeight(petWeight);
            Price matchedPriceInfo = matchPriceInfo(prices, petType, petSize);
            result.setMatchedPriceInfo(matchedPriceInfo);

            if (matchedPriceInfo != null && matchedPriceInfo.getPricePerDay() != null) {
                result.setPricePerDay(matchedPriceInfo.getPricePerDay());
                result.setBasePrice(matchedPriceInfo.getPricePerDay()
                        .multiply(BigDecimal.valueOf(result.getDays()))
                        .setScale(2, RoundingMode.HALF_UP));
            }
        }

        // 计算服务价格
        if (serviceList != null && !serviceList.isEmpty()) {
            result.setServicePrice(calculateServicePrice(serviceQuantities, serviceList)
                    .setScale(2, RoundingMode.HALF_UP));
        }

        // 计算总价格
        result.setTotalPrice(result.getBasePrice().add(result.getServicePrice())
                .setScale(2, RoundingMode.HALF_UP));

        return result;
    }

    /**
     * 计算定金金额（总价的20%）
     * @param totalPrice 总价
     * @return 定金金额
     */
    public static BigDecimal calculateDeposit(BigDecimal totalPrice) {
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return totalPrice.multiply(new BigDecimal("0.20"))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
