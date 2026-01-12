package com.cg.service;

import com.cg.entity.Review;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
public interface IReviewService extends IService<Review> {

    /**
     * 根据门店ID查询评价列表（包含用户信息）
     * @param storeId 门店ID
     * @return 评价列表，包含分数、文字评价、用户名称、用户头像
     */
    List<Map<String, Object>> getReviewsWithUserInfoByStoreId(Integer storeId);
}
