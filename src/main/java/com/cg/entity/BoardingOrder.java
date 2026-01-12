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
@TableName("boarding_order")
@ApiModel(value="BoardingOrder对象", description="")
public class BoardingOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "订单号")
    @TableId(value = "order_id", type = IdType.INPUT)
    private String orderId;

    @ApiModelProperty(value = "外键，关联宠物主人")
    private Long userId;

    @ApiModelProperty(value = "外键，关联宠物")
    private Long petId;

    @ApiModelProperty(value = "外键，门店id")
    private Integer storeId;

    @ApiModelProperty(value = "外键，笼位id")
    private Integer cageId;

    @ApiModelProperty(value = "开始寄养时间")
    private LocalDateTime startDate;

    @ApiModelProperty(value = "结束寄养时间")
    private LocalDateTime endDate;

    @ApiModelProperty(value = "特定服务")
    private Integer specialNotes;

    @ApiModelProperty(value = "订单状态: 1-待确认, 2-已预约(定金已付), 3-寄养中(已入托), 4-待结算, 5-已完成, 0-已取消")
    private Integer orderStatus;

    @ApiModelProperty(value = "定金金额")
    private BigDecimal depositAmount;

    @ApiModelProperty(value = "定金是否已支付：1-是，0-否")
    private Integer depositPaid;

    @ApiModelProperty(value = "预估订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "最终结算金额")
    private BigDecimal finalAmount;

    @ApiModelProperty(value = " 实际入店时间（入托登记时更新）")
    private LocalDateTime checkinTime;

    @ApiModelProperty(value = "实际离店时间（结算完成时更新）")
    private LocalDateTime checkoutTime;

    @ApiModelProperty(value = "下单时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "过期时间")
    private LocalDateTime expireTime;

}
