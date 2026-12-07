package com.example.pinerog.entity;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Post {

	//レシピID
	private int postId;
	
	//ユーザーID
	private int userId;
	//投稿者名
	private String username;
	//投稿日
	private LocalDate createdAt;
	
	//投稿画面：タイトル
	private String title;
	
	//投稿画面：本文
	private String text;
	
	//投稿画面：エリア
	private String area;
	
	//投稿画面：ジャンル
	private String genre;
	
	//投稿画面：店名
	private String shop;
	
	//画像ファイル
	private String imageUrl;
	
	//評価
	private int evaluation;
	

}
