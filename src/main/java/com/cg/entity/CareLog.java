package com.cg.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
@TableName("care_log")
@ApiModel(value="CareLog对象", description="")
public class CareLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "照料日志id")
    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;

    @ApiModelProperty(value = "外键，关联订单")
    private String orderId;

    @ApiModelProperty(value = "日志日期")
    private LocalDateTime logDate;

    @ApiModelProperty(value = "记录时间点")
    private LocalTime logTime;

    @ApiModelProperty(value = "照料项目")
    private String careItem;

    @ApiModelProperty(value = "详细记录")
    private String details;

    @ApiModelProperty(value = "外键，用户（员工）id")
    private Long operatorId;

    @ApiModelProperty(value = "记录创建时间")
    private LocalDateTime createTime;


}
