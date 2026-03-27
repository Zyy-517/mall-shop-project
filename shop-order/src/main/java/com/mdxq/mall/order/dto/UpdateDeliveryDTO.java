package com.mdxq.mall.order.dto;

import lombok.Data;

@Data
public class UpdateDeliveryDTO {
    private String deliveryCompany;
    private String deliverySn;
    private Long orderId;
}
