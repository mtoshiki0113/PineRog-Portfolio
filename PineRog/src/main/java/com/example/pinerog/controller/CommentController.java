package com.example.pinerog.controller;

import java.security.Principal;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.pinerog.entity.User;
import com.example.pinerog.form.CommentForm;
import com.example.pinerog.mapper.CommentMapper;
import com.example.pinerog.mapper.PostMapper;
import com.example.pinerog.mapper.UserRepository;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {
	private final CommentMapper commentMapper;
	private final UserRepository userRepository;
	private final PostMapper postMapper;

	//コメント投稿
	@PostMapping("/create")
	public String create(@Valid @ModelAttribute CommentForm commentform,
			BindingResult result, Principal principal, RedirectAttributes redirectAttributes) {

		//投稿IDがない場合
		if (commentform.getPostid() == null) {
			return "redirect:/top";
		}
		//投稿が存在するか確認
		if (postMapper.selectById(commentform.getPostid()) == null) {
			return "redirect:/top";
		}

		//入力チェック
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute(
					//エラーメッセージ
					"commentError", "コメントは1文字以上200文字以内で入力してください");

			//入力したコメントを保持
			redirectAttributes.addFlashAttribute(
					"inputComment", commentform.getComment());

			//投稿詳細画面に戻る
			return "redirect:/posts/" + commentform.getPostid();
		}

		//ユーザー名を取得
		String username = principal.getName();

		//ユーザー名からユーザー情報を取得
		User user = userRepository.findByUsername(username);

		//コメントをDBに登録
		commentMapper.insert(commentform.getPostid(), user.getId(), commentform.getComment());

		//投稿詳細画面に戻る
		return "redirect:/posts/" + commentform.getPostid();

	}

}
