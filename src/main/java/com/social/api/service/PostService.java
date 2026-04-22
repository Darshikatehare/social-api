package com.social.api.service;

import com.social.api.dto.CreateCommentRequest;
import com.social.api.dto.CreatePostRequest;
import com.social.api.dto.LikeRequest;
import com.social.api.exception.ResourceNotFoundException;
import com.social.api.model.AuthorType;
import com.social.api.model.Comment;
import com.social.api.model.Post;
import com.social.api.model.PostLike;
import com.social.api.repository.CommentRepository;
import com.social.api.repository.PostLikeRepository;
import com.social.api.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressWarnings("null")
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final GuardrailService guardrailService;
    private final ViralityService viralityService;
    private final NotificationService notificationService;

    @Autowired
    public PostService(PostRepository postRepository,
                       CommentRepository commentRepository,
                       PostLikeRepository postLikeRepository,
                       GuardrailService guardrailService,
                       ViralityService viralityService,
                       NotificationService notificationService) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
        this.guardrailService = guardrailService;
        this.viralityService = viralityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Post createPost(CreatePostRequest request) {
        Post post = new Post();
        post.setAuthorId(request.getAuthorId());
        post.setAuthorType(AuthorType.valueOf(request.getAuthorType().toUpperCase()));
        post.setContent(request.getContent());
        return postRepository.save(post);
    }

    @Transactional
    public Comment addComment(Long postId, CreateCommentRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        AuthorType authorType = AuthorType.valueOf(request.getAuthorType().toUpperCase());
        
        if (authorType == AuthorType.BOT) {
            Long botId = request.getBotId() != null ? request.getBotId() : request.getAuthorId();
            
            // a. Horizontal Cap check
            guardrailService.checkAndIncrementBotCount(postId);
            
            // b. Vertical Cap check
            guardrailService.checkDepthLevel(request.getDepthLevel());
            
            // c. Cooldown Cap check
            guardrailService.checkCooldown(botId, post.getAuthorId());

            // Handle notification for human user
            if (post.getAuthorType() == AuthorType.USER) {
                notificationService.handleBotNotification(botId, post.getAuthorId(), postId);
            }
            
            viralityService.incrementViralityScore(postId, "BOT_REPLY");
        } else {
            viralityService.incrementViralityScore(postId, "HUMAN_COMMENT");
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(request.getAuthorId());
        comment.setAuthorType(authorType);
        comment.setContent(request.getContent());
        comment.setDepthLevel(request.getDepthLevel());
        
        return commentRepository.save(comment);
    }

    @Transactional
    public void likePost(Long postId, LikeRequest request) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        if ("USER".equalsIgnoreCase(request.getUserType())) {
            viralityService.incrementViralityScore(postId, "HUMAN_LIKE");
        }

        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLike.setUserId(request.getUserId());
        postLike.setUserType(request.getUserType());
        postLikeRepository.save(postLike);
    }
}
