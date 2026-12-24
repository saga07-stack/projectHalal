package jp.co.sss.shop.controller.admin.Expired;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.repository.ItemRepository;

@Controller
public class ExpiredList {

	@Autowired
	private ItemRepository itemRepository;

	@GetMapping("/admin/expired/list/all")
	public String expiredList(Model model, Pageable pageable) {

		LocalDate today = LocalDate.now();
		// Kati din pachhi expire hune item pani dekhaune (notification jastai 7 din)
		Page<Item> items = itemRepository.findExpiringItems(today.plusDays(7), pageable);

		model.addAttribute("pages", items);
		model.addAttribute("items", items.getContent());
		model.addAttribute("today", today);
		model.addAttribute("url", "/admin/expired/list/all");

		return "admin/expired/list";
	}

}