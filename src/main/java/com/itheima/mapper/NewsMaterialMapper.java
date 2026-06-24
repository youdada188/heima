package com.itheima.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.entity.NewsMaterial;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NewsMaterialMapper extends BaseMapper<NewsMaterial> {
     void saveRelations(@Param("materialIds") List<Integer> materialIds, @Param("newsId") Integer newsId, @Param("type") Short type);
}