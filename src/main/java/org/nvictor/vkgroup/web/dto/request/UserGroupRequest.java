package org.nvictor.vkgroup.web.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserGroupRequest {
	@NotNull(message = "user_id is required")
	@Min(value = 1, message = "user_id must be positive")
	private Long user_id;

	@NotNull(message = "group_id is required")
	@Min(value = 1, message = "group_id must be positive")
	private Long group_id;
}


