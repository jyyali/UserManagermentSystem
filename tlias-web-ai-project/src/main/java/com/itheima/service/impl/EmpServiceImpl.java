package com.itheima.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.mapper.EmpExprMapper;
import com.itheima.mapper.EmpMapper;
import com.itheima.pojo.*;
import com.itheima.service.EmpLogService;
import com.itheima.service.EmpService;
import com.itheima.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;

    @Autowired
    private EmpLogService empLogService;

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
    @Transactional(rollbackFor = Exception.class)//事务管理
    @Override
    public void save(Emp emp) {
        try {
            //保存员工数据
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            empMapper.insert(emp);
            //保存员工工作经历信息
            List<EmpExpr> exprList = emp.getExprList();
            if(!CollectionUtils.isEmpty(exprList)){
                //遍历集合,为empID设置值
                exprList.forEach(expr -> expr.setEmpId(emp.getId()));
                empExprMapper.insertBatch(exprList);
            }
        } finally {
            //记录操作日志
            EmpLog empLog = new EmpLog(null, LocalDateTime.now(), "新增员工：" + emp);
            empLogService.insertLog(empLog);
        }
    }
@Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Integer[] ids) {
        //删除员工的基本信息
        empMapper.deleteByIds(ids);
         //删除员工工作经历信息
        empExprMapper.deleteByEmpIds(ids);
    }

    @Override
    public Emp getInfo(Integer id) {
        return empMapper.getById(id);
    }
@Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Emp emp) {
        //根据id修改员工的基本信息
        emp.setCreateTime(LocalDateTime.now());
        empMapper.updateById(emp);

        //修改员工工作经历信息
           //1.先删除
    empExprMapper.deleteByEmpIds(new Integer[]{emp.getId()});
    //2.在添加
        List<EmpExpr> exprList = emp.getExprList();
        if(!CollectionUtils.isEmpty(exprList)){
            //遍历集合,为empID设置值
            exprList.forEach(expr -> expr.setEmpId(emp.getId()));
            empExprMapper.insertBatch(exprList);
        }

    }

    @Override
    public LoginInfo login(Emp emp) {
        Emp loginEmp = empMapper.selectByUsernameAndPassword(emp);
        if(loginEmp == null){
            return null;
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", loginEmp.getId());
        claims.put("username", loginEmp.getUsername());
        claims.put("name", loginEmp.getName());

        String token = JwtUtils.generateJwt(claims);

        log.info("员工登录: {}", loginEmp);
        return new LoginInfo(loginEmp.getId(), loginEmp.getUsername(), loginEmp.getName(), token);
    }
}
