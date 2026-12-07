package com.example.pinerog.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity

public class SecurityConfig {
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http)
			throws Exception {
		http
				//HTTPリクエストに対するセキュリティ設定
				.authorizeHttpRequests(authz -> authz
						
						 //エラー処理へのアクセスを許可
				        .dispatcherTypeMatchers(DispatcherType.ERROR)
				        .permitAll()
						
						//ログイン必須のページ(編集用ページも追記予定
						.requestMatchers("/comment/create","/posts/delete/**","/posts/create","/posts/edit","/posts/edit/**")
						.authenticated()
						
						// 誰でもアクセス可能なページ
						.requestMatchers("/", "/top", "/top/search_results", 
								"/users/logintop", "/users/userstop","/users/create",
								"/posts", "/posts/*", "/css/**", "/js/**", "/images/**","/error")
						.permitAll()
						
						//その他のページはログイン必須
						.anyRequest().authenticated())

				//フォームベースｎログイン設定
				.formLogin(form -> form
						//カスタムログインページのURLを指定
						.loginPage("/users/logintop")
						//ログイン処理を行うURL
						.loginProcessingUrl("/users/login")
						//HTMLのユーザー名入力欄のname属性
						.usernameParameter("username")
						//HTMLのパスワード入力欄のname属性
						.passwordParameter("password")
						//ログイン成功時にリダイレクト先を指定
						.defaultSuccessUrl("/top",true)
						//ログイン失敗時のリダイレクト先を指定
						.failureUrl("/users/logintop?error")
						//ログイン関連URLへのアクセスを許可
						.permitAll()
						)

				//ログアウト設定
				.logout(logout -> logout
						//ログアウトを処理するURL
						.logoutUrl("/logout")
						//ログアウト成功後はTOPへ
						.logoutSuccessUrl("/top")
						//ログアウト時にセッションを無効にする
						.invalidateHttpSession(true)
						//ログアウト時にCookieを削除する
						.deleteCookies("JSESSIONID")
						//ログアウトへのアクセスを許可
						.permitAll()
						);
		return http.build();
	}
	
    

}
