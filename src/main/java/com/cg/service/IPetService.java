package com.cg.service;

import com.cg.entity.Pet;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cg.utils.R;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
public interface IPetService extends IService<Pet> {
    /**
     * 获取动物列表，用于宠物主任简介展示
     */
    List< Pet> getPetList(Long userId);

    R savePet(Pet pet);

    R deletePet(Long petId);
}
