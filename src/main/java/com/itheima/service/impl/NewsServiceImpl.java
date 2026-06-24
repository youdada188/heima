package com.itheima.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.common.*;
import com.itheima.dto.ArticleHomeDto;
import com.itheima.dto.NewsDto;
import com.itheima.dto.NewsPageReqDto;
import com.itheima.entity.Material;
import com.itheima.entity.News;
import com.itheima.entity.NewsMaterial;
import com.itheima.entity.WmUser;
import com.itheima.mapper.MaterialMapper;
import com.itheima.mapper.NewsMapper;
import com.itheima.mapper.NewsMaterialMapper;
import com.itheima.mapper.WmUserMapper;
import com.itheima.service.NewsService;
import com.itheima.utils.WmThreadLocalUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {
    @org.springframework.context.annotation.Lazy
    @Autowired
    private com.itheima.service.NewsFreeMarkerService newsFreeMarkerService;
    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private NewsMaterialMapper newsMaterialMapper;

    @Autowired
    private WmUserMapper wmUserMapper;

    @Override
    public ResponseResult submitNews(NewsDto dto) {
        if (dto == null || dto.getContent() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID);
        }

        News news = new News();
        BeanUtils.copyProperties(dto, news);

        if (dto.getImages() != null && dto.getImages().size() > 0) {
            String imageStr = StringUtils.join(dto.getImages(), ",");
            news.setImages(imageStr);
        }

        if (dto.getType().equals(WemediaConstants.WM_NEWS_TYPE_AUTO)) {
            news.setType(null);
        }

        saveOrUpdateNews(news);

        if (dto.getStatus().equals((short) 0)) {
            return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
        }

        List<String> materials = extractUrlInfo(dto.getContent());
        saveRelativeInfoForContent(materials, news.getId());
        saveRelativeInfoForCover(dto, news, materials);

        newsFreeMarkerService.buildArticleToMinIO(news, news.getContent());

        return ResponseResult.okResult(AppHttpCodeEnum.SUCCESS);
    }

    private void saveOrUpdateNews(News news) {
        Integer id = WmThreadLocalUtil.getUser().getId();
        news.setAuthorId(id);

        WmUser user = wmUserMapper.selectById(id);
        if (user != null) {
            news.setAuthorName(user.getNickname());
        }

        news.setCreatedTime(new Date());
        news.setPublishTime(new Date());
        news.setStatus((byte) 9);

        if (news.getId() == null) {
            save(news);
        } else {
            newsMaterialMapper.delete(Wrappers.<NewsMaterial>lambdaQuery().eq(NewsMaterial::getNewsId, news.getId()));
            updateById(news);
        }
    }

    private List<String> extractUrlInfo(String content) {
        List<String> materials = new ArrayList<>();
        List<Map> maps = JSON.parseArray(content, Map.class);
        for (Map map : maps) {
            if (map.get("type").equals("image")) {
                String imgUrl = (String) map.get("value");
                materials.add(imgUrl);
            }
        }
        return materials;
    }

    private void saveRelativeInfoForContent(List<String> materials, Integer newsId) {
        saveRelativeInfo(materials, newsId, WemediaConstants.WM_CONTENT_REFERENCE);
    }

    private void saveRelativeInfo(List<String> materials, Integer newsId, Short type) {
        if (materials != null && !materials.isEmpty()) {
            List<Material> dbMaterials = materialMapper.selectList(Wrappers.<Material>lambdaQuery().in(Material::getUrl, materials));
            if (dbMaterials == null || dbMaterials.size() == 0) {
                throw new CustomException(AppHttpCodeEnum.MATERIASL_REFERENCE_FAIL);
            }
            if (materials.size() != dbMaterials.size()) {
                throw new CustomException(AppHttpCodeEnum.MATERIASL_REFERENCE_FAIL);
            }
            List<Integer> idList = dbMaterials.stream().map(Material::getId).collect(Collectors.toList());
            newsMaterialMapper.saveRelations(idList, newsId, type);
        }
    }

    private void saveRelativeInfoForCover(NewsDto dto, News news, List<String> materials) {
        List<String> images = dto.getImages();
        if (dto.getType().equals(WemediaConstants.WM_NEWS_TYPE_AUTO)) {
            if (materials.size() >= 3) {
                news.setType(WemediaConstants.WM_NEWS_MANY_IMAGE);
                images = materials.stream().limit(3).collect(Collectors.toList());
            } else if (materials.size() >= 1 && materials.size() < 3) {
                news.setType(WemediaConstants.WM_NEWS_SINGLE_IMAGE);
                images = materials.stream().limit(1).collect(Collectors.toList());
            } else {
                news.setType(WemediaConstants.WM_NEWS_NONE_IMAGE);
            }
            if (images != null && images.size() > 0) {
                news.setImages(StringUtils.join(images, ","));
            }
            updateById(news);
        }

        if (images != null && images.size() > 0) {
            saveRelativeInfo(images, news.getId(), WemediaConstants.WM_COVER_REFERENCE);
        }
    }

    @Override
    public ResponseResult findList(NewsPageReqDto dto) {
        dto.checkParam();

        IPage page = new Page(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<News> lambdaQueryWrapper = new LambdaQueryWrapper<>();

        if (dto.getStatus() != null) {
            lambdaQueryWrapper.eq(News::getStatus, dto.getStatus());
        }
        if (dto.getChannelId() != null) {
            lambdaQueryWrapper.eq(News::getChannelId, dto.getChannelId());
        }
        if (dto.getBeginPubDate() != null && dto.getEndPubDate() != null) {
            lambdaQueryWrapper.between(News::getPublishTime, dto.getBeginPubDate(), dto.getEndPubDate());
        }
        if (StringUtils.isNotBlank(dto.getKeyword())) {
            lambdaQueryWrapper.like(News::getTitle, dto.getKeyword());
        }

        lambdaQueryWrapper.eq(News::getAuthorId, WmThreadLocalUtil.getUser().getId());
        lambdaQueryWrapper.orderByDesc(News::getPublishTime);

        page(page, lambdaQueryWrapper);

        ResponseResult responseResult = new PageResponseResult(dto.getPage(), dto.getSize(), (int) page.getTotal());
        responseResult.setData(page.getRecords());

        return responseResult;
    }

    @Override
    public ResponseResult load(ArticleHomeDto dto) {
        // 1. 检验参数
        // 分页条数的校验
        Integer size = dto.getSize();
        if (size == null || size == 0) {
            size = 10;
        }
        dto.setSize(size);

        // 频道参数校验
        if (StringUtils.isBlank(dto.getTag())) {
            dto.setTag("__all__");
        }

        // 时间校验 (修复了教材中的乱码)
        if (dto.getMaxBehotTime() == null) {
            dto.setMaxBehotTime(new Date());
        }
        if (dto.getMinBehotTime() == null) {
            dto.setMinBehotTime(new Date());
        }

        Short type = 1; // 1代表下拉加载更多 (类似老数据)

        // 2. 查询
        List<News> articleList = baseMapper.loadArticleList(dto, type);

        // 3. 结果返回
        return ResponseResult.okResult(articleList);
    }
}