package com.cg.service.impl;

import com.cg.entity.Price;
import com.cg.mapper.PriceMapper;
import com.cg.service.IPriceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zeng
 * @since 2025-12-28
 */
@Service
public class PriceServiceImpl extends ServiceImpl<PriceMapper, Price> implements IPriceService {

    @Override
    public List<Map<String, Object>> getPriceListByStoreId(Long storeId) {
        // 根据门店ID查询价格列表
        List<Price> priceList = lambdaQuery()
                .eq(Price::getStoreId, storeId)
                .list();
        
        // 将价格信息转换为Map列表
        List<Map<String, Object>> priceMapList = new ArrayList<>();
        for (Price price : priceList) {
            Map<String, Object> priceMap = new java.util.HashMap<>();
            priceMap.put("priceId", price.getPriceId());
            priceMap.put("petCategory", price.getPetCategory()); // 宠物类型
            priceMap.put("petSize", price.getPetSize()); // 宠物大小
            priceMap.put("pricePerDay", price.getPricePerDay()); // 每日价格
            priceMapList.add(priceMap);
        }
        
        return priceMapList;
    }
}
