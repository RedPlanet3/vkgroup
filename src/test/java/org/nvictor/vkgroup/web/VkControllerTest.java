package org.nvictor.vkgroup.web;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.nvictor.vkgroup.service.GroupServise;
import org.nvictor.vkgroup.service.VKService;
import org.nvictor.vkgroup.web.dto.request.UserGroupRequest;
import org.nvictor.vkgroup.web.dto.response.UserGroupResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VkControllerTest {

	@Test
    void userGroup_ok() {
        // Мокаем сервис: возвращаем имя/фамилию и признак членства
        VKService vkService = Mockito.mock(VKService.class);
        Mockito.when(vkService.getUser(1L, "t")).thenReturn(Map.of("first_name", "Ivan", "last_name", "Ivanov"));
        Mockito.when(vkService.isUserGroupMember(1L, 2L, "t")).thenReturn(true);

        GroupServise groupServise = new GroupServise(vkService);
        
        // Создаём контроллер и запрос
        VkController controller = new VkController(groupServise);
        UserGroupRequest req = new UserGroupRequest();
        req.setUser_id(1L);
        req.setGroup_id(2L);

        // Вызываем и проверяем ответ
        ResponseEntity<Object> resp = controller.userGroup("t", req).block();
        assertNotNull(resp);
        assertEquals(200, resp.getStatusCode().value());
        assertTrue(resp.getBody() instanceof UserGroupResponse);
        UserGroupResponse body = (UserGroupResponse) resp.getBody();
        assertEquals("Ivan", body.getFirst_name());
        assertEquals("Ivanov", body.getLast_name());
        assertTrue(body.isMember());
    }
}


