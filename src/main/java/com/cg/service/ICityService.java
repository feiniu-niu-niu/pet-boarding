package com.cg.service;

import com.cg.entity.City;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 基础表-省市区 服务类
 * </p>
 *
 * @author zeng
 * @since 2025-11-30
 */
public interface ICityService extends IService<City> {

    /**
     * 根据省市区ID查询名称
     * @param cityId 省市区ID（字符串形式）
     * @return 省市区名称，如果ID无效则返回原值
     */
    String getCityNameById(String cityId);
}
