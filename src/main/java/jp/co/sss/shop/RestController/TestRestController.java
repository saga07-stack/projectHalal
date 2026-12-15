package jp.co.sss.shop.RestController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.RestControllerDTO.UserDTO;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.service.UserSearchService;

@RestController
@RequestMapping("/admin/")
public class TestRestController {

	 private final UserSearchService service;

	    public TestRestController(UserSearchService service) {
	        this.service = service;
	    }

	    @GetMapping("/try/user/list")
	    public ResponseEntity<?> search(@RequestParam String keyword, HttpSession session) {
	        UserBean loginUser = (UserBean) session.getAttribute("user");
	        if (loginUser == null || loginUser.getAuthority() > 1) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	        }
	        return ResponseEntity.ok(service.search(keyword));
	    }
	
	
}
