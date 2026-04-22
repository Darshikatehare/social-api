package com.social.api.controller;

import com.social.api.dto.CreateCommentRequest;
import com.social.api.dto.CreatePostRequest;
import com.social.api.dto.LikeRequest;
import com.social.api.model.Comment;
import com.social.api.model.Post;
import com.social.api.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    @Autowired
    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<Post> createPost(@Valid @RequestBody CreatePostRequest request) {
        Post savedPost = postService.createPost(request);
        return new ResponseEntity<>(savedPost, HttpStatus.CREATED);
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<Comment> addComment(@PathVariable Long postId,
                                              @Valid @RequestBody CreateCommentRequest request) {
        Comment savedComment = postService.addComment(postId, request);
        return new ResponseEntity<>(savedComment, HttpStatus.CREATED);
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<Map<String, String>> likePost(@PathVariable Long postId,
                                                        @Valid @RequestBody LikeRequest request) {
        postService.likePost(postId, request);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Successfully liked the post");
        return ResponseEntity.ok(response);
    }
}
