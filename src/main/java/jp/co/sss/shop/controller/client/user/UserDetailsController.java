package jp.co.sss.shop.controller.client.user;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.UserForm;
import jp.co.sss.shop.repository.UserRepository;

@Controller
public class UserDetailsController {

	private final BCryptPasswordEncoder passwordEncoder;
    @Autowired
	private UserRepository userRepository;


    UserDetailsController(BCryptPasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
	
	
	@GetMapping("client/user/detail")
	public String userDetails(
		Model model,
		HttpSession session
			) {

		

	Optional<User> user = userRepository.findById(((UserBean) session.getAttribute("user")).getId());
		
	if (user.isPresent()) {
			
			UserBean userBean = new UserBean();
		
			userBean.setName(user.get().getName());
			userBean.setEmail(user.get().getEmail());
			userBean.setPostalCode(user.get().getPostalCode());
			userBean.setAddress(user.get().getAddress());
			userBean.setPhoneNumber(user.get().getPhoneNumber());
			
			// 他の必要なプロパティも設定する
			model.addAttribute("userBean", userBean);
			session.setAttribute("userBean", userBean);
		} else {
			// ユーザーが見つからない場合の処理
			return "redirect:/login";
		}
		
	//	session.setAttribute("userBean", user);
		
		
		
		return "client/user/detail";
	}
	
	@PostMapping("client/user/update/input")
	public String userUpdateInput(
			Model model,
            HttpSession session			
			) {
		
		return "redirect:/client/user/update/input/init";
	}
	
	@GetMapping ("client/user/update/input/init")
	public String userUpdateInputInit(
			Model model,
			HttpSession session			
			) {
		
		UserBean userBean = (UserBean) session.getAttribute("userBean");
		
		if(userBean == null) {
			return "redirect:/login";
		}
		
		model.addAttribute("userForm", userBean);
	
		return "client/user/update_input";
	}
	
	@PostMapping("client/user/update/check")
	public String userUpdateCheck( HttpSession session,
			@RequestParam ("email") String email,
			@RequestParam ("password") String password,
			@RequestParam ("name") String name,
			@RequestParam ("postalCode") String postalCode,
			@RequestParam ("address") String address,
			@RequestParam ("phoneNumber") String phoneNumber,
			
			@Valid @ModelAttribute UserForm userForm, BindingResult result, Model model
			) {
		
		System.out.println("trigger from client/user/update/check");
		
		Boolean hasErrors = result.hasErrors();
		hasErrors = false;
		
		Integer userId = ((UserBean) session.getAttribute("user")).getId(); //(live user id )
		User loginUser = userRepository.findById(userId).orElse(null);
		User hasAlreadyUser = userRepository.findByEmail(email); //(email already exist cha ki nai check garna )
  //User hasAlreadyUserAndIdSame = userRepository.findByEmailAndId(email,userId) ;
 	
		if( hasAlreadyUser != null && hasAlreadyUser.getId().equals(userId)    ) { //yedi recent user ra email same ho bhane chordine 
		//	return "redirect:/client/user/update/email";
	
					userForm.setEmail(email);
				userForm.setPassword(password);
				userForm.setName(name);
				userForm.setPostalCode(postalCode);
				userForm.setAddress(address);
				userForm.setPhoneNumber(phoneNumber);
				session.setAttribute("newEmail", email);
				session.setAttribute("updateUserForm", userForm);
				
			return "client/user/update_check";
		
		}else	if(hasAlreadyUser != null) {  // email check bhayo ani found bhayo 
			hasErrors = true;
			if(hasErrors) {
				model.addAttribute("errorMessage", "email is  already exist you can user another email");
				result.hasErrors();
				return "client/user/update_input";
			}	
			}else if(hasAlreadyUser == null)  {
				
				userForm.setEmail(email);
				userForm.setPassword(password);
				userForm.setName(name);
				userForm.setPostalCode(postalCode);
				userForm.setAddress(address);
				userForm.setPhoneNumber(phoneNumber);
				session.setAttribute("newEmail", email);
				session.setAttribute("updateUserForm", userForm);
						return "redirect:/client/user/email/update/input";
			
			
        
				 }
			
	           
		
				
	
	
		return "client/user/update_check";
	
	
	}
	
	
	
	@GetMapping("client/user/email/update/input")
	public String userUpdateEmailInput(
			Model model, HttpSession session ) {

		model.addAttribute("email", session.getAttribute("newEmail"));
    model.addAttribute("userForm", new UserForm());		
		return "client/user/update_email2";
	}
	
	@PostMapping("client/user/update/complete")
	public String getMethodName(
		Model model , HttpSession session 
	) {
		UserForm userForm =(UserForm) session.getAttribute("updateUserForm");

       UserBean userBean = (UserBean) session.getAttribute("user");
	  if(userBean == null){
		return"redirect:/login";
	  }
	
	    User user = userRepository.findByIdAndDeleteFlag(userBean.getId(), 0);
		LocalDate date = LocalDate.now();
        user.setEmail(userForm.getEmail());
		user.setAddress(userForm.getAddress());
		user.setName(userForm.getName());
		user.setPhoneNumber(userForm.getPhoneNumber());
		user.setPostalCode(userForm.getPostalCode());
		user.setPassword(passwordEncoder.encode(userForm.getPassword()));


		user.setUpdatedDate(date);
		userRepository.save(user);
	
		return"client/user/update_complete";
	}
	
	
}
