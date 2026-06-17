package com.dating.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dating.post.entity.PostImage;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 帖子图片 Mapper.
 */
@Mapper
public interface PostImageMapper extends BaseMapper<PostImage> {

    /**
     * 根据 post_id 查询所有图片.
     *
     * @param postId 帖子业务主键
     * @return 图片列表
     */
    List<PostImage> selectByPostId(Long postId);
}