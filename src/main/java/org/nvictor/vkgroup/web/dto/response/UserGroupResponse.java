package org.nvictor.vkgroup.web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserGroupResponse {
	private String last_name;
	private String first_name;
	private String middle_name;
	private boolean member;
}


