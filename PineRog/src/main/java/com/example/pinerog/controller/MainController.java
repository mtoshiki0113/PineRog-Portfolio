package com.example.pinerog.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.pinerog.mapper.MainMapper;

import lombok.RequiredArgsConstructor;

/*
 * Main:コントローラ
 */
@Controller
@RequiredArgsConstructor

public class MainController {

	//Mapperを呼び出す
	private final MainMapper mainMapper;

	// ルートURLからTOP画面へ遷移
	@GetMapping("/")
	public String index() {
		return "redirect:/top";
	}

	/*
	 * top画面を表示する
	 */
	@GetMapping("/top")
	public String top(Model model) {
		//おすすめ食レポを取得(ランダムに食レポを3件取得)
		List<Map<String, Object>> randomReviews = mainMapper.selectRandomReviews();

		//取得したデータをHTMLに渡す
		model.addAttribute("randomReviews", randomReviews);

		//top.htmlを取得

		return "main/top";
	}

	/*
	 * 検索結果を表示する
	 */
	@GetMapping("/top/search_results")
	public String search(

			//	フリーワードを受け取る
			@RequestParam(value = "freeword", defaultValue = "") String freeword,

			//エリアを受け取る
			@RequestParam(value = "area", defaultValue = "") String area,

			//ジャンルを受け取る
			@RequestParam(value = "genre", defaultValue = "") String genre,

			//評価を受け取る
			@RequestParam(value = "rating", defaultValue = "") String evaluation,

			//並び替え条件
			@RequestParam(value = "evaluationSort", defaultValue = "") String evaluationSort,

			Model model) {

		//評価の入力値をチェック
		if (!evaluation.matches("[1-5]")) {
			evaluation = "";
		}

		//並び替え条件をチェック
		if (!"ASC".equals(evaluationSort) && !"DESC".equals(evaluationSort)) {
			evaluationSort = "";
		}

		//Mapperを呼び出して検索結果を取得する
		List<Map<String, Object>> results = mainMapper.searchAll(freeword, area, genre, evaluation, evaluationSort);

		//検索条件をHTMLに渡す
		model.addAttribute("freeword", freeword);
		model.addAttribute("area", area);
		model.addAttribute("genre", genre);
		model.addAttribute("rating", evaluation);
		model.addAttribute("evaluationSort", evaluationSort);
		model.addAttribute("results", results);

		//検索結果を表示する
		return "main/Search_results";

	}

}
