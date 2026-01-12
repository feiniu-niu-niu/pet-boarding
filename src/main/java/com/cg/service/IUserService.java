package com.cg.service;

import com.cg.domain.dto.UpdateUserDto;
import com.cg.entity.User;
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
public interface IUserService extends IService<User> {
    
    R login(String username, String password);

    R register(User user);

    R getUserDetail(Long userId);

    R updateUser(UpdateUserDto updateUserDto);

    R associateStore(Long userId, Long storeId);
}
