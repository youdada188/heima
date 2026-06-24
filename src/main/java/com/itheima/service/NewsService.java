package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.common.ResponseResult;
import com.itheima.dto.NewsDto;
import com.itheima.dto.NewsPageReqDto;
import com.itheima.entity.News;

public interface NewsService extends IService<News> {
    ResponseResult submitNews(NewsDto dto);
    ResponseResult findList(NewsPageReqDto dto);
}