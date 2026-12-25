package jp.co.sss.shop.RestController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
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
import jp.co.sss.shop.util.Constant;

@RestController
@RequestMapping("/admin/")
public class TestRestController {
        
	@Autowired private UserRepository userRepository;
	 private final UserSearchService service;

	    public TestRestController(UserSearchService service) {
	        this.service = service;
	    }

	    @GetMapping("/users/list")
	    public ResponseEntity<?> search(HttpSession session) {
	        UserBean loginUser = (UserBean) session.getAttribute("user");
	        if (loginUser == null || loginUser.getAuthority() > 1) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	        }
	        else {
	        	// list page jastai: delete nabhayeka ra aafno authority le herna milne user matra
	        	List<UserDTO> users = userRepository.findUsersListOrderByInsertDate(
	        			Constant.NOT_DELETED, loginUser.getAuthority(), Pageable.unpaged()).stream()
	        	.map(user -> new UserDTO(user.getName(), user.getEmail(), user.getId())).toList();
	        	return ResponseEntity.ok(users);
	        }
	    }
	
	
}
