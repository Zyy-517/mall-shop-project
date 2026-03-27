package com.mdxq.mall.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mdxq.mall.user.entity.RoleMenuRelation;
import com.mdxq.mall.user.entity.RoleResourceRelation;
import com.mdxq.mall.user.mapper.RoleMenuRelationMapper;
import com.mdxq.mall.user.mapper.RoleResourceRelationMapper;
import com.mdxq.mall.user.service.RoleMenuRelationService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mdxq.mall.user.entity.Role;
import com.mdxq.mall.user.mapper.RoleMapper;
import com.mdxq.mall.user.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 *  服务层实现。
 *
 * @author zyy
 * @since 2025-01-12
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role>  implements RoleService{

    @Autowired
    private RoleMenuRelationMapper relationMapper;
    @Override
    @Transactional//事务声明注解
    public boolean allocMenu(Long roleId, String menuIds) {
        //先删除已有的
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("role_id",roleId);
        relationMapper.deleteByQuery(queryWrapper);
        //再批量插入本次的
        if (StrUtil.isNotBlank(menuIds)){
            List<RoleMenuRelation> relationList = new ArrayList<>();
            for (String menuId : menuIds.split(",")){
                relationList.add(new RoleMenuRelation(null,roleId,Long.valueOf(menuId)));
            }
            relationMapper.insertBatch(relationList);
        }
        return true;
    }

    @Autowired
    private RoleResourceRelationMapper roleResourceRelationMapper;
    @Override
    @Transactional
    public boolean allocResource(Long roleId, String resourceIds) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("role_id",roleId);
        roleResourceRelationMapper.deleteByQuery(queryWrapper);
        if (StrUtil.isNotBlank(resourceIds)){
            List<RoleResourceRelation> relationList = new ArrayList<>();
            for (String resourceId:resourceIds.split(",")){
                relationList.add(new RoleResourceRelation(null,roleId,Long.valueOf(resourceId)));
            }
            roleResourceRelationMapper.insertBatch(relationList);
        }
        return true;
    }
}
