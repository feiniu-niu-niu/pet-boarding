package com.cg.service.impl;

import com.cg.domain.dto.store.SearchStoreDto;
import com.cg.entity.Store;
import com.cg.mapper.StoreMapper;
import com.cg.service.ICityService;
import com.cg.service.IPriceService;
import com.cg.service.IReviewService;
import com.cg.service.IStoreService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cg.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements IStoreService {

    @Autowired
    private IReviewService reviewService;

    @Autowired
    private ICityService cityService;

    @Autowired
    private IPriceService priceService;

    @Override
    public Store getStoreByUserId(Long storeId) {
        return lambdaQuery().eq(Store::getStoreId, storeId).one();
    }

    @Override
    public R getStoreList(SearchStoreDto searchStoreDto) {
        // 构建查询条件
        LambdaQueryWrapper<Store> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索：同时匹配门店名称和地址（使用 OR 条件）
        if (searchStoreDto.getKeyword() != null && !searchStoreDto.getKeyword().trim().isEmpty()) {
            String keyword = searchStoreDto.getKeyword().trim();
            queryWrapper.and(wrapper -> 
                wrapper.like(Store::getName, keyword)
                       .or()
                       .like(Store::getFullAddress, keyword)
            );
        }
        
        // 是否营业状态筛选
        if (searchStoreDto.getIsActive() != null) {
            queryWrapper.eq(Store::getIsActive, searchStoreDto.getIsActive());
        }
        
        // 查询门店列表
        List<Store> storeList = list(queryWrapper);
        
        // 转换为返回格式，并计算距离
        List<Map<String, Object>> resultList = new ArrayList<>();

        for (Store store : storeList) {
            Map<String, Object> storeMap = new java.util.HashMap<>();
            storeMap.put("storeId", store.getStoreId());
            storeMap.put("avatarUrl", store.getAvatarUrl()); // 图片
            storeMap.put("name", store.getName()); // 名称
            storeMap.put("businessHours", store.getBusinessHours()); // 营业时间
            storeMap.put("isActive", store.getIsActive()); // 是否在营业
            storeMap.put("fullAddress", store.getFullAddress()); // 详细地址
            storeMap.put("description", store.getDescription());
            
            // 计算距离（如果提供了经纬度）
            if (searchStoreDto.getLongitude() != null && searchStoreDto.getLatitude() != null 
                    && store.getLongitude() != null && store.getLatitude() != null) {
                double distance = calculateDistance(
                    searchStoreDto.getLatitude().doubleValue(),
                    searchStoreDto.getLongitude().doubleValue(),
                    store.getLatitude().doubleValue(),
                    store.getLongitude().doubleValue()
                );
                // 保留两位小数，单位：公里
                BigDecimal distanceKm = BigDecimal.valueOf(distance).setScale(2, RoundingMode.HALF_UP);
                storeMap.put("distance", distanceKm);
            } else {
                storeMap.put("distance", null);
            }
            
            // 根据门店ID查询该门店的评价信息（包含用户信息）
            List<Map<String, Object>> reviewList = reviewService.getReviewsWithUserInfoByStoreId(store.getStoreId().intValue());
            storeMap.put("reviews", reviewList);
            
            resultList.add(storeMap);
        }
        
        // 如果有距离信息，按距离排序
        if (searchStoreDto.getLongitude() != null && searchStoreDto.getLatitude() != null) {
            resultList.sort(Comparator.comparing(map -> {
                Object distance = map.get("distance");
                if (distance == null) {
                    return Double.MAX_VALUE;
                }
                return ((BigDecimal) distance).doubleValue();
            }));
        }
        
        return R.Success("查询成功", resultList);
    }

    @Override
    public R getStoreById(Long storeId) {
        // 查询门店信息
        Store store = getById(storeId);
        if (store == null) {
            return R.Failed("门店不存在");
        }
        
        // 组装返回数据
        Map<String, Object> storeMap = new java.util.HashMap<>();
        storeMap.put("storeId", store.getStoreId());
        storeMap.put("avatarUrl", store.getAvatarUrl()); // 门店图片
        storeMap.put("name", store.getName()); // 门店名称
        storeMap.put("businessHours", store.getBusinessHours()); // 营业时间
        storeMap.put("isActive", store.getIsActive()); // 是否在营业：1-是，0-否
        storeMap.put("description", store.getDescription()); // 描述信息
        storeMap.put("phone", store.getPhone()); // 联系电话
        
        // 位置信息：从store中获取省市区ID，然后根据ID去City表中查询名称
        String provinceName = cityService.getCityNameById(store.getProvince());
        String cityName = cityService.getCityNameById(store.getCity());
        String districtName = cityService.getCityNameById(store.getDistrict());
        
        storeMap.put("province", provinceName); // 省名称
        storeMap.put("city", cityName); // 市名称
        storeMap.put("district", districtName); // 区名称
        
        // 根据门店ID查询价格列表
        List<Map<String, Object>> priceMapList = priceService.getPriceListByStoreId(storeId);
        storeMap.put("prices", priceMapList); // 价格列表
        
        return R.Success("查询成功", storeMap);
    }

    /**
     * 计算两个经纬度之间的距离（使用 Haversine 公式）
     * 
     * @param lat1 第一个点的纬度
     * @param lon1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lon2 第二个点的经度
     * @return 距离（单位：公里）
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6371; // 地球半径（公里）
        
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }
}
