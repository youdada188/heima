package com.itheima;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.itheima.entity.News;
import com.itheima.mapper.NewsMapper;
import com.itheima.service.NewsFreeMarkerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = LeadNewsApplication.class) // 注意：如果你的启动类名字不同，请修改这里
public class ArticleFreeMarkerTest {

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private NewsFreeMarkerService newsFreeMarkerService;

    @Test
    public void createStaticUrlTest() {
        // 文章ID (请替换为你数据库里真实存在的 News 表的 ID)
        Integer newsId = 1;

        News news = newsMapper.selectOne(Wrappers.<News>lambdaQuery().eq(News::getId, newsId));
        if(news != null) {
            newsFreeMarkerService.buildArticleToMinIO(news, news.getContent());
        }
    }
}