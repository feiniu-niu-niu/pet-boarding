package com.cg.service;

import com.cg.entity.ServiceItem;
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
public interface IServiceItemService extends IService<ServiceItem> {

    R getServiceItem(Long storeId);
}
