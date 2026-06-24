package com.itheima.controller;

import com.itheima.common.ResponseResult;
import com.itheima.entity.Channel;
import com.itheima.service.ChannelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/channel")
public class ChannelController {

    @Autowired
    private ChannelService channelService;

    @GetMapping("/channels")
    public ResponseResult findAll() {
        List<Channel> list = channelService.list();
        return ResponseResult.okResult(list);
    }
}