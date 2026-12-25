package jp.co.sss.shop.controller.client.item;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;


import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.repository.CategoryRepository;
import jp.co.sss.shop.repository.ItemRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * 商品管理 一覧表示機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientItemShowController {
	/**
	 * 商品情報
	 */
	@Autowired
	ItemRepository itemRepository;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;
	
	@Autowired
	private CategoryRepository categoryRepository;
	
	/**
	 * トップ画面 表示処理
	 *
	 * @param model    Viewとの値受渡し
	 * @return "index" トップ画面
	 */
	@RequestMapping(path = "/" , method = { RequestMethod.GET, RequestMethod.POST })
	public String index(Model model) {
	
		return "index";
	}
	
	
	@GetMapping("/items/category/list/all/{categoryId}")
	public String showAllItemByCategory(
			Model model ,
			@PathVariable("categoryId") Integer categoryId) {
		// naya item pahila
		List<Item> items = itemRepository.findByCategoryIdAndDeleteFlagOrderByInsertDateDescIdDesc(
				categoryId, Constant.NOT_DELETED);
		
		model.addAttribute("items", items);
		// page ko heading ra category chips ko lagi
		model.addAttribute("currentCategory",
				categoryRepository.findByIdAndDeleteFlag(categoryId, Constant.NOT_DELETED));
		model.addAttribute("categories",
				categoryRepository.findByDeleteFlagOrderByInsertDateDescIdDesc(Constant.NOT_DELETED));
		return "client/category/list";
	}
}
