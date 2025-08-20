package org.nvictor.vkgroup.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Slf4j
@Service
public class VKService {
	// HTTP-клиент для запросов к VK API
	private final WebClient webClient;

	// Базовый URL VK API (меняется через application.yml)
	@Value("${vk.base-url}")
	private String vkApiBaseUrl;

	// Версия VK API
	@Value("${vk.api.version}")
	private String apiVersion;

	public VKService(WebClient webClient) {
		this.webClient = webClient;
	}


	// Проверяет, состоит ли пользователь в группе VK
	public Boolean isUserGroupMember(Long userId, Long groupId, String serviceToken) {
		String uri = UriComponentsBuilder.fromHttpUrl(vkApiBaseUrl + "/groups.isMember")
				.queryParam("user_id", userId)
				.queryParam("group_id", groupId)
				.queryParam("access_token", serviceToken)
				.queryParam("v", apiVersion)
				.toUriString();
		try {
			// Запрашиваем VK API и получаем ответ в виде Map
			Map<String, Object> responseMap = webClient.get()
					.uri(uri)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
					})
					.block();
			if (responseMap == null) return false;
			// Если VK вернул ошибку — пробрасываем RuntimeException
			Object errorField = responseMap.get("error");
			if (errorField instanceof Map) {
				Map<String, Object> errorMap = (Map<String, Object>) errorField;
				Object errorCode = errorMap.get("error_code");
				Object errorMessage = errorMap.get("error_msg");
				throw new RuntimeException("VK API error groups.isMember: code=" + errorCode + ", msg=" + errorMessage);
			}
			// Ответ может быть числом (1/0) или объектом с полем member
			Object responseField = responseMap.get("response");
			if (responseField instanceof Number) {
				return ((Number) responseField).intValue() == 1;
			}
			if (responseField instanceof Map<?, ?> responseMapObject) {
				Object member = responseMapObject.get("member");
				if (member instanceof Number) {
					return ((Number) member).intValue() == 1;
				}
				if (member instanceof Boolean) {
					return (Boolean) member;
				}
			}
			return false;
		} catch (WebClientResponseException ex) {
			// HTTP-ошибка от VK (например, неверный токен)
			throw new RuntimeException("HTTP error from VK: " + ex.getRawStatusCode() + " " + ex.getResponseBodyAsString());
		}
	}

	// Возвращает базовые данные пользователя VK (имя, фамилия)
	public Map<String, Object> getUser(Long userId, String serviceToken) {
		String uri = UriComponentsBuilder.fromHttpUrl(vkApiBaseUrl + "/users.get")
				.queryParam("user_ids", userId)
				.queryParam("fields", "first_name,last_name")
				.queryParam("access_token", serviceToken)
				.queryParam("v", apiVersion)
				.toUriString();
		try {
			// Запрашиваем VK API и получаем ответ в виде Map
			Map<String, Object> responseMap = webClient.get()
					.uri(uri)
					.retrieve()
					.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
					})
					.block();
			if (responseMap == null) return java.util.Collections.emptyMap();
			// Проверяем поле error
			Object errorField = responseMap.get("error");
			if (errorField instanceof Map) {
				Map<String, Object> errorMap = (Map<String, Object>) errorField;
				Object errorCode = errorMap.get("error_code");
				Object errorMessage = errorMap.get("error_msg");
				throw new RuntimeException("VK API error users.get: code=" + errorCode + ", msg=" + errorMessage);
			}
			// Ищем первый элемент в массиве response
			Object responseField = responseMap.get("response");
			if (responseField instanceof java.util.List<?> responseList && !responseList.isEmpty()) {
				Object userEntry = responseList.get(0);
				if (userEntry instanceof Map<?, ?>) {
					return (Map<String, Object>) userEntry;
				}
			}
			return java.util.Collections.emptyMap();
		} catch (WebClientResponseException ex) {
			// HTTP-ошибка от VK (например, 401/403/429)
			throw new RuntimeException("HTTP error from VK: " + ex.getRawStatusCode() + " " + ex.getResponseBodyAsString());
		}
	}

}

