package jp.co.sss.shop.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
	 t.setOrderId(orderId);
     t.setToken(UUID.randomUUID().toString());
     t.setCreatedAt(now);
     t.setExpiresAt(now.plusDays(1));
     t.setUsed(false);
     return repo.save(t).getToken();
	}
	
	public Optional<OrderCancelToken> findValid(String token) {
        return repo.findByToken(token)
                .filter(t -> !t.isUsed())
                .filter(t -> t.getExpiresAt().isAfter(LocalDateTime.now()));
    }
	
	
	  /*@Transactional public boolean consume(String token) {
		  return
	  repo.markAsUsed(token, LocalDateTime.now()) == 1;
	  
	  
	  
	  }*/
	 
	
	
}
