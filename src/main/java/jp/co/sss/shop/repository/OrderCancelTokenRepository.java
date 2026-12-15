package jp.co.sss.shop.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.co.sss.shop.entity.OrderCancelToken;

public interface OrderCancelTokenRepository extends JpaRepository<OrderCancelToken, Integer> {

	 Optional<OrderCancelToken> findByToken(String token);
	
	
		
	 /* @Modifying
		  
		  @Query("UPDATE OrderCancelToken t SET t.used = true, t.usedAt = :now WHERE t.token = :token AND"
		  + "t.used = false AND t.expiresAt > :now ") int markAsUsed(@Param("token")
		  String token, @Param("now") LocalDateTime now);
		 */
	
	
}
