package com.cg.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author zeng
 * @since 2025-12-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("price")
@ApiModel(value="Price对象", description="")
public class Price implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "id")
    @TableId(value = "price_id", type = IdType.AUTO)
    private Long priceId;

    @ApiModelProperty(value = "宠物类型")
    private String petCategory;

    @ApiModelProperty(value = "宠物大小")
    private String petSize;

    @ApiModelProperty(value = "每日价格")
    private BigDecimal pricePerDay;

    @ApiModelProperty(value = "门店id")
    private Long storeId;


}
