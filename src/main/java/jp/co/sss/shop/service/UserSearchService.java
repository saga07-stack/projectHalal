package jp.co.sss.shop.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.sss.shop.RestControllerDTO.UserDTO;
import jp.co.sss.shop.repository.UserRepository;

@Service
public class UserSearchService {

	 private final UserRepository userRepository;

	    public UserSearchService(UserRepository userRepository) {
	        this.userRepository = userRepository;
	    }

	    @Transactional(readOnly = true)
	    public List<UserDTO> search(String keyword) {
	        String kw = keyword == null ? "" : keyword.trim();
	        if (kw.length() < 2) {
	            return List.of();          // 1 akshar ma search nagarne
	        }
	        return userRepository.searchCustomers(kw, PageRequest.of(0, 50))
	                .stream()
	                .map(u -> new UserDTO(u.getName(), u.getEmail(), u.getId()))
	                .toList();
	    }
	}
	

