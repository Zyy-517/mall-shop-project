package com.mdxq.mall.user.service.impl;

import com.mdxq.mall.user.entity.AdminLoginLog;
import com.mdxq.mall.user.mapper.AdminLoginLogMapper;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mdxq.mall.user.entity.Admin;
import com.mdxq.mall.user.mapper.AdminMapper;
import com.mdxq.mall.user.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *  服务层实现。
 *
 * @author zyy
 * @since 2025-01-12
 */
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin>  implements AdminService{
    // 装配一个登录日志Mapper
    @Autowired
    private AdminLoginLogMapper adminLoginLogMapper;

    // 重写getById方法，注入角色和菜单数据
    @Override
    public Admin getById(Serializable id) {
        Admin admin = super.getById(id);//先调用父类的getById查询到管理员信息
        admin.setRoles(mapper.selectRolesByAdminId(admin.getId()));//向管理员实例注入角色列表
        admin.setMenus(mapper.selectMenusByAdminId(admin.getId()));//注入菜单列表
        return admin;
    }
    @Override
    public Admin login(String username, String password, HttpServletRequest request) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("username",username);//表的用户名字段，客户端填写的用户名
        queryWrapper.eq("status",1);//查询状态1（正常使用）的账号
        // 使用getOne方法需要保证查到的结果最多是1条，否则会抛异常
        Admin admin = this.getOne(queryWrapper);
        if (admin!=null){
            //第一个是用户填写的密码，第二个是数据库查到的加密后的密码
            if (BCrypt.checkpw(password,admin.getPassword())){// 校验通过返回true
                // UpdateWrapper updateWrapper = UpdateWrapper.of(Admin.class);
                admin.setLoginTime(LocalDateTime.now());//修改登录时间
               // updateWrapper.set("LoginTime",LocalDateTime.now());
                mapper.updateByQuery(admin,true,queryWrapper);
                // 封装一个登录日志实例
                AdminLoginLog log = new AdminLoginLog();
                log.setAdminId(admin.getId());
                log.setIp(request.getRemoteHost());
                log.setAddress(request.getRemoteAddr());
                log.setCreateTime(LocalDateTime.now());
                log.setUserAgent(request.getHeader("user-agent"));
                adminLoginLogMapper.insert(log);
                return admin;
            }
        }
        return null;
    }
}
