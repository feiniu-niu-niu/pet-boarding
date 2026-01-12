package com.cg.domain.dto.boardingOrder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * ClassNome: BoardingOrderDto
 * Description:
 *
 * @Author zeng
 * @Create 2025/12/30 30
 */
@Data
public class BoardingOrderDto {
    @ApiModelProperty(value = "宠物主人")
    private Long userId;
    @ApiModelProperty(value = "宠物")
    private Long petId;
    @ApiModelProperty(value = "门店")
    private Long storeId;
    @ApiModelProperty(value = "笼位")
    private Long cageId;
    @ApiModelProperty(value = "开始寄养时间")
    private LocalDateTime startDate;
    @ApiModelProperty(value = "结束寄养时间")
    private LocalDateTime endDate;

    @ApiModelProperty(value = "服务项数量映射 { serviceId: quantity }")
    private Map<Long, Integer> serviceQuantities;

    @ApiModelProperty(value = "订单状态: 1-待确认, 2-已预约(定金已付), 3-寄养中(已入托), 4-待结算, 5-已完成, 0-已取消")
    private Integer orderStatus;
}
