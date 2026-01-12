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
@TableName("cage")
@ApiModel(value="Cage对象", description="")
public class Cage implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "笼位id")
    @TableId(value = "cage_id", type = IdType.AUTO)
    private Long cageId;

    @ApiModelProperty(value = "外键，关联store表")
    private Long storeId;

    @ApiModelProperty(value = "笼位编号")
    private String cageNumber;

    @ApiModelProperty(value = "笼位类型，如：小型犬笼，猫柜")
    private String type;

    @ApiModelProperty(value = "每日寄养费用")
    private BigDecimal pricePerDay;

    @ApiModelProperty(value = "状态：1-空闲，2-已占用")
    private Integer status;

    @ApiModelProperty(value = "描述")
    private String desciption;

    private String cageSize;


}
