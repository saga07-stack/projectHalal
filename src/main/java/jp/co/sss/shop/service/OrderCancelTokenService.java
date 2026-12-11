package jp.co.sss.shop.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import jp.co.sss.shop.entity.OrderCancelToken;
import jp.co.sss.shop.repository.OrderCancelTokenRepository;

@Service
public class OrderCancelTokenService {

	
	private final OrderCancelTokenRepository repo; 
	
	
	
	
	public OrderCancelTokenService(OrderCancelTokenRepository repo) {
		
		this.repo = repo;
		
	}
	
	public String createToken (Integer orderId) {
	LocalDateTime now  = LocalDateTime.now();	
    
	OrderCancelToken t = new OrderCancelToken();
	
	return"";
	}
	

	
	
	
	
}
