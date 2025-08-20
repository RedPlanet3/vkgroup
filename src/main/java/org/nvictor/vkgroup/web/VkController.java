package org.nvictor.vkgroup.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.nvictor.vkgroup.service.GroupServise;
import org.nvictor.vkgroup.web.dto.request.UserGroupRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/vk")
//@RequiredArgsConstructor
public class VkController {

	private final GroupServise groupServise;

	public VkController(GroupServise groupServise) {
		this.groupServise = groupServise;
	}

	@Operation(summary = "Проверка членства пользователя в группе VK",
			description = "Принимает заголовок vk_service_token и JSON с user_id, group_id. Возвращает ФИО и признак membership.",
			responses = {
					@ApiResponse(responseCode = "200", description = "Успех",
							content = @Content(schema = @Schema(implementation = org.nvictor.vkgroup.web.dto.response.UserGroupResponse.class))),
					@ApiResponse(responseCode = "400", description = "Ошибка валидации",
							content = @Content(schema = @Schema(example = "{\"error\":\"validation_error\",\"fields\":{}}"))),
					@ApiResponse(responseCode = "502", description = "Ошибка VK API",
							content = @Content(schema = @Schema(example = "{\"error\":\"vk_api_error\",\"method\":\"groups.isMember\"}")))
			})
	// Эндпоинт: принимает токен и идентификаторы, возвращает ФИО и признак членства
	@PostMapping("/user-group")
	public Mono<ResponseEntity<Object>> userGroup(
			@RequestHeader("vk_service_token") String serviceToken,
			@Valid @RequestBody UserGroupRequest request) {
		return groupServise.userGroup(serviceToken, request);
	}
}


