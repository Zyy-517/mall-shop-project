package com.mdxq.mall.order.controller;

import cn.hutool.core.bean.BeanUtil;
import com.mdxq.mall.order.dto.ReturnApplyInfoDTO;
import com.mdxq.mall.product.entity.Product;
import com.mdxq.mall.response.R;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.update.UpdateWrapper;
import com.mybatisflex.core.util.UpdateEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.mdxq.mall.order.entity.OrderReturnApply;
import com.mdxq.mall.order.service.OrderReturnApplyService;

import java.time.LocalDateTime;
import java.util.List;

/**
 *  控制层。
 *
 * @author zyy
 * @since 2025-01-12
 */
@RestController
@RequestMapping("/api/v1/returnApply")
public class OrderReturnApplyController {

    @Autowired
    private OrderReturnApplyService orderReturnApplyService;

    /**
     * 添加。
     *
     * @param orderReturnApply 
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @PostMapping("save")
    public boolean save(@RequestBody OrderReturnApply orderReturnApply) {
        return orderReturnApplyService.save(orderReturnApply);
    }

    /**
     * 根据主键删除。
     *
     * @param id 主键
     * @return {@code true} 删除成功，{@code false} 删除失败
     */
    @DeleteMapping("remove/{id}")
    public boolean remove(@PathVariable Long id) {
        return orderReturnApplyService.removeById(id);
    }

    /**
     * 根据主键更新。
     *
     * @param orderReturnApply 
     * @return {@code true} 更新成功，{@code false} 更新失败
     */
    @PutMapping("update")
    public boolean update(@RequestBody OrderReturnApply orderReturnApply) {
        return orderReturnApplyService.updateById(orderReturnApply);
    }

    /**
     * 查询所有。
     *
     * @return 所有数据
     */
    @GetMapping("list")
    public List<OrderReturnApply> list() {
        return orderReturnApplyService.list();
    }

    /**
     * 根据主键获取详细信息。
     *
     * @param id 主键
     * @return 详情
     */
    @GetMapping("getInfo/{id}")
    public R getInfo(@PathVariable Long id) {
        return R.ok(orderReturnApplyService.getById(id));
    }

    /**
     * 分页查询。
     *
     * @param page 分页对象
     * @return 分页对象
     */
    @GetMapping("page")
    public R page(Page<OrderReturnApply> page) {
        return R.ok(orderReturnApplyService.page(page));
    }

    @PostMapping("update/status/{id}")
    public R updateStatus(@PathVariable Long id, @RequestBody ReturnApplyInfoDTO dto){
        //将dto对象中的属性复制到一个订单退货处理的实例中
        OrderReturnApply returnApply = BeanUtil.copyProperties(dto,OrderReturnApply.class);
        returnApply.setId(id);
        returnApply.setHandleTime(LocalDateTime.now());//更新处理时间
        //更新退货处理表，忽略null属性
        return R.ok(orderReturnApplyService.updateById(returnApply,true));

    }

}
