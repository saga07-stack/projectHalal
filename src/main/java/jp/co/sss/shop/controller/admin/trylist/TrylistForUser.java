package jp.co.sss.shop.controller.admin.trylist;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TrylistForUser {

	
@GetMapping("admin/try/list")
public String TryList() {
	
	return "admin/trypages/tryone";
}
	
	
	
}
