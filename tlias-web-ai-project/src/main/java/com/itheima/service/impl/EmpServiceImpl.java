package com.itheima.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.mapper.EmpExprMapper;
import com.itheima.mapper.EmpMapper;
import com.itheima.pojo.Emp;
import com.itheima.pojo.EmpExpr;
import com.itheima.pojo.EmpQueryParam;
import com.itheima.pojo.PageResult;
import com.itheima.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmpServiceImpl implements EmpService {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;

    @Override
    public PageResult<Emp> page(EmpQueryParam empQueryParam) {
//        //调用mapper层方法查询总记录数
//        Long total = empMapper.count();
//        //计算起始索引
//        Integer start = (page - 1) * pageSize;
//        //调用mapper层方法查询当前页数据
//        List<Emp> rows = empMapper.list(start, pageSize);
//        //封装分页结果并返回
//        return new PageResult<Emp>(total, rows);


// 设置分页参数
        PageHelper.startPage(empQueryParam.getPage(), empQueryParam.getPageSize());
// 执行查询（会被 PageHelper 拦截，自动添加 limit 和 count 查询）
        List<Emp> empList = empMapper.list(empQueryParam);
// 将结果转换为 Page 对象以获取分页信息
        Page<Emp> p = (Page<Emp>) empList;
// 封装返回结果（Page 对象中已包含 total 和 rows）
        return new PageResult<Emp>(p.getTotal(), p.getResult());

    }

    @Override
    public void save(Emp emp) {
        //保存员工数据
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.insert(emp);
        //保存员工工作经历信息
        List<EmpExpr> exprList = emp.getExprList();
        if(CollectionUtils.isEmpty(exprList)){
            empExprMapper.insertBatch(exprList);
        }
    }
}
