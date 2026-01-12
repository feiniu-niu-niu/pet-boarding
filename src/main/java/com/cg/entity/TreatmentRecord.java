package com.cg.entity;

import java.math.BigDecimal;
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
@TableName("treatment_record")
@ApiModel(value="TreatmentRecord对象", description="")
public class TreatmentRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "治疗记录id")
    @TableId(value = "treatment_id", type = IdType.AUTO)
    private Long treatmentId;

    @ApiModelProperty(value = "外键，关联审批id")
    private Long approvalId;

    @ApiModelProperty(value = "实际执行的治疗方案")
    private String actualTreatment;

    @ApiModelProperty(value = "药物详情")
    private String medicationsUsed;

    @ApiModelProperty(value = "治疗时间")
    private LocalDateTime treatmentTime;

    @ApiModelProperty(value = "实际治疗费用")
    private BigDecimal actualCost;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;


}
