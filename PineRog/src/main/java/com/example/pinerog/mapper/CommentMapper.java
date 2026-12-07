package com.example.pinerog.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.pinerog.entity.Comment;

@Mapper
public  interface CommentMapper {
	//コメント登録
	void insert(
			@Param("postid") Integer postid,
			@Param("id") Integer id,
			@Param("comment") String comment			
			);
	//指定した投稿のコメント一覧を取得
	List<Comment> findByPostid(
			@Param("postid") Integer postid);
	

	}
	

