package jp.co.sss.shop.controller.client.order;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.entity.OrderInquiries;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.repository.OrderInquiriesRepository;
import jp.co.sss.shop.repository.OrderRepository;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.service.EmailService;

@Controller
public class CancleOrderController {
    @Autowired private UserRepository userRepository;
	@Autowired private OrderInquiriesRepository oIRepository; 
	@Autowired private OrderRepository oRepo;
	@Autowired private EmailService mailService;
	@RequestMapping(path = "cancel/order/input/form", method = { RequestMethod.POST})
	public String cancleOrderProcess(
			//@PathVariable(name = "orderNumber", required = false) Integer orderId,
			@RequestParam("orderNumber" ) Integer orderId,
			Model  model ,
			HttpSession session
			) {
		UserBean user = (UserBean) session.getAttribute("user");
		
		Order order = oRepo.findById(orderId).orElse(null); // 
		
		if(order.getUser().getId().equals(user.getId() )) {
			model.addAttribute("orderNumber", orderId);
			model.addAttribute("orderId", orderId);
			System.out.println("orderId : " + orderId);
			session.setAttribute("orderId", orderId);
			return "redirect:/cancel/order/input/form";
	
			
		}else {
			
			return "redirect:/";
		}
		
		
		
		
		
		
			}
	
	
	@RequestMapping(path="cancel/order/input/form" , method = RequestMethod.GET)
	public String cancelOrderProcessInputForm( 
			Model model ,
			HttpSession session ) {
		 model.addAttribute("orderId", session.getAttribute("orderId"));
		 System.out.println("orderId : " + session.getAttribute("orderId"));
		return "client/order/cancleOrderInputForm";
	}
	
	@RequestMapping(path ="client/order/cancel/confirmation", method = {RequestMethod.GET, RequestMethod.POST})
	public String cancelOrderConfirmation(
			@RequestParam (name = "reasons", required = false) List<String> reasons ,
			@RequestParam (name ="note", required = false ) String note,
			
			Model model,
			HttpSession session
			) throws Exception {
		session.setAttribute("reasons", reasons);
		session.setAttribute("note", note);
		
		System.out.println("note : " + note);
		Boolean errorFlag = false; 
		if(reasons == null || reasons.isEmpty() ) {
			errorFlag = true;
			model.addAttribute("error", "Please Select One Of The Reason Below To Process The Cancel" );
			return "client/order/cancleOrderInputForm";
		}else  {
			for(String reason : reasons) {
				if(reason.equalsIgnoreCase("Other") && note.trim().isEmpty() ) {
					errorFlag = true;
					model.addAttribute("error", "You Have Select The Other Options So Please Provide The Reason For The Cancel");
					
				return "client/order/cancleOrderInputForm";
				}
			}
		} {
		for(String reason : reasons) {
			
			model.addAttribute("reasons", reason);
		}
			
		}
  
		System.out.println("orderid :" + session.getAttribute("orderId"));
		return "client/order/orderCancelConfirmation";
	}
	
	@RequestMapping(value = "/client/order/cancel/request/send", method = {RequestMethod.GET, RequestMethod.POST})
    public String sendCancelRequest(
         HttpSession session    		
    		)	{
 
		session.getAttribute("orderId");
		Integer orderId = (Integer) session.getAttribute("orderId");
		
		Order order = oRepo.findById(orderId).orElse(null);
		order.setStatus("cancelled Requested");
		order.setCancelFlag(1);
	  Date currentDate = new Date();
		oRepo.save(order);
		OrderInquiries orderInquiries = new OrderInquiries();
		orderInquiries.setOrderId(orderId);
		orderInquiries.setCustomerName(order.getName());
		orderInquiries.setCancelStatus(1);
		orderInquiries.setInquiryCode("CNCL" + orderId);
		orderInquiries.setUsedFlag(0);
		orderInquiries.setSentBy(1);
		orderInquiries.setSentAt(currentDate);
		orderInquiries.setMemo(session.getAttribute("reason"));
		
		oIRepository.save(orderInquiries);
		System.out.println("reason : " + session.getAttribute("reasons"));
		
		System.out.println("user email : " + order.getUser().getEmail());
		String userName = order.getUser().getName();
		mailService.cancelRequestMail(order.getUser().getEmail(), orderId,userName, session.getAttribute("reasons").toString(), session.getAttribute("note").toString());
		
		List <User> user = userRepository.findByAuthorityAndDeleteFlag();
		
		for (User admin : user) {
			
			mailService.cancelRequestMailForAdmin(admin.getEmail(),orderId, userName, session.getAttribute("reasons").toString(), session.getAttribute("note").toString());
		}
		
		
		
		
		session.removeAttribute("cancelOrderNumber");
		session.removeAttribute("orderId");
		return "client/order/cancelRequestComplete";
	}
	
	
}
