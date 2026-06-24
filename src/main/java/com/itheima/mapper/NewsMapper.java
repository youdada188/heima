package com.itheima.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.dto.ArticleHomeDto;
import com.itheima.entity.News;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface NewsMapper extends BaseMapper<News> {
    List<News> loadArticleList(@Param("dto") ArticleHomeDto dto, @Param("type") Short type);
}