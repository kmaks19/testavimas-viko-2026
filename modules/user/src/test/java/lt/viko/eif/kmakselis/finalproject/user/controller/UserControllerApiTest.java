package lt.viko.eif.kmakselis.finalproject.user.controller;

import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;
import lt.viko.eif.kmakselis.finalproject.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerApiTest {

    @Mock
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UserController controller = new UserController(userService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    /* Happy Path (API). All users are returned */
    @Test
    void getAll_shouldReturnUsers() throws Exception {
        UserResponse first = new UserResponse(
                1L, "vardenis@gmail.com", "client",
                true, true, null, null
        );

        UserResponse second = new UserResponse(
                2L, "adminas@gmail.com", "admin",
                true, true, null, null
        );

        when(userService.findAll()).thenReturn(List.of(first, second));

        mockMvc.perform(get("/api/users"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].email").value("vardenis@gmail.com"))
                .andExpect(jsonPath("$.content[1].role").value("admin"));

        verify(userService).findAll();
    }
}
