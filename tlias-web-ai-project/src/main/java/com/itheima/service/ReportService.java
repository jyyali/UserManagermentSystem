package com.itheima.service;

import com.itheima.pojo.GenderOption;
import com.itheima.pojo.JobOption;

import java.util.List;
import java.util.Map;

public interface ReportService {
    JobOption countEmpJobData();


    List<Map<String, Object>> getEmpGenderData();
}
