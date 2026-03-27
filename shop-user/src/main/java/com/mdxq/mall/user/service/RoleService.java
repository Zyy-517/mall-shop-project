package com.mdxq.mall.user.service;

import com.mybatisflex.core.service.IService;
import com.mdxq.mall.user.entity.Role;

/**
 *  服务层。
 *
 * @author zyy
 * @since 2025-01-12
 */
public interface RoleService extends IService<Role> {
    boolean allocMenu(Long roleId,String menuIds);
    boolean allocResource(Long roleId,String resourceIds);

}
