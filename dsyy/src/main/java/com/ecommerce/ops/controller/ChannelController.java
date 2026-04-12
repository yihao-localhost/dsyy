package com.ecommerce.ops.controller;

import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.entity.ChannelPost;
import com.ecommerce.ops.entity.MediaChannel;
import com.ecommerce.ops.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    @GetMapping
    public Result<List<MediaChannel>> list() {
        return Result.ok(channelService.list());
    }

    @GetMapping("/overview")
    public Result<List<Map<String, Object>>> overview() {
        return Result.ok(channelService.getChannelOverview());
    }

    @GetMapping("/{id}/posts")
    public Result<List<ChannelPost>> posts(@PathVariable Long id) {
        return Result.ok(channelService.getPostsByChannel(id));
    }

    @PostMapping("/{id}/posts")
    public Result<ChannelPost> createPost(@PathVariable Long id, @RequestBody ChannelPost post) {
        post.setChannelId(id);
        return Result.ok(channelService.savePost(post));
    }

    @PutMapping("/{id}")
    public Result<Void> updateChannel(@PathVariable Long id, @RequestBody MediaChannel channel) {
        channel.setId(id);
        channelService.updateById(channel);
        return Result.ok(null);
    }

    @PutMapping("/posts/{postId}")
    public Result<Void> updatePost(@PathVariable Long postId, @RequestBody ChannelPost post) {
        post.setId(postId);
        channelService.updatePost(post);
        return Result.ok(null);
    }
}