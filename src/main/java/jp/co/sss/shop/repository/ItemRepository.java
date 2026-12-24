package jp.co.sss.shop.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jp.co.sss.shop.RestControllerDTO.ItemDto;
import jp.co.sss.shop.entity.Item;

/**
 * itemsテーブル用リポジトリ
 *
 * @author System Shared
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Integer> {

	/**
	 * 商品情報を登録日付順に取得 管理者機能で利用
	 * @param deleteFlag 削除フラグ
	 * @param pageable ページング情報
	 * @return 商品エンティティのページオブジェクト
	 */
	@Query("SELECT i FROM Item i INNER JOIN i.category c WHERE i.deleteFlag =:deleteFlag ORDER BY i.insertDate DESC,i.id DESC")
	Page<Item> findByDeleteFlagOrderByInsertDateDescPage(
	        @Param(value = "deleteFlag") int deleteFlag, Pageable pageable);

	/**
	 * 商品IDと削除フラグを条件に検索（管理者機能で利用）
	 * @param id 商品ID
	 * @param deleteFlag 削除フラグ
	 * @return 商品エンティティ
	 */
	public Item findByIdAndDeleteFlag(Integer id, int deleteFlag);

	/**
	 * 商品名と削除フラグを条件に検索 (ItemValidatorで利用)
	 * @param name 商品名
	 * @param notDeleted 削除フラグ
	 * @return 商品エンティティ
	 */
	public Item findByNameAndDeleteFlag(String name, int notDeleted);
	
	
	List<Item> findByNameContainingAndDeleteFlag(String name, int notDeleted);

	@Query("SELECT i FROM Item i WHERE i.stock <= 5 AND i.deleteFlag = 0 ORDER BY i.insertDate DESC ")
	List <Item> findByStockLessThenFiveAndDeleteFlagOrderByInsertDateDesc();

	List<Item> findByDeleteFlagNot(int i);
	
	@Query("SELECT i FROM Item i WHERE i.deleteFlag <> 1 " +
		       "AND i.dateExpired IS NOT NULL " +
		       "AND i.dateExpired <= :limitDate")
		List<Item> findExpiringItems(@Param("limitDate") LocalDate limitDate);

	/* Expired list page (paging sahit). Purano expiry date pahile aaunchha. */
	@Query("SELECT i FROM Item i WHERE i.deleteFlag <> 1 " +
			"AND i.dateExpired IS NOT NULL " +
			"AND i.dateExpired <= :limitDate " +
			"ORDER BY i.dateExpired, i.id")
	org.springframework.data.domain.Page<Item> findExpiringItems(@Param("limitDate") LocalDate limitDate,
			org.springframework.data.domain.Pageable pageable);


	List<Item> findByCategoryIdAndDeleteFlagOrderByInsertDateDescIdDesc(int categoryId,
			int i);
	
//	@Query ("select i from Item i where i.deleteFlag = 0 and i.name like %:keyword%")
//	List<Item> findByNameContainingAndDeleteFlags(String keyword, int notD);
	
	List<Item> findAllByCategoryId(int categoryId);
	
	@Query("select i from Item i where i.deleteFlag = 0 and i.category.id = :categoryId")
	List<Item> findItemsByCategoryId(@Param("categoryId") Integer categoryId);
//	
}
