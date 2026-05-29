package com.shewell.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.PostReport;
import com.shewell.mapper.PostReportMapper;
import com.shewell.service.PostReportService;
import org.springframework.stereotype.Service;

@Service
public class PostReportServiceImpl extends ServiceImpl<PostReportMapper, PostReport> implements PostReportService {
}
