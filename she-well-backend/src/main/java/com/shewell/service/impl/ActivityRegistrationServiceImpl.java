package com.shewell.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shewell.entity.ActivityRegistration;
import com.shewell.mapper.ActivityRegistrationMapper;
import com.shewell.service.ActivityRegistrationService;
import org.springframework.stereotype.Service;

@Service
public class ActivityRegistrationServiceImpl extends ServiceImpl<ActivityRegistrationMapper, ActivityRegistration> implements ActivityRegistrationService {
}
