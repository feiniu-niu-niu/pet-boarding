package com.cg.controller;


import com.cg.domain.dto.store.SearchStoreDto;
import com.cg.service.IStoreService;
import com.cg.service.IUserService;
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
@RequestMapping("/store")
@Api(value = "StoreController",tags = "store Management")
public class StoreController {

    @Autowired
    private IStoreService storeService;
    @ApiOperation(value = "获取门店列表")
    @PostMapping("/getStoreList")
    public R getStoreList(@RequestBody SearchStoreDto searchStoreDto) {
        return storeService.getStoreList(searchStoreDto);
    }

    @ApiOperation(value = "获取门店详情")
    @PostMapping("/getStoreById/{storeId}")
    public R getStoreById(@PathVariable(name = "storeId") Long storeId) {
        return storeService.getStoreById(storeId);
    }
}
