package com.cg.service.impl;

import com.cg.entity.City;
import com.cg.mapper.CityMapper;
import com.cg.service.ICityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 基础表-省市区 服务实现类
 * </p>
 *
 * @author zeng
 * @since 2025-11-30
 */
@Service
public class CityServiceImpl extends ServiceImpl<CityMapper, City> implements ICityService {

    @Override
    public String getCityNameById(String cityId) {
        if (cityId == null || cityId.trim().isEmpty()) {
            return null;
        }
        
        try {
            Long id = Long.parseLong(cityId);
            City city = getById(id);
            if (city != null) {
                return city.getName();
            }
        } catch (NumberFormatException e) {
            // 如果转换失败，可能是名称而不是ID，直接返回原值
            return cityId;
        }
        
        return null;
    }
}
