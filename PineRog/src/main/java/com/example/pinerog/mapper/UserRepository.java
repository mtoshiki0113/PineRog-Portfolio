package com.example.pinerog.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.pinerog.entity.Comment;
import com.example.pinerog.entity.Post;
import com.example.pinerog.entity.User;
@Mapper

public interface UserRepository {


	
	//ユーザー登録
	void insertToUser(User user);
	
	//ユーザー名から検索
	User findByUsername(@Param("username") String Username);
	
	//ユーザーIDから検索
	User findById(@Param("id") int id);
	 
	// 自分の投稿を取得
    List<Post> findByUserId(@Param("userId") Integer userId);

    // 自分のコメントを取得
    List<Comment> findCommentsByUserId(@Param("userId") Integer userId);

    // 投稿件数取得
    long countPostsByUserId(@Param("userId") Integer userId);

    // コメント件数取得
    long countCommentsByUserId(@Param("userId") Integer userId);
}
