package com.example.demo.comment.controller;

import com.example.demo.comment.costants.CommentErrors;
import com.example.demo.post.costants.PostErrors;
import com.example.demo.testcontainers.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CommentControllerIntegrationTests extends AbstractIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    private static final MediaType PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON;
    private static final String ADD_URL = "/comments/addcomment";
    private static final String TREE_URL = "/comments/commentsbypost";
    private static final Instant BASE_TIME = Instant.parse("2026-01-01T10:00:00Z");
    private static final long MISSING_ID = 999_999L;

    private long callerId;
    private long postId;

    @BeforeEach
    void seedCallerAndPost() {
        callerId = insertUser("commenter@example.com");
        postId = insertPost(callerId);
    }

    private long insertPost(long authorId) {
        return jdbcClient.sql("""
                        INSERT INTO post (author_id, title, content)
                        VALUES (:authorId, :title, 'content')
                        RETURNING id
                        """)
                .param("authorId", authorId)
                .param("title", "post " + System.nanoTime())
                .query(Long.class)
                .single();
    }

    private long insertComment(long onPostId, long authorId, Long parentId, String body, Instant createdAt) {
        return jdbcClient.sql("""
                        INSERT INTO comments (post_id, author_id, parent_comment_id, body, created_at)
                        VALUES (:postId, :authorId, :parentId, :body, :createdAt)
                        RETURNING id
                        """)
                .param("postId", onPostId)
                .param("authorId", authorId)
                .param("parentId", parentId)
                .param("body", body)
                .param("createdAt", OffsetDateTime.ofInstant(createdAt, ZoneOffset.UTC))
                .query(Long.class)
                .single();
    }

    private long insertComment(long onPostId, Long parentId, String body, int secondsAfterBase) {
        return insertComment(onPostId, callerId, parentId, body, BASE_TIME.plusSeconds(secondsAfterBase));
    }

    private long countComments() {
        return jdbcClient.sql("SELECT count(*) FROM comments").query(Long.class).single();
    }

    private static String commentJson(Long postId, Long parentId, String body) {
        return "{\"postId\": " + postId
                + ", \"parentCommentId\": " + parentId
                + ", \"body\": " + (body == null ? "null" : "\"" + body + "\"") + "}";
    }

    private ResultActions postComment(long asUserId, String json) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(ADD_URL)
                .with(asUser(asUserId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions getTree(long asUserId, long forPostId) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.get(TREE_URL)
                .with(asUser(asUserId))
                .param("postId", String.valueOf(forPostId))
                .accept(MediaType.APPLICATION_JSON));
    }

    @Nested
    @DisplayName("GET /comments/commentsbypost")
    class GetCommentTree {

        @Test
        void returnsEmptyListWhenPostHasNoComments() throws Exception {
            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void returnsTheCommentsOfAnExistingPost() throws Exception {
            long commentId = insertComment(postId, null, "first", 0);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(commentId))
                    .andExpect(jsonPath("$[0].authorId").value(callerId))
                    .andExpect(jsonPath("$[0].body").value("first"))
                    .andExpect(jsonPath("$[0].createdAt").exists());
        }

        @Test
        void leafCommentHasEmptyRepliesNeverNull() throws Exception {
            insertComment(postId, null, "alone", 0);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].replies").isArray())
                    .andExpect(jsonPath("$[0].replies", hasSize(0)));
        }

        @Test
        void nestsRepliesUnderTheirParentAcrossManyLevels() throws Exception {
            long root = insertComment(postId, null, "level 0", 0);
            long level1 = insertComment(postId, root, "level 1", 1);
            long level2 = insertComment(postId, level1, "level 2", 2);
            long level3 = insertComment(postId, level2, "level 3", 3);
            long level4 = insertComment(postId, level3, "level 4", 4);
            long level5 = insertComment(postId, level4, "level 5", 5);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(root))
                    .andExpect(jsonPath("$[0].replies[0].id").value(level1))
                    .andExpect(jsonPath("$[0].replies[0].replies[0].id").value(level2))
                    .andExpect(jsonPath("$[0].replies[0].replies[0].replies[0].id").value(level3))
                    .andExpect(jsonPath("$[0].replies[0].replies[0].replies[0].replies[0].id").value(level4))
                    .andExpect(jsonPath("$[0].replies[0].replies[0].replies[0].replies[0].replies[0].id").value(level5))
                    .andExpect(jsonPath("$[0].replies[0].replies[0].replies[0].replies[0].replies[0].replies", hasSize(0)));
        }

        @Test
        void groupsRepliesUnderTheRightParentWhenBranchesInterleave() throws Exception {
            long rootA = insertComment(postId, null, "root A", 0);
            long rootB = insertComment(postId, null, "root B", 1);
            long replyToB = insertComment(postId, rootB, "reply to B", 2);
            long replyToA = insertComment(postId, rootA, "reply to A", 3);
            long deepUnderB = insertComment(postId, replyToB, "deep under B", 4);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].id").value(rootA))
                    .andExpect(jsonPath("$[0].replies", hasSize(1)))
                    .andExpect(jsonPath("$[0].replies[0].id").value(replyToA))
                    .andExpect(jsonPath("$[1].id").value(rootB))
                    .andExpect(jsonPath("$[1].replies", hasSize(1)))
                    .andExpect(jsonPath("$[1].replies[0].id").value(replyToB))
                    .andExpect(jsonPath("$[1].replies[0].replies[0].id").value(deepUnderB));
        }

        @Test
        void ordersRootsByCreationTimeNotByInsertionOrder() throws Exception {
            long newest = insertComment(postId, null, "newest", 30);
            long oldest = insertComment(postId, null, "oldest", 10);
            long middle = insertComment(postId, null, "middle", 20);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(oldest))
                    .andExpect(jsonPath("$[1].id").value(middle))
                    .andExpect(jsonPath("$[2].id").value(newest));
        }

        @Test
        void ordersSiblingRepliesByCreationTime() throws Exception {
            long root = insertComment(postId, null, "root", 0);
            long late = insertComment(postId, root, "late", 50);
            long early = insertComment(postId, root, "early", 10);
            long mid = insertComment(postId, root, "mid", 30);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].replies", hasSize(3)))
                    .andExpect(jsonPath("$[0].replies[0].id").value(early))
                    .andExpect(jsonPath("$[0].replies[1].id").value(mid))
                    .andExpect(jsonPath("$[0].replies[2].id").value(late));
        }

        @Test
        void breaksCreationTimeTiesById() throws Exception {
            long first = insertComment(postId, null, "first", 0);
            long second = insertComment(postId, null, "second", 0);
            long third = insertComment(postId, null, "third", 0);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(first))
                    .andExpect(jsonPath("$[1].id").value(second))
                    .andExpect(jsonPath("$[2].id").value(third));
        }

        @Test
        void doesNotMixCommentsOfDifferentPosts() throws Exception {
            long otherPostId = insertPost(callerId);
            long mine = insertComment(postId, null, "on my post", 0);
            insertComment(otherPostId, null, "on the other post", 1);

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(mine));
        }

        @Test
        void exposesTheAuthorOfEachComment() throws Exception {
            long otherUserId = insertUser("other@example.com");
            long byCaller = insertComment(postId, callerId, null, "by caller", BASE_TIME);
            insertComment(postId, otherUserId, byCaller, "by other", BASE_TIME.plusSeconds(1));

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].authorId").value(callerId))
                    .andExpect(jsonPath("$[0].replies[0].authorId").value(otherUserId));
        }

        @Test
        void returnsNotFoundForAPostThatDoesNotExist() throws Exception {
            getTree(callerId, MISSING_ID)
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value(PostErrors.postNotFoundUri));
        }

        @Test
        void returnsNotFoundOnceThePostIsDeleted() throws Exception {
            insertComment(postId, null, "will go away", 0);
            jdbcClient.sql("DELETE FROM post WHERE id = :id").param("id", postId).update();

            getTree(callerId, postId)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.type").value(PostErrors.postNotFoundUri));
            assertThat(countComments()).isZero();
        }

        @Test
        void deletingAParentCommentRemovesItsWholeSubtree() throws Exception {
            long root = insertComment(postId, null, "root", 0);
            long child = insertComment(postId, root, "child", 1);
            insertComment(postId, child, "grandchild", 2);
            long survivor = insertComment(postId, null, "survivor", 3);

            jdbcClient.sql("DELETE FROM comments WHERE id = :id").param("id", root).update();

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(survivor));
            assertThat(countComments()).isEqualTo(1);
        }

        @Test
        void deletingAnAuthorRemovesTheirCommentsFromTheTree() throws Exception {
            long otherUserId = insertUser("leaving@example.com");
            long kept = insertComment(postId, callerId, null, "kept", BASE_TIME);
            insertComment(postId, otherUserId, null, "removed", BASE_TIME.plusSeconds(1));
            jdbcClient.sql("DELETE FROM users WHERE id = :id").param("id", otherUserId).update();

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(kept));
        }

        @Test
        void returnsBadRequestWhenPostIdIsMissing() throws Exception {
            mockMvc.perform(MockMvcRequestBuilders.get(TREE_URL).with(asUser(callerId)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returnsBadRequestWhenPostIdIsNotANumber() throws Exception {
            mockMvc.perform(MockMvcRequestBuilders.get(TREE_URL).with(asUser(callerId)).param("postId", "abc"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returnsUnauthorizedWithoutToken() throws Exception {
            mockMvc.perform(MockMvcRequestBuilders.get(TREE_URL).param("postId", String.valueOf(postId)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void returnsUnauthorizedWithAnInvalidToken() throws Exception {
            mockMvc.perform(MockMvcRequestBuilders.get(TREE_URL)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt")
                            .param("postId", String.valueOf(postId)))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("POST /comments/addcomment")
    class AddComment {

        @Test
        void createsAFirstLevelCommentOnAnExistingPost() throws Exception {
            postComment(callerId, commentJson(postId, null, "hello"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.postId").value(postId))
                    .andExpect(jsonPath("$.authorId").value(callerId))
                    .andExpect(jsonPath("$.parentCommentId").doesNotExist())
                    .andExpect(jsonPath("$.body").value("hello"))
                    .andExpect(jsonPath("$.createdAt").exists());

            assertThat(countComments()).isEqualTo(1);
        }

        @Test
        void persistsTheCommentWithTheExpectedColumns() throws Exception {
            postComment(callerId, commentJson(postId, null, "stored")).andExpect(status().isCreated());

            long storedPostId = jdbcClient.sql("SELECT post_id FROM comments WHERE body = 'stored'")
                    .query(Long.class).single();
            long storedAuthorId = jdbcClient.sql("SELECT author_id FROM comments WHERE body = 'stored'")
                    .query(Long.class).single();
            assertThat(storedPostId).isEqualTo(postId);
            assertThat(storedAuthorId).isEqualTo(callerId);
        }

        @Test
        void createsAReplyToAnExistingComment() throws Exception {
            long parent = insertComment(postId, null, "parent", 0);

            postComment(callerId, commentJson(postId, parent, "reply"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.parentCommentId").value(parent))
                    .andExpect(jsonPath("$.postId").value(postId));
        }

        @Test
        void createsAReplyToAReply() throws Exception {
            long root = insertComment(postId, null, "root", 0);
            long reply = insertComment(postId, root, "reply", 1);

            postComment(callerId, commentJson(postId, reply, "reply to the reply"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.parentCommentId").value(reply));
        }

        @Test
        void aCreatedThreadShowsUpNestedInTheTree() throws Exception {
            long rootId = ((Number) com.jayway.jsonpath.JsonPath.read(
                    postComment(callerId, commentJson(postId, null, "root"))
                            .andExpect(status().isCreated())
                            .andReturn().getResponse().getContentAsString(), "$.id")).longValue();
            postComment(callerId, commentJson(postId, rootId, "child")).andExpect(status().isCreated());

            getTree(callerId, postId)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].body").value("root"))
                    .andExpect(jsonPath("$[0].replies[0].body").value("child"));
        }

        @Test
        void takesTheAuthorFromTheTokenIgnoringTheBody() throws Exception {
            long otherUserId = insertUser("someone-else@example.com");
            String json = "{\"postId\": " + postId + ", \"authorId\": " + otherUserId + ", \"body\": \"mine\"}";

            postComment(callerId, json)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.authorId").value(callerId));
        }

        @Test
        void differentUsersCanCommentOnTheSamePost() throws Exception {
            long otherUserId = insertUser("second@example.com");

            postComment(callerId, commentJson(postId, null, "from caller")).andExpect(status().isCreated());
            postComment(otherUserId, commentJson(postId, null, "from other")).andExpect(status().isCreated());

            assertThat(countComments()).isEqualTo(2);
        }

        @Test
        void returnsNotFoundForAPostThatDoesNotExist() throws Exception {
            postComment(callerId, commentJson(MISSING_ID, null, "orphan"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value(PostErrors.postNotFoundUri));

            assertThat(countComments()).isZero();
        }

        @Test
        void returnsNotFoundForAParentCommentThatDoesNotExist() throws Exception {
            postComment(callerId, commentJson(postId, MISSING_ID, "reply to nothing"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value(CommentErrors.commentNotFoundUri));

            assertThat(countComments()).isZero();
        }

        @Test
        void returnsBadRequestWhenTheParentBelongsToAnotherPost() throws Exception {
            long otherPostId = insertPost(callerId);
            long parentOnOtherPost = insertComment(otherPostId, null, "elsewhere", 0);

            postComment(callerId, commentJson(postId, parentOnOtherPost, "crossing posts"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value(CommentErrors.parentCommentPostMismatchUri));

            assertThat(countComments()).isEqualTo(1);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " ", "     "})
        void returnsBadRequestForABlankBody(String body) throws Exception {
            postComment(callerId, commentJson(postId, null, body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value("http://localhost:8080/field-invalid"));

            assertThat(countComments()).isZero();
        }

        @Test
        void returnsBadRequestForANullBody() throws Exception {
            postComment(callerId, commentJson(postId, null, null))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returnsBadRequestWhenTheBodyFieldIsMissing() throws Exception {
            postComment(callerId, "{\"postId\": " + postId + "}")
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returnsBadRequestWhenPostIdIsNull() throws Exception {
            postComment(callerId, commentJson(null, null, "no post"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.type").value("http://localhost:8080/field-is-mandatory"));
        }

        @Test
        void returnsBadRequestWhenPostIdIsMissing() throws Exception {
            postComment(callerId, "{\"body\": \"no post\"}")
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returnsBadRequestForMalformedJson() throws Exception {
            postComment(callerId, "{\"postId\": ")
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returnsBadRequestWhenPostIdIsNotANumber() throws Exception {
            postComment(callerId, "{\"postId\": \"abc\", \"body\": \"text\"}")
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returnsUnauthorizedWithoutToken() throws Exception {
            mockMvc.perform(MockMvcRequestBuilders.post(ADD_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(commentJson(postId, null, "anonymous")))
                    .andExpect(status().isUnauthorized());

            assertThat(countComments()).isZero();
        }

        @Test
        void returnsUnauthorizedWithAnInvalidToken() throws Exception {
            mockMvc.perform(MockMvcRequestBuilders.post(ADD_URL)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(commentJson(postId, null, "forged")))
                    .andExpect(status().isUnauthorized());

            assertThat(countComments()).isZero();
        }

        @Test
        void returnsNotFoundWhenTheTokenBelongsToADeletedUser() throws Exception {
            long ghostId = insertUser("ghost@example.com");
            jdbcClient.sql("DELETE FROM users WHERE id = :id").param("id", ghostId).update();

            postComment(ghostId, commentJson(postId, null, "from beyond"))
                    .andExpect(status().isNotFound());

            assertThat(countComments()).isZero();
        }

        @Test
        void reportsTheMissingPostBeforeTheDeletedUser() throws Exception {
            long ghostId = insertUser("ghost@example.com");
            jdbcClient.sql("DELETE FROM users WHERE id = :id").param("id", ghostId).update();

            postComment(ghostId, commentJson(MISSING_ID, null, "nowhere"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.type").value(PostErrors.postNotFoundUri));
        }
    }
}
