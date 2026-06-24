package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.common.AppHttpCodeEnum;
import com.itheima.common.ResponseResult;
import com.itheima.dto.WmLoginDto;
import com.itheima.entity.WmUser;
import com.itheima.mapper.WmUserMapper;
import com.itheima.service.WmUserService;
import com.itheima.utils.JWTUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WmUserServiceImpl extends ServiceImpl<WmUserMapper, WmUser> implements WmUserService {

    @Override
    public ResponseResult login(WmLoginDto wmLoginDto) {
        if (StringUtils.isBlank(wmLoginDto.getName()) || StringUtils.isBlank(wmLoginDto.getPassword())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "用户名或密码为空");
        }

        WmUser wmUser = getOne(Wrappers.<WmUser>lambdaQuery()
                .eq(WmUser::getName, wmLoginDto.getName())
                .eq(WmUser::getPassword, wmLoginDto.getPassword()));

        if (wmUser == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "用户信息不存在");
        }

        Map<String, Object> map = new HashMap<>();
        map.put("token", JWTUtil.getToken(wmUser.getId().longValue()));
        wmUser.setPassword("");
        map.put("user", wmUser);

        return ResponseResult.okResult(map);
    }
}