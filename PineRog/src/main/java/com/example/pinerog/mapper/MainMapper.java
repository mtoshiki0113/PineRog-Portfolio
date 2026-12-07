package com.example.pinerog.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MainMapper {

	//フリーワード・エリア・ジャンル・評価の複合検索
	List<Map<String, Object>> searchAll(
			@Param("freeword") String freeword,
			@Param("area") String area,
			@Param("genre") String genre,
			@Param("rating") String evaluation,
			@Param("evaluationSort") String evaluationSort);

	//TOP画面：ランダムに食レポを3件取得
	List<Map<String, Object>> selectRandomReviews();
}
