package com.cg.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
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
 * @since 2025-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("abnormal_record")
@ApiModel(value="AbnormalRecord对象", description="")
public class AbnormalRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "记录id")
    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    @ApiModelProperty(value = "外键，关联订单id")
    private String orderId;

    @ApiModelProperty(value = "异常类型")
    private String abnormalType;

    @ApiModelProperty(value = "异常描述")
    private String description;

    @ApiModelProperty(value = "建议的措施")
    private String suggestionAction;

    @ApiModelProperty(value = "员工选择是否需要治疗")
    private Integer isTreatment;

    @ApiModelProperty(value = "是否已通知主人：1-是，0-否（SSE推送后更新）")
    private Integer isNotified;

    @ApiModelProperty(value = "外键，关联员工id")
    private Long operatorId;

    @ApiModelProperty(value = "记录时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "外键，关联门店id")
    private Integer storeId;


}
