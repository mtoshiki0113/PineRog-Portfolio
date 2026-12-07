package com.example.pinerog.config;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.pinerog.entity.User;
import com.example.pinerog.mapper.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username)
			throws UsernameNotFoundException {
		//DBからユーザー情報を入力されたユーザー名で取得
		User user=userRepository.findByUsername(username);
		
		//ユーザーが見つからない場合
		if(user==null) {
			throw new UsernameNotFoundException("ユーザーが見つかりません");
		}
		//Spring Security用のユーザー情報を返す
		return 	org.springframework.security.core.userdetails.User
					.withUsername(user.getUsername())
					.password(user.getPassword())
					.roles("USER")
					.build();
	}

}
