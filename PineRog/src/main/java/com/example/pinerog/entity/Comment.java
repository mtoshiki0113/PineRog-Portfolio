package com.example.pinerog.entity;

import java.time.LocalDate;

import lombok.Data;

@Data
public class Comment {
	//コメントID（主キー）
	private Integer commentid;
	
	//コメント本文
	private String comment;
	
	//投稿ID（外部キー）
	private Integer postid;
	
	//ユーザーID（外部キー）
	private Integer id;
	
	//日付
	private LocalDate createdAt;
	
	//更新日時
	private LocalDate updatedAt;
	
	//ユーザー名
	private String username;
	
	// コメント元の投稿タイトル
	private String postTitle;
	
	// コメント元の投稿画像URL
	private String postImageUrl;
	
	// コメント元の投稿ジャンル
	private String postGenre;
	

}
