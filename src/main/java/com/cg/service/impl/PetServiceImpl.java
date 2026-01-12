package com.cg.service.impl;

import com.cg.entity.Pet;
import com.cg.mapper.PetMapper;
import com.cg.service.IPetService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cg.utils.R;
import com.cg.utils.UploadAvatarUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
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
public class PetServiceImpl extends ServiceImpl<PetMapper, Pet> implements IPetService {

    @Autowired
    private PetMapper petMapper;
    @Override
    public List<Pet> getPetList(Long userId) {
        return lambdaQuery().eq(Pet::getUserId, userId).list();
    }

    @Override
    public R savePet(Pet pet) {
        Pet pet1 = new Pet();
        if (pet.getPetId() == null) {
            // 新增：设置创建时间等
            BeanUtils.copyProperties(pet, pet1);
            pet1.setCreateTime(LocalDateTime.now());
            if (petMapper.insert(pet1)>0){
                return R.Success("新增成功");
            }
        } else {
            // 编辑：检查宠物是否存在
            Pet existingPet = petMapper.selectById(pet.getPetId());
            if (existingPet == null) {
                return R.Failed("宠物不存在");
            }
            
            // 处理头像更新：如果提供了新头像URL，删除旧头像
            if(pet.getAvatarUrl() != null && !pet.getAvatarUrl().isEmpty()){
                // 如果新头像URL与旧的不同，删除旧头像
                if(existingPet.getAvatarUrl() != null && !existingPet.getAvatarUrl().isEmpty() 
                        && !existingPet.getAvatarUrl().equals(pet.getAvatarUrl())){
                    UploadAvatarUtils.deleteFile(existingPet.getAvatarUrl());
                }
            }
            
            BeanUtils.copyProperties(pet, pet1);
            if (petMapper.updateById(pet1)>0){
                return R.Success("编辑成功");
            }
        }
        return R.Failed("操作失败");
    }

    @Override
    public R deletePet(Long petId) {
        if (petMapper.deleteById(petId)>0){
            return R.Success("删除成功");
        }
        return R.Failed("删除失败");
    }
}
