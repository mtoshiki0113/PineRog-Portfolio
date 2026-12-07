package com.example.pinerog.form;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;
@Data
public class LoginForm {

	//ログイン ユーザー名
	//英字始まりで半角英数字、12文字以内、空じゃないこと
	@Size(max=12 ,message =  "12文字以内")
	@Pattern(regexp="^[a-zA-Z][a-zA-Z0-9]*$" ,message = "英字始まり半角英数字")
		@NotBlank(message = "空白なし")
		private String username;
	//エラーメッセージ

		//ログイン パスワード
		//半角英数字混在で、８～12文字以内、空じゃない
	@Size(min=8,max=12 ,message = "8字以上12字以内")
	@Pattern(regexp="(?=.*[0-9])(?=.*[a-zA-Z])[0-9a-zA-Z]+$" ,message = "半角英数字")
		@NotBlank(message = "空白なし")
		private String password;
	//エラーメッセージ
	
	
		
}

