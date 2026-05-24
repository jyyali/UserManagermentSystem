package com.itheima.mapper;

import com.itheima.pojo.EmpExpr;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface EmpExprMapper {
    //批量保存员工工作经历
    void insertBatch(@Param("exprList") List<EmpExpr> exprList);

    // ... existing code ...
    void deleteByEmpIds(@Param("empIds") Integer[] empIds);
// ... existing code ...

}
