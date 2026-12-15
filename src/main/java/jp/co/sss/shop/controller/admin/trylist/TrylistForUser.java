package jp.co.sss.shop.controller.admin.trylist;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.repository.UserRepository;

@Controller
public class TrylistForUser {

	@Autowired private UserRepository userRepository;
	
@GetMapping("admin/try/list")
public String TryList(
		Model model) {
	
	List<User> userList = userRepository.searchCustomers("s",null);
	
	model.addAttribute("userList", userList.size());

	
	
	
	return "admin/trypages/tryone";
}
	
	
	
}
