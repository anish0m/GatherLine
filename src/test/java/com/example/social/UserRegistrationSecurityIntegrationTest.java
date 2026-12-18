package com.example.social;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.social.entity.User;
import com.example.social.entity.Follow;
import com.example.social.entity.Post;
import com.example.social.dto.PostResponse;
import com.example.social.repository.CommentRepository;
import com.example.social.repository.FollowRepository;
import com.example.social.repository.PostLikeRepository;
import com.example.social.repository.PostRepository;
import com.example.social.repository.UserRepository;
import com.example.social.service.PopularPostService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserRegistrationSecurityIntegrationTest {

    private static final String REGISTRATION = """
            {
              "name": "Alice",
              "email": "%s",
              "username": "%s",
              "password": "Password123"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private PostLikeRepository postLikeRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PopularPostService popularPostService;

    @BeforeEach
    void cleanUsers() {
        commentRepository.deleteAll();
        postLikeRepository.deleteAll();
        postRepository.deleteAll();
        followRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void rejectsDuplicateEmailWithoutCreatingAnotherUser() throws Exception {
        register("alice@example.test", "alice");

        mockMvc.perform(post("/users")
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTRATION.formatted("alice@example.test", "alice-two")))
                .andExpect(status().isConflict());

        org.assertj.core.api.Assertions.assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void rejectsDuplicateUsernameWithoutCreatingAnotherUser() throws Exception {
        register("alice@example.test", "alice");

        mockMvc.perform(post("/users")
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTRATION.formatted("alice-two@example.test", "alice")))
                .andExpect(status().isConflict());

        org.assertj.core.api.Assertions.assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void correctCredentialsAuthenticateAndIncorrectCredentialsFail() throws Exception {
        register("alice@example.test", "alice");

        User user = userRepository.findByUsername("alice").orElseThrow();
        org.assertj.core.api.Assertions.assertThat(user.getPasswordHash()).isNotEqualTo("Password123");
        org.assertj.core.api.Assertions.assertThat(passwordEncoder.matches("Password123", user.getPasswordHash()))
                .isTrue();

        mockMvc.perform(get("/feed").with(httpBasic("alice", "Password123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/feed").with(httpBasic("alice", "WrongPassword")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedCurrentUserLookupSupportsUsernameAndEmailCredentials() throws Exception {
        register("alice@example.test", "alice");

        mockMvc.perform(get("/users/me").with(httpBasic("alice", "Password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"));

        mockMvc.perform(get("/users/me").with(httpBasic("alice@example.test", "Password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void mutationGuardRejectsMissingHeaderAndOriginWithoutPersistingChanges() throws Exception {
        register("alice@example.test", "alice");

        mockMvc.perform(post("/posts")
                        .with(httpBasic("alice", "Password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Rejected without guard header\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("State-changing requests require X-Requested-With: REST-Client"));
        org.assertj.core.api.Assertions.assertThat(postRepository.count()).isZero();

        mockMvc.perform(post("/posts")
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .header("Origin", "https://untrusted.example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Rejected with origin\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("Cross-origin state-changing requests are not allowed"));
        org.assertj.core.api.Assertions.assertThat(postRepository.count()).isZero();
    }

    @Test
    void retrievesPublicUserByIdWithoutCredentialFields() throws Exception {
        register("alice@example.test", "alice");
        User user = userRepository.findByUsername("alice").orElseThrow();

        mockMvc.perform(get("/users/{id}", user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void returnsNotFoundForUnknownUserId() throws Exception {
        mockMvc.perform(get("/users/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found: 999999"));
    }

    @Test
    void followsUnfollowsAndRejectsDuplicateAndSelfFollow() throws Exception {
        register("alice@example.test", "alice");
        register("bob@example.test", "bob");
        User alice = userRepository.findByUsername("alice").orElseThrow();
        User bob = userRepository.findByUsername("bob").orElseThrow();

        mockMvc.perform(post("/users/{id}/follow", bob.getId())
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());

        org.assertj.core.api.Assertions.assertThat(followRepository.count()).isEqualTo(1);

        mockMvc.perform(post("/users/{id}/follow", bob.getId())
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/users/{id}/follow", alice.getId())
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/users/{id}/follow", bob.getId())
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isNoContent());

        org.assertj.core.api.Assertions.assertThat(followRepository.count()).isZero();
    }

    @Test
    void likesCountsUnlikesAndRejectsDuplicateAndMissingPost() throws Exception {
        register("alice@example.test", "alice");
        register("bob@example.test", "bob");
        register("carol@example.test", "carol");

        mockMvc.perform(post("/posts")
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Likeable post\"}"))
                .andExpect(status().isCreated());

        Long postId = postRepository.findAll().getFirst().getId();

        mockMvc.perform(post("/posts/{id}/likes", postId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/posts/{id}/likes", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLikes").value(1));

        mockMvc.perform(post("/posts/{id}/likes", postId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/posts/{id}/likes", postId)
                        .with(httpBasic("carol", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/posts/{id}/likes", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLikes").value(2));

        mockMvc.perform(delete("/posts/{id}/likes", postId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/posts/{id}/likes", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLikes").value(1));

        mockMvc.perform(delete("/posts/{id}/likes", postId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/posts/{id}/likes", 999999L)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isNotFound());
    }

    @Test
    void commentsAreScopedAndOwnerOnlyWithDeletedPostProtection() throws Exception {
        register("alice@example.test", "alice");
        register("bob@example.test", "bob");
        register("carol@example.test", "carol");
        Long alicePostId = createPost("alice", "Alice post");
        Long bobPostId = createPost("bob", "Bob post");

        mockMvc.perform(post("/posts/{id}/comments", alicePostId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Bob comment\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/posts/{id}/comments", alicePostId)
                        .with(httpBasic("carol", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Carol comment\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/posts/{id}/comments", bobPostId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Bob second comment\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/posts/{id}/comments", alicePostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)));
        mockMvc.perform(get("/posts/{id}/comments", bobPostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)));

        Long bobCommentId = commentRepository.findAllByPostId(alicePostId).stream()
                .filter(comment -> comment.getAuthor().getId().equals(userRepository.findByUsername("bob").orElseThrow().getId()))
                .findFirst()
                .orElseThrow()
                .getId();
        mockMvc.perform(patch("/comments/{id}", bobCommentId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Updated comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated comment"));
        mockMvc.perform(patch("/comments/{id}", bobCommentId)
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Unauthorized\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/comments/{id}", bobCommentId)
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/comments/{id}", bobCommentId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isNoContent());

        Long deletedPostId = createPost("alice", "Deleted post");
        mockMvc.perform(delete("/posts/{id}", deletedPostId)
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/posts/{id}/comments", deletedPostId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Too late\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletingPostCascadesLikesAndCommentsAfterTransactionCommits() throws Exception {
        register("alice@example.test", "alice");
        register("bob@example.test", "bob");
        register("carol@example.test", "carol");
        Long postId = createPost("alice", "Post with engagement");

        mockMvc.perform(post("/posts/{id}/likes", postId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/posts/{id}/likes", postId)
                        .with(httpBasic("carol", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/posts/{id}/comments", postId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"First comment\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/posts/{id}/comments", postId)
                        .with(httpBasic("carol", "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Second comment\"}"))
                .andExpect(status().isCreated());

        org.assertj.core.api.Assertions.assertThat(postLikeRepository.countLikesByPostId(postId)).isEqualTo(2);
        org.assertj.core.api.Assertions.assertThat(commentRepository.findAllByPostId(postId)).hasSize(2);

        mockMvc.perform(delete("/posts/{id}", postId)
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isNoContent());

        org.assertj.core.api.Assertions.assertThat(postRepository.findById(postId)).isEmpty();
        org.assertj.core.api.Assertions.assertThat(postLikeRepository.countLikesByPostId(postId)).isZero();
        org.assertj.core.api.Assertions.assertThat(commentRepository.findAllByPostId(postId)).isEmpty();
    }

    @Test
    void feedRepositoryUsesCurrentFollowsAndDeterministicDescendingOrder() throws Exception {
        register("actor@example.test", "actor");
        register("bob@example.test", "bob");
        register("carol@example.test", "carol");
        User actor = userRepository.findByUsername("actor").orElseThrow();
        User bob = userRepository.findByUsername("bob").orElseThrow();
        User carol = userRepository.findByUsername("carol").orElseThrow();
        followRepository.save(new Follow(actor, bob));

        Instant newest = Instant.parse("2026-01-02T00:00:00Z");
        Instant older = Instant.parse("2026-01-01T00:00:00Z");
        Post bobOlder = postRepository.save(new Post(bob, "Bob older", older));
        Post bobNewer = postRepository.save(new Post(bob, "Bob newer", newest));
        postRepository.save(new Post(carol, "Carol excluded", newest));

        Page<Post> page = postRepository.findFeedByActorId(actor.getId(), PageRequest.of(0, 20));

        org.assertj.core.api.Assertions.assertThat(page.getContent())
                .extracting(Post::getId)
                .containsExactly(bobNewer.getId(), bobOlder.getId());
    }

    @Test
    void feedMapsPagesAndRequiresAuthenticatedActor() throws Exception {
        register("actor@example.test", "actor");
        register("bob@example.test", "bob");
        Long bobId = userRepository.findByUsername("bob").orElseThrow().getId();
        mockMvc.perform(post("/users/{id}/follow", bobId)
                        .with(httpBasic("actor", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        createPost("bob", "Feed post one");
        createPost("bob", "Feed post two");
        createPost("bob", "Feed post three");

        mockMvc.perform(get("/feed")
                        .with(httpBasic("actor", "Password123"))
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content", org.hamcrest.Matchers.hasSize(2)));
        mockMvc.perform(get("/feed")
                        .with(httpBasic("actor", "Password123"))
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", org.hamcrest.Matchers.hasSize(1)));
        mockMvc.perform(get("/feed").param("page", "0").param("size", "2"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/feed")
                        .with(httpBasic("actor", "Password123"))
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/feed")
                        .with(httpBasic("actor", "Password123"))
                        .param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void profileAggregateQueriesCountPostsFollowersFollowingAndReceivedLikesIndependently() throws Exception {
        register("alice@example.test", "alice");
        register("bob@example.test", "bob");
        register("carol@example.test", "carol");
        Long aliceId = userRepository.findByUsername("alice").orElseThrow().getId();
        Long bobId = userRepository.findByUsername("bob").orElseThrow().getId();
        Long carolId = userRepository.findByUsername("carol").orElseThrow().getId();

        Long alicePostOne = createPost("alice", "Alice post one");
        Long alicePostTwo = createPost("alice", "Alice post two");
        createPost("bob", "Bob post");

        mockMvc.perform(post("/users/{id}/follow", aliceId)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/users/{id}/follow", aliceId)
                        .with(httpBasic("carol", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/users/{id}/follow", bobId)
                        .with(httpBasic("alice", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/posts/{id}/likes", alicePostOne)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/posts/{id}/likes", alicePostOne)
                        .with(httpBasic("carol", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/posts/{id}/likes", alicePostTwo)
                        .with(httpBasic("bob", "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());

        org.assertj.core.api.Assertions.assertThat(postRepository.countByAuthorId(aliceId)).isEqualTo(2);
        org.assertj.core.api.Assertions.assertThat(followRepository.countByIdFollowedId(aliceId)).isEqualTo(2);
        org.assertj.core.api.Assertions.assertThat(followRepository.countByIdFollowerId(aliceId)).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(postLikeRepository.countLikesReceivedByAuthorId(aliceId))
                .isEqualTo(3);
        org.assertj.core.api.Assertions.assertThat(postRepository.countByAuthorId(carolId)).isZero();

        mockMvc.perform(get("/users/{id}/summary", aliceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPosts").value(2))
                .andExpect(jsonPath("$.totalFollowers").value(2))
                .andExpect(jsonPath("$.totalFollowing").value(1))
                .andExpect(jsonPath("$.totalLikesReceived").value(3));
        mockMvc.perform(get("/users/{id}/summary", 999999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void popularPostsAggregateLikesIncludeZeroLikePostsAndMapTopFive() throws Exception {
        register("alice@example.test", "alice");
        register("bob@example.test", "bob");
        register("carol@example.test", "carol");
        register("dave@example.test", "dave");
        register("erin@example.test", "erin");
        User bob = userRepository.findByUsername("bob").orElseThrow();
        User carol = userRepository.findByUsername("carol").orElseThrow();
        User dave = userRepository.findByUsername("dave").orElseThrow();
        User erin = userRepository.findByUsername("erin").orElseThrow();

        Long zeroOlder = createPost("alice", "Zero older");
        Long zeroNewer = createPost("alice", "Zero newer");
        Long oneLike = createPost("alice", "One like");
        Long twoLikes = createPost("alice", "Two likes");
        Long threeLikes = createPost("alice", "Three likes");
        Long fourLikes = createPost("alice", "Four likes");

        addLike(oneLike, bob.getUsername());
        addLike(twoLikes, bob.getUsername());
        addLike(twoLikes, carol.getUsername());
        addLike(threeLikes, bob.getUsername());
        addLike(threeLikes, carol.getUsername());
        addLike(threeLikes, dave.getUsername());
        addLike(fourLikes, bob.getUsername());
        addLike(fourLikes, carol.getUsername());
        addLike(fourLikes, dave.getUsername());
        addLike(fourLikes, erin.getUsername());

        org.assertj.core.api.Assertions.assertThat(popularPostService.findPopularPosts())
                .extracting(PostResponse::id)
                .containsExactly(fourLikes, threeLikes, twoLikes, oneLike, zeroNewer);
        org.assertj.core.api.Assertions.assertThat(zeroOlder).isLessThan(zeroNewer);

        mockMvc.perform(get("/posts/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(5)))
                .andExpect(jsonPath("$[0].id").value(fourLikes.intValue()))
                .andExpect(jsonPath("$[4].id").value(zeroNewer.intValue()));
    }

    private void addLike(Long postId, String username) throws Exception {
        mockMvc.perform(post("/posts/{id}/likes", postId)
                        .with(httpBasic(username, "Password123"))
                        .header("X-Requested-With", "REST-Client"))
                .andExpect(status().isCreated());
    }

    private Long createPost(String username, String text) throws Exception {
        mockMvc.perform(post("/posts")
                        .with(httpBasic(username, "Password123"))
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"" + text + "\"}"))
                .andExpect(status().isCreated());
        return postRepository.findAll().stream()
                .filter(post -> post.getText().equals(text))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private void register(String email, String username) throws Exception {
        mockMvc.perform(post("/users")
                        .header("X-Requested-With", "REST-Client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTRATION.formatted(email, username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }
}
