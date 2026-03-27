package com.mdxq.mall.user.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mdxq.mall.user.entity.MemberTag;
import com.mdxq.mall.user.mapper.MemberTagMapper;
import com.mdxq.mall.user.service.MemberTagService;
import org.springframework.stereotype.Service;

/**
 *  服务层实现。
 *
 * @author zyy
 * @since 2025-01-12
 */
@Service
public class MemberTagServiceImpl extends ServiceImpl<MemberTagMapper, MemberTag>  implements MemberTagService{

}
