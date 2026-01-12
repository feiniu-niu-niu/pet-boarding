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
@TableName("payment_record")
@ApiModel(value="PaymentRecord对象", description="")
public class PaymentRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "支付流水号")
    @TableId(value = "payment_id", type = IdType.AUTO)
    private String paymentId;

    @ApiModelProperty(value = "外键，关联订单")
    private String orderId;

    @ApiModelProperty(value = "支付类型: 1-定金, 2-尾款")
    private Integer paymentType;

    @ApiModelProperty(value = "支付金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "支付方式，如：支付宝、微信")
    private String paymentMethod;

    @ApiModelProperty(value = "第三方支付平台交易号")
    private String thirdPartyTradeNo;

    @ApiModelProperty(value = "支付状态: 0-待支付, 1-支付成功, 2-支付失败")
    private Integer paymentStatus;

    @ApiModelProperty(value = "支付成功时间")
    private LocalDateTime payTime;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;


}
