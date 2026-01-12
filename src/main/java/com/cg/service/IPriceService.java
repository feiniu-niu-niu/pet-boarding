package com.cg.service;

import com.cg.entity.Price;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zeng
 * @since 2025-12-28
 */
public interface IPriceService extends IService<Price> {

    /**
     * 根据门店ID查询价格列表并转换为Map格式
     * @param storeId 门店ID
     * @return 价格信息列表
     */
    List<Map<String, Object>> getPriceListByStoreId(Long storeId);
}
