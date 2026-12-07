package com.example.pinerog.controller;


import jakarta.validation.Valid;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.pinerog.entity.User;
import com.example.pinerog.form.LoginForm;
import com.example.pinerog.mapper.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/users") 
public class UserController {

	private final UserRepository userMapper;
	private final PasswordEncoder passwordEncoder;

	//ログイン画面表示
	@GetMapping("/logintop")
	public String showLogin(@ModelAttribute LoginForm form, Model model) {
		model.addAttribute("mode", "login");
		//templatesフォルダ配下のlogin.htmlに遷移
		return "users/login";
	}
	
	//ユーザー新規登録画面
	@GetMapping("/userstop")
	public String showRegister(@ModelAttribute LoginForm form,Model model) {
		model.addAttribute("mode", "signup");
		return "users/signup";
	}

	//ユーザー新規登録＆ユーザー名重複チェック
	@PostMapping("/create")
	public String create(@Valid @ModelAttribute("loginForm") LoginForm form,
								BindingResult result, Model model) {
		
		//入力チェック
		if(result.hasErrors()) {
			model.addAttribute("mode","signup");
			return "users/signup";
		}
		
		//Formの情報をEntityに移す
		User user=new User();
		user.setUsername(form.getUsername());
		user.setPassword(form.getPassword());
		
		//画面から送られてきたユーザー名で、データベースを検索する
		User existingUser = userMapper.findByUsername(user.getUsername());
		
		//もしデータベースに見つかった場合(すでに誰かが使っている)
		if(existingUser != null) {
			
			//画面にエラーメッセージを渡す
			model.addAttribute("error", "このユーザー名は既に登録されています");
			model.addAttribute("mode", "signup");
			
			//登録を中止して、新規登録に戻る
			return "users/signup";
		}
		//重複していなければパスワードをハッシュ化する
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		
		//ハッシュ化したパスワードをデータベースに保存する
		userMapper.insertToUser(user);
		
		//登録成功
		return "redirect:/users/logintop";
	}
	

	
		
	}

