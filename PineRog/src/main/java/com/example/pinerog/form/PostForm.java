package com.example.pinerog.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class PostForm {

	//レシピID
	private int postId;

	//投稿画面：タイトル
	@NotBlank(message = "タイトルを入力してください。")
	@Size(max = 40, message = "文字数は40文字までです。")
	private String title;

	//投稿画面：本文
	@Size(max = 200, message = "文字数は200文字までです。")
	private String text;

	//投稿画面：エリア
	@NotBlank(message = "エリアを選択してください。")
	private String area;

	//投稿画面：ジャンル
	@NotBlank(message = "ジャンルを選択してください。")
	private String genre;

	//投稿画面：店名
	@NotBlank(message = "店名を入力してください。")
	@Size(max = 20, message = "文字数は20文字までです。")
	private String shop;

	//画像ファイル
	private String image_url;

	// アップロードされた画像ファイル本体
	private MultipartFile imageFile;

	//評価
	@NotNull(message = "評価を選択してください。")
	@Min(1)
	@Max(5)
	private Integer evaluation;



	@AssertTrue(message = "本文または画像のどちらかを入力してください。")
	public boolean isTextOrImageValid() {
		boolean hasText = (text != null && !text.trim().isEmpty());
		boolean hasNewImage = (imageFile != null && !imageFile.isEmpty());
		boolean hasExistingImage = (image_url != null && !image_url.trim().isEmpty());
		return hasText || hasNewImage || hasExistingImage;
	}

}
