package com.cg.mapper;

import com.cg.entity.Review;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 根据门店ID查询评价列表（包含用户信息）
     * @param storeId 门店ID
     * @return 评价列表，包含分数、文字评价、用户名称、用户头像
     */
    List<Map<String, Object>> getReviewsWithUserInfoByStoreId(@Param("storeId") Integer storeId);
}
