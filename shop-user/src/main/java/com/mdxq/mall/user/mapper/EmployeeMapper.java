package com.mdxq.mall.user.mapper;

import com.mdxq.mall.user.entity.Employee;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
//@Repository
public interface EmployeeMapper extends BaseMapper<Employee> {

}
