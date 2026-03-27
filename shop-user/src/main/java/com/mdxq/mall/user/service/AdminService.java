package com.mdxq.mall.user.service;

import com.mybatisflex.core.service.IService;
import com.mdxq.mall.user.entity.Admin;

import javax.servlet.http.HttpServletRequest;

/**
 *  服务层。
 *
 * @author zyy
 * @since 2025-01-12
 */
public interface AdminService extends IService<Admin> {
    /**
     * 管理员登录
     * @param username
     * @param password
     * @return 登录成功
     */
    Admin login(String username,String password,HttpServletRequest request);


}
