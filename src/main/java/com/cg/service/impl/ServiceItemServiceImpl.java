package com.cg.service.impl;

import com.cg.entity.ServiceItem;
import com.cg.mapper.ServiceItemMapper;
import com.cg.service.IServiceItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cg.utils.R;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
@Service
public class ServiceItemServiceImpl extends ServiceImpl<ServiceItemMapper, ServiceItem> implements IServiceItemService {

    @Override
    public R getServiceItem(Long storeId) {
        // 根据门店ID查询服务项目列表，且isAvailable为1
        List<ServiceItem> serviceItemList = lambdaQuery()
                .eq(ServiceItem::getStoreId, storeId.intValue())
                .eq(ServiceItem::getIsAvailable, 1)
                .list();
        
        return R.Success("查询成功", serviceItemList);
    }
}
