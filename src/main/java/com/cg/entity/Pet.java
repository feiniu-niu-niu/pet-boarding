package com.cg.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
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
 * @since 2025-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pet")
@ApiModel(value="Pet对象", description="")
public class Pet implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "宠物唯一id")
    @TableId(value = "pet_id", type = IdType.AUTO)
    private Long petId;

    @ApiModelProperty(value = "外键，关联用户表")
    private Long userId;

    @ApiModelProperty(value = "宠物昵称")
    private String name;

    @ApiModelProperty(value = "宠物类型")
    private String type;

    @ApiModelProperty(value = "品种")
    private String breed;

    @ApiModelProperty(value = "年龄")
    private Integer age;

    @ApiModelProperty(value = "体重")
    private BigDecimal weight;

    @ApiModelProperty(value = "疫苗接种情况（文字描述）")
    private String vaccinationInfo;

    @ApiModelProperty(value = "过往病史")
    private String medicalHistory;

    @ApiModelProperty(value = "特殊习性，如“怕生”")
    private String specialHabits;

    @ApiModelProperty(value = "宠物头像")
    private String avatarUrl;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;


}
