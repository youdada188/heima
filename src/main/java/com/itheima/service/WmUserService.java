package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.common.ResponseResult;
import com.itheima.dto.WmLoginDto;
import com.itheima.entity.WmUser;

public interface WmUserService extends IService<WmUser> {
    ResponseResult login(WmLoginDto wmLoginDto);
}