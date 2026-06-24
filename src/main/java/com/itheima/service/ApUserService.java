package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.common.ResponseResult;
import com.itheima.dto.LoginDto;
import com.itheima.entity.ApUser;

public interface ApUserService extends IService<ApUser> {
    /**
     * 用户登录
     */
    ResponseResult login(LoginDto dto);
}