package com.example.pinerog.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;
@Data

public class CommentForm {
	@NotNull
	private Integer postid;
	
	//コメント本文
	@NotBlank
	@Size(max=200)
	private String comment;
		
}
