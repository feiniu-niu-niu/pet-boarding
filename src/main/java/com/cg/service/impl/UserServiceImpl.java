package com.cg.service.impl;

import com.cg.domain.dto.UpdateUserDto;
import com.cg.entity.Pet;
import com.cg.entity.Store;
import com.cg.entity.User;
import com.cg.mapper.UserMapper;
import com.cg.service.IPetService;
import com.cg.service.IStoreService;
import com.cg.service.IUserService;
import com.cg.utils.JwtUtils;
import com.cg.utils.R;
import com.cg.utils.UploadAvatarUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private IStoreService storeService;

    @Autowired
    private IPetService petService;
    @Override
    public R login(String username, String password) {
        try {
            // 先查询用户是否存在
            User user = lambdaQuery().eq(User::getUsername, username).one();
            if (user == null) {
                return R.Failed("用户不存在");
            }

            // 打印调试信息（生产环境可删除）
            System.out.println("尝试登录用户: " + username);
            System.out.println("数据库中的密码格式: " + (user.getPassword() != null ? user.getPassword().substring(0, Math.min(20, user.getPassword().length())) : "null"));

            // 使用 Spring Security 进行认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 生成 JWT token
            String token = jwtUtils.generateToken(username, user.getUserId());

            // 构建返回数据，包含 token 和用户信息
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userId", user.getUserId());
            data.put("username", user.getUsername());
            data.put("userType", user.getUserType());
            data.put("avatarUrl", user.getAvatarUrl());
            return R.Success("登录成功", data);
        } catch (org.springframework.security.core.AuthenticationException e) {
            // Spring Security 认证异常
            e.printStackTrace();
            return R.Failed("用户名或密码错误: " + e.getMessage());
        } catch (Exception e) {
            // 其他异常
            e.printStackTrace();
            return R.Failed("登录失败: " + e.getMessage());
        }
    }

    @Override
    public R register(User user) {
        if (lambdaQuery().eq(User::getUsername, user.getUsername()).one() != null) {
            return R.Failed("用户已存在");
        }
        User user1 = new User();
        user1.setUsername(user.getUsername());
        // 使用 BCrypt 加密密码
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user1.setPassword(encodedPassword);
        user1.setUserType(user.getUserType());
        user1.setCreateTime(LocalDateTime.now());
        user1.setUpdateTime(LocalDateTime.now());
        boolean save = save(user1);
        if (save) {
            return R.Success("注册成功");
        }
        return R.Failed("注册失败，请重试！");
    }

    @Override
    public R getUserDetail(Long userId) {
        User user = lambdaQuery().eq(User::getUserId, userId).one();
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("avatarUrl", user.getAvatarUrl());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("userType", user.getUserType());
        if(user.getUserType() == 1){
            List<Pet> petList = petService.getPetList(userId);
            data.put("petList", petList);
            System.out.println("petlist ===="+petList);
        }
        if (user.getUserType() == 2 && user.getStoreId() != null) {
            Store store = storeService.getById(user.getStoreId());
            data.put("store", store);
        }

        return R.Success("获取用户信息成功", data);
    }

    @Override
    public R updateUser(UpdateUserDto user) {
        User oldUser = lambdaQuery().eq(User::getUserId, user.getUserId()).one();
        if(oldUser == null){
            return R.Failed("用户不存在");
        }
        
        // 验证旧密码（如果提供了旧密码和新密码）
        if(user.getOldPassword() != null && user.getNewPassword() != null && !user.getOldPassword().isEmpty() && !user.getNewPassword().isEmpty()){
            if(!passwordEncoder.matches(user.getOldPassword(), oldUser.getPassword())){
                return R.Failed("旧密码错误");
            }
            // 加密新密码
            oldUser.setPassword(passwordEncoder.encode(user.getNewPassword()));
        }
        
        // 检查用户名是否已被其他用户使用
        if(user.getUsername() != null && !user.getUsername().isEmpty()){
            User existingUser = lambdaQuery().eq(User::getUsername, user.getUsername()).one();
            if(existingUser != null && !existingUser.getUserId().equals(user.getUserId())){
                return R.Failed("用户名已存在");
            }
            oldUser.setUsername(user.getUsername());
        }
        
        // 更新其他字段
        if(user.getPhone() != null) oldUser.setPhone(user.getPhone());
        if(user.getEmail() != null) oldUser.setEmail(user.getEmail());
        
        // 处理头像更新：如果提供了新头像URL，删除旧头像
        if(user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()){
            // 如果新头像URL与旧的不同，删除旧头像
            if(oldUser.getAvatarUrl() != null && !oldUser.getAvatarUrl().isEmpty() 
                    && !oldUser.getAvatarUrl().equals(user.getAvatarUrl())){
                UploadAvatarUtils.deleteFile(oldUser.getAvatarUrl());
            }
            oldUser.setAvatarUrl(user.getAvatarUrl());
        }
        
        oldUser.setUpdateTime(LocalDateTime.now());
        
        if (updateById(oldUser)) {
            return R.Success("更新成功");
        }
        return R.Failed("更新失败");
    }

    @Override
    public R associateStore(Long userId, Long storeId) {
        User user = lambdaQuery().eq(User::getUserId, userId).one();
        if(user.getUserType()!= 2){
            return R.Failed("暂无此权限");
        }
        user.setStoreId(storeId);
        if (updateById(user)) {
            return R.Success("关联成功");
        }
        return R.Failed("关联失败");
    }
}
