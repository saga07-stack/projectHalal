package jp.co.sss.shop.controller.client.order;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.bean.BasketBean;
import jp.co.sss.shop.bean.OrderBean;
import jp.co.sss.shop.bean.OrderItemBean;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.entity.OrderInquiries;
import jp.co.sss.shop.entity.OrderItem;
import jp.co.sss.shop.repository.OrderInquiriesRepository;
import jp.co.sss.shop.repository.OrderItemRepository;
import jp.co.sss.shop.repository.OrderRepository;
import jp.co.sss.shop.repository.UserRepository;

@Controller
public class UserOrderHistoryController {

	@Autowired
	private OrderItemRepository orderItemRepository;

	@Autowired
	private OrderRepository orderRepository;
	
	@Autowired private UserRepository userRepository;
 
    @Autowired private OrderInquiriesRepository oIR;
	
	@GetMapping("/client/order/list")
	public String orderList(HttpSession session, Model model) {
	    UserBean user = (UserBean) session.getAttribute("user");
	    
	    if(user == null) {
	    	
	    	return "redirect:/login";
	    }
	    System.out.println("user : " + user.getId());
	//    List<Order> orders = orderRepository.findByUserIdPendingFirst(user.getId());
	    //List<Order> orders = orderRepository.findByIdAndCancelFlagNot(user.getId());
	    List<Order> orders = orderRepository.findByUserId(user.getId());
	    
	    System.out.println(orders.size());
	    
	   List <Order > cancelledOrders = orderRepository.findByUserIdAndCancelFlag(user.getId());
	    Boolean isnull = false;
	    Boolean isCancelledNull = false;
	    if (cancelledOrders.isEmpty()){
	    	isCancelledNull = true;
	        model.addAttribute("message", "Your Order history is empty.");
	    	model.addAttribute("isCancelledNull", isCancelledNull);
	    	
	    	
	    }else{
	    	List<OrderBean> cancelOrderBeans = new ArrayList<>();
	    	List<OrderBean> orderBeans = new ArrayList<>();
	    	for(Order order :orders) {
	    		OrderBean orderBean = new OrderBean();
	    		orderBean.setId(order.getId());
    			orderBean.setInsertDate(order.getInsertDate().toString());
    			orderBean.setStatus(order.getStatus());
	    		orderBean.setCancelFlag(order.getCancelFlag());
	    		
	    		if(order.getCancelFlag() >=1) {
	    			
	    			cancelOrderBeans.add(orderBean);
	    			
	    		}else {
	    			orderBeans.add(orderBean);
	    		}
	    		
	    		model.addAttribute("orders", orderBeans);
	    		
	    		model.addAttribute("cancelledOrders", cancelOrderBeans);
	    	}
	    	if(cancelledOrders.isEmpty()) {
	    		isnull = true;
		        model.addAttribute("message", "Your Order history is empty.");
		    	model.addAttribute("isnull", isnull);
	    	}
	  
	    	
	    	
	    	
	    }
	    
	    
	    
	    
	    return "client/basket/basket";
	}   

	@PostMapping("/client/order/detail") 
	public String orderDetail(
			@RequestParam("id") Integer orderId,
			Model model,
		HttpSession session
			) {
		//Order order = orderRepository.findById(orderId).orElse(null);
		 UserBean user = (UserBean) session.getAttribute("user");
		    
		    if(user == null) {
		    	
		    	return "redirect:/login";
		    }
		
		Boolean processing = false;
		Boolean cancelled = false;
	    List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);
	   Order orders = orderRepository.findById(orderId).orElse(null);
	   String orderStatus;
	   Boolean cancelStatus = false;

	   if(orders.getStatus().equalsIgnoreCase("cancelled") || orders.getCancelFlag() != 0) {
        
		   cancelled = true;
            processing= false;
	    	model.addAttribute("cancelled", cancelled);
	   
		   
	    	
	    }else {
	    	cancelStatus = true;
	    	cancelled = false;
	    	processing = true;
	    	model.addAttribute("processing", processing);
	    }
	    
	    switch (orders.getStatus()) {
	        case "out for delivery":
	            orderStatus = "out_for_delivery";
	            break;
	        case "delivered":
	            orderStatus = "delivered";
	            break;
	        case "cancelled":
	        orderStatus = "";
	        	cancelStatus = false;
	        	break;
	        default: // pending ra aru sabai
	            orderStatus = "processing";
	          
	    }
	        
	 OrderInquiries oI = oIR.findByOrderId(orderId).orElse(null);
	    
	    Boolean trackingDetails = true;
	    if(oI == null) {
	    	trackingDetails = false;
	    	model.addAttribute("trackingDetails", trackingDetails);
	    	
	    }else
	    
	    if(oI.getInquiryCode().trim().equals(null)) {
	    	 
	    	trackingDetails = false;
	    	model.addAttribute("trackingDetails", trackingDetails);
	    }else  {
	    	trackingDetails = true;
	    	model.addAttribute("trackingDetails", trackingDetails);
	    }
	    model.addAttribute("cancelStatus", orders.getCancelFlag());
	    model.addAttribute("isCancelStatus", cancelStatus);
	    model.addAttribute("orderStatus", orderStatus);
        model.addAttribute("orderNumber", orderId);
			model.addAttribute("orderItems", orderItems);
		
		return"client/basket/details";
	}
	
	
}
