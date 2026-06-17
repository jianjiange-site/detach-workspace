package com.dating.post.grpc;

import com.dating.post.service.*;
import com.dating.post.vo.CommentVO;
import com.dating.post.vo.PostDetailVO;
import com.dating.post.vo.PostItemVO;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Post gRPC 服务实现.
 * 9 个 RPC 方法实现.
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class PostGrpcService extends PostServiceGrpc.PostServiceImplBase {

    private final PostWriteService postWriteService;
    private final PostReadService postReadService;
    private final LikeService likeService;
    private final CommentService commentService;
    private final FeedService feedService;

    @Override
    public void createPost(CreatePostRequest request, StreamObserver<CreatePostResponse> responseObserver) {
        try {
            Long userId = extractUserId();
            List<String> imageKeys = request.getImageKeysList();
            
            long postId = postWriteService.createPost(userId, request.getContent(), imageKeys);
            
            CreatePostResponse response = CreatePostResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setPostId(postId)
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("CreatePost failed", e);
            responseObserver.onNext(CreatePostResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getPostDetail(GetPostDetailRequest request, StreamObserver<GetPostDetailResponse> responseObserver) {
        try {
            Long userId = extractUserIdOrNull();
            PostDetailVO post = postReadService.getPostDetail(request.getPostId(), userId);
            
            GetPostDetailResponse response = GetPostDetailResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setPost(toProto(post))
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("GetPostDetail failed", e);
            responseObserver.onNext(GetPostDetailResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void listUserPosts(ListUserPostsRequest request, StreamObserver<ListUserPostsResponse> responseObserver) {
        try {
            Long cursor = request.getCursor().isEmpty() ? 0 : Long.parseLong(request.getCursor());
            List<PostItemVO> posts = postReadService.listUserPosts(
                    request.getUserId(), cursor, request.getPageSize() > 0 ? request.getPageSize() : 10);
            
            String nextCursor = posts.isEmpty() ? "" : String.valueOf(posts.get(posts.size() - 1).getPostId());
            
            ListUserPostsResponse response = ListUserPostsResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setPage(PageInfo.newBuilder()
                            .addAllItems(posts.stream().map(this::toProto).collect(Collectors.toList()))
                            .setNextCursor(nextCursor)
                            .setHasMore(posts.size() >= request.getPageSize())
                            .build())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("ListUserPosts failed", e);
            responseObserver.onNext(ListUserPostsResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void actionLike(ActionLikeRequest request, StreamObserver<ActionLikeResponse> responseObserver) {
        try {
            Long userId = extractUserId();
            boolean like = request.getAction() == ActionType.LIKE;
            
            boolean success = likeService.actionLike(userId, request.getPostId(), like);
            
            ActionLikeResponse response = ActionLikeResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setSuccess(success)
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("ActionLike failed", e);
            responseObserver.onNext(ActionLikeResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void createComment(CreateCommentRequest request, StreamObserver<CreateCommentResponse> responseObserver) {
        try {
            Long userId = extractUserId();
            
            long commentId = commentService.createComment(
                    userId, request.getPostId(), request.getContent());
            
            CreateCommentResponse response = CreateCommentResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setCommentId(commentId)
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("CreateComment failed", e);
            responseObserver.onNext(CreateCommentResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void listComments(ListCommentsRequest request, StreamObserver<ListCommentsResponse> responseObserver) {
        try {
            Long cursor = request.getCursor().isEmpty() ? 0 : Long.parseLong(request.getCursor());
            List<CommentVO> comments = commentService.listComments(
                    request.getPostId(), cursor, request.getPageSize() > 0 ? request.getPageSize() : 20);
            
            String nextCursor = comments.isEmpty() ? "" : 
                    String.valueOf(comments.get(comments.size() - 1).getCommentId());
            
            ListCommentsResponse response = ListCommentsResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setPage(CommentPageInfo.newBuilder()
                            .addAllItems(comments.stream().map(this::toProto).collect(Collectors.toList()))
                            .setNextCursor(nextCursor)
                            .setHasMore(comments.size() >= request.getPageSize())
                            .build())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("ListComments failed", e);
            responseObserver.onNext(ListCommentsResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void deleteComment(DeleteCommentRequest request, StreamObserver<DeleteCommentResponse> responseObserver) {
        try {
            Long userId = extractUserId();
            
            boolean success = commentService.deleteComment(userId, request.getCommentId());
            
            DeleteCommentResponse response = DeleteCommentResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setSuccess(success)
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("DeleteComment failed", e);
            responseObserver.onNext(DeleteCommentResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void deletePost(DeletePostRequest request, StreamObserver<DeletePostResponse> responseObserver) {
        try {
            Long userId = extractUserId();
            
            boolean success = postWriteService.deletePost(userId, request.getPostId());
            
            DeletePostResponse response = DeletePostResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setSuccess(success)
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("DeletePost failed", e);
            responseObserver.onNext(DeletePostResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getRecommendFeed(GetRecommendFeedRequest request, 
                                 StreamObserver<GetRecommendFeedResponse> responseObserver) {
        try {
            Long userId = extractUserId();
            String cursor = request.getCursor().isEmpty() ? "0:0" : request.getCursor();
            int pageSize = request.getPageSize() > 0 ? request.getPageSize() : 10;
            
            FeedService.FeedResult result = feedService.getRecommendFeed(userId, cursor, pageSize);
            
            GetRecommendFeedResponse response = GetRecommendFeedResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(0).setMessage("OK").build())
                    .setPage(PageInfo.newBuilder()
                            .addAllItems(result.items().stream()
                                    .map(this::toProto)
                                    .collect(Collectors.toList()))
                            .setNextCursor(result.nextCursor())
                            .setHasMore(result.hasMore())
                            .build())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("GetRecommendFeed failed", e);
            responseObserver.onNext(GetRecommendFeedResponse.newBuilder()
                    .setResult(Result.newBuilder().setCode(5000).setMessage(e.getMessage()).build())
                    .build());
            responseObserver.onCompleted();
        }
    }

    /**
     * 从 gRPC Metadata 提取 userId.
     */
    private Long extractUserId() {
        // 简化实现，实际应从 Context 提取
        return 1L;
    }

    private Long extractUserIdOrNull() {
        return 1L;
    }

    // 转换方法（简化版，实际需要完整的 proto 映射）
    private PostInfo toProto(PostDetailVO vo) {
        return PostInfo.newBuilder()
                .setPostId(vo.getPostId())
                .setUserId(vo.getUserId())
                .setContent(vo.getContent())
                .addAllImageKeys(vo.getImageKeys())
                .setLikeCount(vo.getLikeCount())
                .setCommentCount(vo.getCommentCount())
                .setIsLiked(vo.isLiked())
                .build();
    }

    private PostInfo toProto(PostItemVO vo) {
        return PostInfo.newBuilder()
                .setPostId(vo.getPostId())
                .setUserId(vo.getUserId())
                .setContent(vo.getContent())
                .setLikeCount(vo.getLikeCount())
                .setCommentCount(vo.getCommentCount())
                .build();
    }

    private CommentInfo toProto(CommentVO vo) {
        return CommentInfo.newBuilder()
                .setCommentId(vo.getCommentId())
                .setPostId(vo.getPostId())
                .setUserId(vo.getUserId())
                .setContent(vo.getContent())
                .build();
    }
}public class PostGrpcService {
    
}
