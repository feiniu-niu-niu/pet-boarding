package com.cg.controller;


import com.cg.entity.User;
import com.cg.service.IServiceItemService;
import com.cg.utils.R;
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
@RequestMapping("/service-item")
public class ServiceItemController {

    @Autowired
    private IServiceItemService serviceItemService;

    @ApiOperation(value = "获取特殊需求")
    @PostMapping("/getServiceItem/{storeId}")
    public R getServiceItem(@PathVariable("storeId") Long storeId) {
        return serviceItemService.getServiceItem(storeId);
    }

}
