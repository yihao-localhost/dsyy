package com.ecommerce.ops.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.ops.entity.MediaChannel;
import com.ecommerce.ops.entity.ChannelPost;
import com.ecommerce.ops.mapper.MediaChannelMapper;
import com.ecommerce.ops.mapper.ChannelPostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChannelService extends ServiceImpl<MediaChannelMapper, MediaChannel> {

    private final ChannelPostMapper channelPostMapper;

    public List<ChannelPost> getPostsByChannel(Long channelId) {
        return channelPostMapper.selectList(
                new LambdaQueryWrapper<ChannelPost>().eq(ChannelPost::getChannelId, channelId)
                        .orderByDesc(ChannelPost::getPublishedAt));
    }

    public List<Map<String, Object>> getChannelOverview() {
        List<MediaChannel> channels = list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (MediaChannel ch : channels) {
            List<ChannelPost> posts = getPostsByChannel(ch.getId());
            int totalViews = posts.stream().mapToInt(p -> p.getViewsCount() != null ? p.getViewsCount() : 0).sum();
            int totalConversions = posts.stream().mapToInt(p -> p.getConversions() != null ? p.getConversions() : 0).sum();
            result.add(Map.of(
                "channel", ch,
                "postCount", posts.size(),
                "totalViews", totalViews,
                "totalConversions", totalConversions
            ));
        }
        return result;
    }

    public ChannelPost savePost(ChannelPost post) {
        channelPostMapper.insert(post);
        return post;
    }

    public void updatePost(ChannelPost post) {
        channelPostMapper.updateById(post);
    }
}
