
package com.example.pinerog;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.example.pinerog.entity.Comment;
import com.example.pinerog.entity.Post;
import com.example.pinerog.entity.User;
import com.example.pinerog.mapper.CommentMapper;
import com.example.pinerog.mapper.MainMapper;
import com.example.pinerog.mapper.PostMapper;
import com.example.pinerog.mapper.UserRepository;

@SpringBootTest
@Transactional
class CoreFeatureTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private MainMapper mainMapper;

    @Autowired
    private CommentMapper commentMapper;

    private User testUser;

    // 各テストの前にテスト用ユーザーを登録
    @BeforeEach
    void setUp() {
        User user = new User();

        // 他のテストデータと重複しないユーザー名
        user.setUsername("test_" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 16));

        user.setPassword("test-password");

        userRepository.insertToUser(user);

        // 登録したユーザーを取得
        testUser = userRepository.findByUsername(user.getUsername());

        assertNotNull(testUser);
        assertNotNull(testUser.getId());
    }

    // 投稿登録テスト
    @Test
    void postCanBeInsertedAndRetrieved() {
        String title = uniqueTitle();

        insertPost(title);

        // 登録した投稿を取得
        Post savedPost = findPostByTitle(title);

        assertNotNull(savedPost);
        assertTrue(savedPost.getPostId() > 0);
    }

    // 検索テスト
    @Test
    void searchCanCombineConditions() {
        String title = uniqueTitle();

        insertPost(title);

        // フリーワード・エリア・ジャンル・評価で検索
        List<Map<String, Object>> results =
                mainMapper.searchAll(
                        title,
                        "近畿",
                        "和食・日本料理",
                        "4",
                        "DESC"
                );

        assertFalse(results.isEmpty());

        assertTrue(results.stream()
                .anyMatch(row -> title.equals(row.get("title"))));
    }

    // コメント登録テスト
    @Test
    void commentCanBeInsertedAndRetrieved() {
        String title = uniqueTitle();

        insertPost(title);

        // 投稿IDを取得
        Post savedPost = findPostByTitle(title);

        String commentText = "テストコメント";

        // コメント登録
        commentMapper.insert(
                savedPost.getPostId(),
                testUser.getId(),
                commentText
        );

        // 投稿に紐づくコメントを取得
        List<Comment> comments =
                commentMapper.findByPostid(savedPost.getPostId());

        assertTrue(comments.stream()
                .anyMatch(comment ->
                        commentText.equals(comment.getComment())));
    }

    // テスト用投稿を登録する共通処理
    private void insertPost(String title) {
        Post post = new Post();

        post.setUserId(testUser.getId());
        post.setTitle(title);
        post.setText("テスト投稿本文");
        post.setArea("近畿");
        post.setGenre("和食・日本料理");
        post.setShop("テスト店舗");
        post.setEvaluation(4);

        postMapper.insertToPost(post);
    }

    // タイトルから投稿を取得する共通処理
    private Post findPostByTitle(String title) {
        return postMapper.selectAll().stream()
                .filter(post -> title.equals(post.getTitle()))
                .findFirst()
                .orElse(null);
    }

    // 重複しないテスト用タイトルを作成
    private String uniqueTitle() {
        return "自動テスト_" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
