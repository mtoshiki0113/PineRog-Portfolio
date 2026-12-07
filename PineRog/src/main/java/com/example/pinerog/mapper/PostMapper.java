package com.example.pinerog.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.pinerog.entity.Post;

@Mapper
public interface PostMapper {
    List<Post> selectAll();
    Post selectById(@Param("id") Integer id);
    void insertToPost(Post post);
    void update(Post post);
    int delete(@Param("id") Integer id, @Param("userId") Integer userId);
    
}