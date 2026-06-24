package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.common.ResponseResult;
import com.itheima.dto.MaterialDto;
import com.itheima.entity.Material;
import org.springframework.web.multipart.MultipartFile;

public interface MaterialService extends IService<Material> {
    ResponseResult uploadPicture(MultipartFile multipartFile);
    ResponseResult findList(MaterialDto dto);
}