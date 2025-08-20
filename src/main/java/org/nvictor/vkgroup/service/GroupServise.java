package org.nvictor.vkgroup.service;

import lombok.extern.slf4j.Slf4j;
import org.nvictor.vkgroup.web.dto.request.UserGroupRequest;
import org.nvictor.vkgroup.web.dto.response.UserGroupResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class GroupServise {
	private final VKService vkService;

	public GroupServise(VKService vkService) {
		this.vkService = vkService;
	}

	public Mono<ResponseEntity<Object>> userGroup(String serviceToken,
												  UserGroupRequest request) {
		try {
			// Получаем пользователя и проверяем членство
			Map<String, Object> user = vkService.getUser(request.getUser_id(), serviceToken);
			boolean isMember = vkService.isUserGroupMember(request.getUser_id(), request.getGroup_id(), serviceToken);
			String firstName = String.valueOf(user.getOrDefault("first_name", ""));
			String lastName = String.valueOf(user.getOrDefault("last_name", ""));
			// Формируем ответ
			UserGroupResponse resp = UserGroupResponse.builder()
					.first_name(firstName)
					.last_name(lastName)
					.middle_name("")
					.member(isMember)
					.build();
			return Mono.just(ResponseEntity.ok(resp));
		} catch (Exception ex) {
			// Ошибку VK отдаём как 502 с сообщением
			Map<String, Object> body = new HashMap<>();
			body.put("error", "vk_api_error");
			body.put("message", ex.getMessage());
			return Mono.just(ResponseEntity.status(502).body(body));
		}
	}
}
