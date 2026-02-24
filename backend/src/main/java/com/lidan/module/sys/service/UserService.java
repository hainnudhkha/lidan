package com.lidan.module.sys.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lidan.module.sys.entity.User;
import com.lidan.module.sys.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {
}
