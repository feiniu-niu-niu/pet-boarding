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
@TableName("treatment_approval")
@ApiModel(value="TreatmentApproval对象", description="")
public class TreatmentApproval implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "审批记录id")
    @TableId(value = "approval_id", type = IdType.AUTO)
    private Long approvalId;

    @ApiModelProperty(value = "外键，关联异常记录")
    private Long recordId;

    @ApiModelProperty(value = "建议的治疗方案")
    private String suggestedTreatment;

    @ApiModelProperty(value = "主人做出审批的时间")
    private LocalDateTime ownerDecisionTime;

    @ApiModelProperty(value = "审批过期时间")
    private LocalDateTime expireTime;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;


}
