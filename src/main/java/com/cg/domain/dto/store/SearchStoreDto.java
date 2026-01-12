package com.cg.domain.dto.store;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ClassNome: SearchStoreDto
 * Description:
 *
 * @Author zeng
 * @Create 2025/11/30 30
 */
@Data
public class SearchStoreDto {
    @ApiModelProperty(value = "搜索关键词（可搜索门店名称或地址）")
    private String keyword;
    
    @ApiModelProperty(value = "是否营业：1-是，0-否")
    private Integer isActive;
    
    @ApiModelProperty(value = "经度")
    private BigDecimal longitude;
    
    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude;
}
