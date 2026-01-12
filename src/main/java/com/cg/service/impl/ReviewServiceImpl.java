package com.cg.service.impl;

import com.cg.entity.Review;
import com.cg.entity.User;
import com.cg.mapper.ReviewMapper;
import com.cg.service.IReviewService;
import com.cg.service.IUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements IReviewService {

    @Autowired
    private IUserService userService;

    @Override
    public List<Map<String, Object>> getReviewsWithUserInfoByStoreId(Integer storeId) {
        // 步骤1：根据storeId查询三条评论信息（根据评级降序）
        LambdaQueryWrapper<Review> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Review::getStoreId, storeId)
                    .orderByDesc(Review::getRating) // 按评级降序排序
                    .last("LIMIT 3"); // 只取前3条
        List<Review> reviews = list(queryWrapper);
        
        // 步骤2：从评论信息中获取用户ID，然后根据用户ID查询用户信息并组装返回
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Review review : reviews) {
            Map<String, Object> reviewMap = new HashMap<>();
            
            // 添加评级
            reviewMap.put("rating", review.getRating());
            
            // 从评论信息中获取用户ID
            Long userId = review.getUserId();
            
            // 根据用户ID查询用户信息
            if (userId != null) {
                User user = userService.getById(userId);
                if (user != null) {
                    // 添加用户名称
                    reviewMap.put("username", user.getUsername());
                    // 添加用户头像
                    reviewMap.put("userAvatarUrl", user.getAvatarUrl());
                } else {
                    reviewMap.put("username", null);
                    reviewMap.put("userAvatarUrl", null);
                }
            } else {
                reviewMap.put("username", null);
                reviewMap.put("userAvatarUrl", null);
            }
            
            resultList.add(reviewMap);
        }
        
        return resultList;
    }
}
