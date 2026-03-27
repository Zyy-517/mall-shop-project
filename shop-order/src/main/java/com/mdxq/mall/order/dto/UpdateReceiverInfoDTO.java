package com.mdxq.mall.order.dto;

import lombok.Data;

@Data
public class UpdateReceiverInfoDTO {
        private Long orderId;//订单ID
        private String receiverName;//省
        private String receiverPhone;//电话
        private String receiverPostCode;//邮编
        private String receiverDetailAddress;//详细地址
        private String receiverProvince;//省
        private String receiverCity;//城市
        private String receiverRegion;//区县
        private Integer status;//状态
}
