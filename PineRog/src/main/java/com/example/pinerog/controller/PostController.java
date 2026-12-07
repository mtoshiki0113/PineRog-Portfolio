package com.example.pinerog.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataAccessException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;

import com.example.pinerog.entity.Comment;
import com.example.pinerog.entity.Post;
import com.example.pinerog.entity.User;
import com.example.pinerog.form.PostForm;
import com.example.pinerog.mapper.CommentMapper;
import com.example.pinerog.mapper.PostMapper;
import com.example.pinerog.mapper.UserRepository;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

	//Mapperを直接インジェクションします。
	private final PostMapper postMapper;

	private final CommentMapper commentMapper;
	//Userをインジェクション。
	private final UserRepository userRepository;

	// 画像の保存先ディレクトリ
	private static final String UPLOAD_DIR = "uploads/images/";

	private Post convertToEntity(PostForm form) {
		Post post = new Post();
		post.setPostId(form.getPostId());
		post.setTitle(form.getTitle());
		post.setText(form.getText());
		post.setArea(form.getArea());
		post.setGenre(form.getGenre());
		post.setShop(form.getShop());
		post.setImageUrl(form.getImage_url());
		post.setEvaluation(form.getEvaluation());
		return post;
	}

	private PostForm convertToForm(Post post) {
		PostForm form = new PostForm();
		form.setPostId(post.getPostId());
		form.setTitle(post.getTitle());
		form.setText(post.getText());
		form.setArea(post.getArea());
		form.setGenre(post.getGenre());
		form.setShop(post.getShop());
		form.setImage_url(post.getImageUrl());
		form.setEvaluation(post.getEvaluation());
		return form;
	}

	private String saveImage(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return null;
		}

		// 1. Content-Typeのチェック
		String contentType = file.getContentType();
		if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
			throw new IllegalArgumentException("JPGまたはPNG形式の画像のみアップロード可能です");
		}

		// 2. 拡張子のチェック（ファイル名偽装対策）
		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || !isValidExtension(originalFilename)) {
			throw new IllegalArgumentException("拡張子が.jpg、.jpeg、または.pngのファイルを選択してください");
		}
		try {
			// 保存先フォルダがなければ作成
			Path uploadPath = Paths.get(UPLOAD_DIR);
			if (!Files.exists(uploadPath)) {
				Files.createDirectories(uploadPath);
			}

			// ファイル名の重複を防ぐためにUUIDを付与
			String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
			String fileName = UUID.randomUUID().toString() + extension;
			Path filePath = uploadPath.resolve(fileName);

			// 画像データを読み込み、指定した保存先にコピーする
			// 処理終了時に入力ストリームを自動的に閉じる
			try (InputStream inputStream = file.getInputStream()) {
			    Files.copy(inputStream, filePath);
			}

			// HTMLの <img th:src="..."> で表示するためのパスを返す
			return "/images/" + fileName;
		} catch (IOException e) {
			throw new RuntimeException("画像の保存に失敗しました", e);
		}
	}

	// 拡張子判定用のヘルパーメソッド
	private boolean isValidExtension(String filename) {
		String lowerName = filename.toLowerCase();
		return lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png");

	}

	//不要になったアップロード画像を削除
	private void deleteImage(String imageUrl) {
		if (imageUrl == null || !imageUrl.startsWith("/images/")) {
			return;
		}
		try {
			Path fileName = Paths.get(imageUrl).getFileName();
			Path filePath = Paths.get(UPLOAD_DIR).resolve(fileName);
			Files.deleteIfExists(filePath);
		} catch (IOException e) {
			System.err.println("画像の削除に失敗しました");
		}
	}

	//詳細表示
	@GetMapping("/{id}")
	public String detail(@PathVariable("id") Integer id, Model model, Principal principal) {
		//投稿情報を取得
		Post post = postMapper.selectById(id);
		if (post == null) {
			return "redirect:/top";
		}
		model.addAttribute("post", post);
		//コメント一覧を取得
		List<Comment> comments = commentMapper.findByPostid(id);
		model.addAttribute("comments", comments);

		//ログイン判定の追加
		model.addAttribute("isLoggedIn", principal != null);

		//ログインユーザーのID取得
		if (principal != null) {
			User loginUser = userRepository.findByUsername(principal.getName());
			if (loginUser != null) {
				model.addAttribute("loginUserId", loginUser.getId());
			}
		}

		return "detail";
	}

	// 新規投稿画面を表示
	@GetMapping("/create")
	public String showCreateForm(@ModelAttribute PostForm postForm) {
		return "posttemp";
	}

	// 新規登録処理
	@PostMapping("/create")
	public String create(@Validated @ModelAttribute PostForm postForm, BindingResult bindingResult,
			Principal principal) {
		if (bindingResult.hasErrors()) {
			return "posttemp";
		}

		//ユーザーidを取得
		String username = principal.getName();

		//ユーザー名からユーザー情報を取得
		User user = userRepository.findByUsername(username);

		// 保存した画像のパスを格納する変数
		String imagePath;

		try {
			// 選択された画像を保存して画像パスを取得
			imagePath = saveImage(postForm.getImageFile());

		} catch (IllegalArgumentException e) {
			// 画像形式や拡張子が不正な場合
			bindingResult.rejectValue("imageFile", "image.invalid",
					e.getMessage());

			// エラーメッセージを表示して新規投稿画面に戻る
			return "posttemp";

		} catch (RuntimeException e) {
			// 画像ファイルの保存に失敗した場合
			bindingResult.rejectValue("imageFile", "image.save",
					"画像の保存に失敗しました。");

			// エラーメッセージを表示して新規投稿画面に戻る
			return "posttemp";
		}

		Post post = convertToEntity(postForm);
		post.setUserId(user.getId()); // ※ログインユーザーIDを設定
		post.setImageUrl(imagePath);

		// 投稿情報をデータベースに登録
		try {
			postMapper.insertToPost(post);

		} catch (DataAccessException e) {
			// DBへの登録に失敗した場合は保存した画像を削除
			// 投稿情報のない不要な画像が残ることを防ぐ
			deleteImage(imagePath);

			// 登録失敗のエラーメッセージを設定
			bindingResult.reject("post.insert",
					"投稿の登録に失敗しました。");

			// 入力内容を保持して新規投稿画面に戻る
			return "posttemp";
		}

		return "redirect:/top";
	}

	//編集画面を表示
	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable("id") Integer id, Model model, Principal principal) {
		//未ログインならログイン画面へ
		if (principal == null) {
			return "redirect:/users/logintop";
		}
		//投稿情報を取得
		Post post = postMapper.selectById(id);

		//ユーザーidを取得
		String username = principal.getName();

		//ユーザー名からユーザー情報を取得
		User user = userRepository.findByUsername(username);
		//投稿が存在しない、または本人の投稿でなければ戻る
		if (post == null || user == null || post.getUserId() != user.getId()) {
			return "redirect:/top";
		}
		model.addAttribute("postForm", convertToForm(post));
		return "posttemp"; // 共通画面を返す
	}

	// 更新処理
	@PostMapping("/edit")
	public String update(@Validated @ModelAttribute PostForm postForm, BindingResult bindingResult,
			Principal principal) {
		//未ログインならログイン画面へ
		if (principal == null) {
			return "redirect:/users/logintop";
		}
		//ユーザーidを取得
		String username = principal.getName();

		//ユーザー名からユーザー情報を取得
		User user = userRepository.findByUsername(username);
		//更新対象の投稿を取得
		Post existingPost = postMapper.selectById(postForm.getPostId());

		if (existingPost == null || user == null || existingPost.getUserId() != user.getId()) {
			return "redirect:/top";
		}
		//元の画像パスをpostFormに設定
		postForm.setImage_url(existingPost.getImageUrl());
		//入力エラーがあれば編集画面に戻る
		if (bindingResult.hasErrors()) {
			return "posttemp";
		}

		// 元の画像パスを取得
		String imagePath = existingPost.getImageUrl();

		// 新しい画像が選択されている場合のみ保存
		if (postForm.getImageFile() != null
				&& !postForm.getImageFile().isEmpty()) {
			try {
				// 新しい画像を保存して画像パスを取得
				imagePath = saveImage(postForm.getImageFile());

			} catch (IllegalArgumentException e) {
				// 画像形式や拡張子が不正な場合
				bindingResult.rejectValue("imageFile", "image.invalid",
						e.getMessage());

				// エラーメッセージを表示して編集画面に戻る
				return "posttemp";

			} catch (RuntimeException e) {
				// 画像ファイルの保存に失敗した場合
				bindingResult.rejectValue("imageFile", "image.save",
						"画像の保存に失敗しました。");

				// エラーメッセージを表示して編集画面に戻る
				return "posttemp";
			}
		}

		Post post = convertToEntity(postForm);
		//ログインユーザーのIDを設定
		post.setUserId(user.getId());

		post.setImageUrl(imagePath);

		// 投稿情報の更新処理
		try {
			postMapper.update(post);
		} catch (DataAccessException e) {

			// 更新に失敗した場合、新しく保存した画像だけを削除
			// 元の画像は削除せずに保持する
			if (postForm.getImageFile() != null
					&& !postForm.getImageFile().isEmpty()) {
				deleteImage(imagePath);
			}

			// 更新失敗のエラーメッセージを設定
			bindingResult.reject("post.update",
					"投稿の更新に失敗しました。");

			// 入力内容を保持して編集画面に戻る
			return "posttemp";
		}

		//新しい画像に変更した場合のみ旧画像を削除
		if (postForm.getImageFile() != null && !postForm.getImageFile().isEmpty()) {
			deleteImage(existingPost.getImageUrl());
		}
		return "redirect:/posts/" + postForm.getPostId();
	}

	// 削除処理
	@PostMapping("/delete/{id}")
	public String delete(@PathVariable("id") Integer id, @AuthenticationPrincipal UserDetails userDetails) {

		// 1. ログイン中のユーザー名を取得
		String username = userDetails.getUsername();

		// 2. ユーザー名からDBのUser情報（ID入り）を取得
		User loginUser = userRepository.findByUsername(username);

		//削除対象の投稿を取得
		Post post = postMapper.selectById(id);

		//投稿が存在しない、本院でない場合
		if (post == null || loginUser == null || post.getUserId() != loginUser.getId()) {
			return "redirect:/top";
		}
		//DBから投稿を削除
		int deleted = postMapper.delete(id, loginUser.getId());
		//削除に成功した場合のみ画像を削除
		if (deleted > 0) {
			deleteImage(post.getImageUrl());
		}

		return "redirect:/top";
	}

}
