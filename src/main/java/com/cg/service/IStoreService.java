package com.cg.service;

import com.cg.domain.dto.store.SearchStoreDto;
import com.cg.entity.Store;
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
public interface IStoreService extends IService<Store> {

    /**
     * 根据门店ID查询门店信息 用于门店员工详情展示
     * @param storeId
     * @return
     */
    Store getStoreByUserId(Long storeId);

    R getStoreList(SearchStoreDto searchStoreDto);

    R getStoreById(Long storeId);
}
