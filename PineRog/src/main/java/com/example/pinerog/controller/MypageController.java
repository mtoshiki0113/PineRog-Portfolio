package com.example.pinerog.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.pinerog.entity.Comment;
import com.example.pinerog.entity.Post;
import com.example.pinerog.entity.User;
import com.example.pinerog.mapper.UserRepository;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MypageController {

	// Repository
	private final UserRepository userRepository;

	// マイページ表示
	@GetMapping("/mypage")
	public String mypage(
			@RequestParam(defaultValue = "posts") String tab,
			Principal principal,
			Model model) {

		// ① ログイン確認
		if (principal == null) {
			return "redirect:/users/logintop";
		}

		// ② ログイン中のユーザー情報を取得
		User loginUser = userRepository.findByUsername(principal.getName());

		if (loginUser == null) {
			return "redirect:/users/logintop";
		}

		// ③ ログインユーザーのIDを取得
		Integer userId = loginUser.getId();

		// ④ ユーザー情報を画面に渡す
		model.addAttribute("loginUser", loginUser);
		model.addAttribute("loginUserId", userId);

		// ⑤ 自分の投稿を取得
		List<Post> posts = userRepository.findByUserId(userId);

		model.addAttribute("posts", posts);

		// ⑥ 自分のコメントを取得
		List<Comment> comments = userRepository.findCommentsByUserId(userId);

		model.addAttribute("comments", comments);

		// ⑦ 投稿件数を取得
		long postCount = userRepository.countPostsByUserId(userId);

		model.addAttribute("postCount", postCount);

		// ⑧ コメント件数を取得
		long commentCount = userRepository.countCommentsByUserId(userId);

		model.addAttribute("commentCount", commentCount);

		//tabに想定外の入力がされないように判定
		if (!"comments".equals(tab)) {
			tab = "posts";
		}

		// ⑨ 選択中のタブを画面に渡す
		model.addAttribute("tab", tab);

		// ⑩ マイページ画面を表示
		return "users/MypageDesign";
	}
}