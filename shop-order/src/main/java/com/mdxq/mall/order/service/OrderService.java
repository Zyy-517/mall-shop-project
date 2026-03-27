package com.mdxq.mall.order.service;


import com.mdxq.mall.order.dto.UpdateDeliveryDTO;
import com.mdxq.mall.order.dto.UpdateNoteDTO;
import com.mdxq.mall.order.dto.UpdateReceiverInfoDTO;
import com.mdxq.mall.order.entity.Order;
import com.mybatisflex.core.service.IService;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 *  服务层。
 *
 * @author zyy
 * @since 2025-01-12
 */
public interface OrderService extends IService<Order> {

    boolean updateReceiverInfo(Order order, String token);

    boolean updateNote(UpdateNoteDTO dto, String token);

    boolean updateDelivery(List<UpdateDeliveryDTO> dtoList, String token);

    boolean removeByIds(List<String> idlist, String token);
}
