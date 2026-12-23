package jp.co.sss.shop.repository;

import java.sql.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.co.sss.shop.entity.OrderItem;

/**
 * order_itemsテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

	//List<OrderItem> findByUserIdAndDeleteFlagOrderByOrderDateDesc(String userBean, int i);

//@Query("""
//		select o from OrderItem o where o.order = :orderId
//		"""
//		 )
//List<OrderItem> findByIdOrderId(@Param("orderId") Integer orderId);
//	
List<OrderItem>findByOrderId(Integer orderId);

@Query("select o from OrderItem o where o.order.Id = :orderId")
List<OrderItem> findByOrderIdQuery(@Param("orderId") Integer orderId);

// ---- Admin sales dashboard ----
// Cancel bhayeko order ganna hudaina (cancelFlag = 0 matra). Sales ko rule change garna yahi WHERE change garne.

// [order date, amount] : aaja / yo mahina / pachillo 7 din ko sales
@Query("select o.insertDate, oi.price * oi.quantity from OrderItem oi join oi.order o "
		+ "where coalesce(o.cancelFlag, 0) = 0 and o.insertDate >= :from")
List<Object[]> findSalesSince(@Param("from") Date from);

// Jamma sales
@Query("select coalesce(sum(oi.price * oi.quantity), 0) from OrderItem oi join oi.order o "
		+ "where coalesce(o.cancelFlag, 0) = 0")
Long sumTotalSales();

// [item name, bikeko quantity] : dherai bikne item
@Query("select oi.item.name, sum(oi.quantity) from OrderItem oi join oi.order o "
		+ "where coalesce(o.cancelFlag, 0) = 0 group by oi.item.name order by sum(oi.quantity) desc")
List<Object[]> findTopItems(Pageable pageable);




}
