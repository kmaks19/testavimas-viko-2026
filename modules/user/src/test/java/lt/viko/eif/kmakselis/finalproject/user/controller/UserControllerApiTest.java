package lt.viko.eif.kmakselis.finalproject.user.controller;

import lt.viko.eif.kmakselis.finalproject.user.dto.UserCreateRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.UserResponse;
import lt.viko.eif.kmakselis.finalproject.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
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

    /* Happy Test (API). Existing user is returned with HATEOAS links */
    @Test
    void getById_shouldReturnUser() throws Exception {
        Long userId = 1L;

        UserResponse response = new UserResponse(
                userId, "testinis@gmail.com", "client",
                true, true, null, null
        );

        when(userService.findById(userId)).thenReturn(response);

        mockMvc.perform(get("/api/users/{id}", userId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("testinis@gmail.com"))
                .andExpect(jsonPath("$.role").value("client"))
                .andExpect(jsonPath("$.links[0].rel").value("self"))
                .andExpect(jsonPath("$.links[0].href").value("http://localhost/api/users/1"));

        verify(userService).findById(userId);
    }

    /* Happy path (API). Valid user is created */
    @Test
    void create_shouldReturn201WhenUserCreated() throws Exception {

        UserResponse response = new UserResponse(
                10L, "new@gmail.com", "client",
                true, false, null, null
        );

        when(userService.create(any(UserCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "new@gmail.com",
                            "password": "testinis123",
                            "role": "client"
                        }
                        """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/users/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.email").value("new@gmail.com"));

        verify(userService).create(argThat(request ->
                request.email().equals("new@gmail.com")
                && request.role().equals("client")
        ));
    }

    /* Negative Test (API). Invalid email format is rejected */
    @Test
    void create_shouldReturn400WhenEmailInvalid() throws Exception {

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "not-an-email",
                            "password": "slaptikas123",
                            "role": "client"
                        }
                        """))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

}
