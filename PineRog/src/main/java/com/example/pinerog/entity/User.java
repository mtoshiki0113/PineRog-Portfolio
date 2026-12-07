package com.example.pinerog.entity;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class User {
	
	//ユーザーID
	private Integer id;
	//ユーザー名
	private String username;
	
	//パスワード
	private String password;
	
	//日付
	private LocalDate createdAt;
	

}
