package com.mdxq.mall.order.dto;

import lombok.Data;

@Data
public class ReturnApplyInfoDTO {
    private String handleMan;
    private String handleNote;
    private String receiveMan;
    private String receiveNote;
    private Float returnAmount;
    private Integer status;
    private Integer companyAddressId;
}
