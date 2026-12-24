package jp.co.sss.shop.controller.login;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.form.LoginForm;
import jp.co.sss.shop.repository.OrderItemRepository;

import jp.co.sss.shop.repository.OrderRepository;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.util.Constant;

/**
 * ログイン機能のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class LoginController {

	/**
	 * 会員情報
	 */
	@Autowired
	UserRepository userRepository;

	@Autowired private OrderRepository orderRepository;

	@Autowired private OrderItemRepository orderItemRepository;
	
	
	/**
	 * セッション情報
	 */
	@Autowired
	HttpSession session;

	/**
	 * ログイン処理
	 *
	 * @param form ログインフォーム
	 * @return "login" ログイン画面表示
	 */
	@RequestMapping(path = "/login", method = RequestMethod.GET)
	public String login(@ModelAttribute LoginForm form) {

		// セッション情報を無効にする
		session.invalidate();

		return "login";
	}

	/**
	 * ログイン処理
	 *
	 * @param form ログインフォーム
	 * @param result 入力チェック結果
	 * @return
			一般会員の場合 "redirect:/" トップ画面表示処理
			運用管理者、システム管理者の場合 "redirect:/adminmenu"管理者メニュー表示処理
	 */
	@RequestMapping(path = "/login", method = RequestMethod.POST)
	public String doLogin(@Valid @ModelAttribute LoginForm form, BindingResult result) {

		String returnStr = "login";
		if (result.hasErrors()) {
			// 入力値に誤りがあった場合
			// セッション情報を無効にして、ログイン画面再表示
			session.invalidate();
			returnStr = "login";

		} else {
			//セッションスコープから権限を取り出す
			Integer authority = ((UserBean) session.getAttribute("user")).getAuthority();
			if (authority.intValue() == Constant.AUTH_CLIENT) {
				// 一般会員ログインした場合、トップ画面表示処理にリダイレクト
			
				
				returnStr = "redirect:/";
			} else {

				// 運用管理者、もしくはシステム管理者としてログインした場合、管理者用メニュー画面表示処理にリダイレクト
				returnStr = "redirect:/admin/menu";
			}
		}
		return returnStr;

	}

	/**
	 * 管理者メニュー表示処理
	 *
	 * @return "admin/menu" 管理者メニュー画面表示
	 */
	@RequestMapping(path = "/admin/menu", method = RequestMethod.GET)
	public String showAdminMenu(
			Model model) {

		if(session.getAttribute("user") == null) {
			// セッション情報がない場合、ログイン画面表示処理にリダイレクト
			return "redirect:/login";
		}
		// Sales data admin le matra herna paunchha
		if (((UserBean) session.getAttribute("user")).getAuthority() == Constant.AUTH_CLIENT) {
			return "redirect:/";
		}

		// ---- Sales dashboard data ----
		LocalDate today = LocalDate.now();
		LocalDate monthStart = today.withDayOfMonth(1);
		// Graph ma kati din dekhaune: 6 = aaja + pachillo 6 din
		LocalDate graphStart = today.minusDays(6);

		Map<LocalDate, Long> daily = new LinkedHashMap<>();
		for (LocalDate d = graphStart; !d.isAfter(today); d = d.plusDays(1)) {
			daily.put(d, 0L);
		}

		long todaySales = 0;
		long monthSales = 0;
		LocalDate from = graphStart.isBefore(monthStart) ? graphStart : monthStart;
		for (Object[] row : orderItemRepository.findSalesSince(java.sql.Date.valueOf(from))) {
			LocalDate date = ((java.sql.Date) row[0]).toLocalDate();
			long amount = ((Number) row[1]).longValue();
			if (date.equals(today)) {
				todaySales += amount;
			}
			if (!date.isBefore(monthStart)) {
				monthSales += amount;
			}
			daily.computeIfPresent(date, (key, sum) -> sum + amount);
		}

		model.addAttribute("todaySales", todaySales);
		model.addAttribute("monthSales", monthSales);
		model.addAttribute("totalSales", orderItemRepository.sumTotalSales());
		model.addAttribute("totalOrders", orderRepository.count());
		model.addAttribute("pendingCount", orderRepository.countByStatus("pending"));
		model.addAttribute("dailySales", daily);
		// Graph ko bar ko length nikalna (0 le divide nahos bhanera kamti ma 1)
		model.addAttribute("maxDaily", Math.max(1L, Collections.max(daily.values())));
		// 5 = top kati item dekhaune
		model.addAttribute("topItems", orderItemRepository.findTopItems(PageRequest.of(0, 5)));
		// 管理者用メニュー画面表示
		return "admin/admin_menu";
	}
	

}
