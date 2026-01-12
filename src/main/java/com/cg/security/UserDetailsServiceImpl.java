package com.cg.security;

import com.cg.entity.User;
import com.cg.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring Security UserDetailsService 实现类
 * 用于从数据库加载用户信息
 * 
 * @author zeng
 * @since 2025-11-24
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 根据用户名查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            System.err.println("用户不存在: " + username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查密码是否为空
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            System.err.println("用户密码为空: " + username);
            throw new UsernameNotFoundException("用户密码未设置: " + username);
        }

        // 根据用户类型设置权限（至少需要一个权限，否则认证可能失败）
        List<String> authorities = new ArrayList<>();
        if (user.getUserType() != null) {
            if (user.getUserType() == 1) {
                authorities.add("ROLE_OWNER"); // 宠物主人
            } else if (user.getUserType() == 2) {
                authorities.add("ROLE_STAFF"); // 门店员工
            }
        }
        
        // 如果没有权限，添加默认权限
        if (authorities.isEmpty()) {
            authorities.add("ROLE_USER");
        }

        System.out.println("加载用户: " + username + ", 权限: " + authorities);

        // 构建 UserDetails 对象
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities.toArray(new String[0]))
                .build();
    }
}

