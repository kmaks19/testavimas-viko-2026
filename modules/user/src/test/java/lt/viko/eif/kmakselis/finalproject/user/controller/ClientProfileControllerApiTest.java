package lt.viko.eif.kmakselis.finalproject.user.controller;

import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileRequest;
import lt.viko.eif.kmakselis.finalproject.user.dto.ClientProfileResponse;
import lt.viko.eif.kmakselis.finalproject.user.service.ClientProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class ClientProfileControllerApiTest {

    @Mock
    private ClientProfileService clientProfileService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ClientProfileController controller = new ClientProfileController(clientProfileService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    /* Happy Path (API). All profiles are returned */
    @Test
    void getAll_shouldReturnProfiles() throws Exception {
        ClientProfileResponse first = new ClientProfileResponse(
                5L, 1L, "Vardas", "Pavardenis",
                LocalDate.of(2000, 5, 10), "Lithuania",
                null, "vardenis", null, null
        );

        ClientProfileResponse second = new ClientProfileResponse(
                6L, 2L, "Petras", "Petraitis",
                LocalDate.of(1998, 3, 15), "Lithuania",
                null, "petriukas", null, null
        );

        when(clientProfileService.findAll()).thenReturn(List.of(first, second));

        mockMvc.perform(get("/api/profiles/"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].username").value("vardenis"))
                .andExpect(jsonPath("$.content[1].username").value("petriukas"));

        verify(clientProfileService).findAll();
    }

    /* Happy Path (API). Profile is created for an existing user */
    @Test
    void create_shouldReturn201WhenProfileCreated() throws Exception {
        Long userId = 1L;

        ClientProfileResponse response = new ClientProfileResponse(
                5L, userId, "Vardas", "Pavardenis",
                LocalDate.of(2000, 5, 10), "Lithuania",
                "+37061111111", "vardenis", null, null
        );

        when(clientProfileService.create(eq(userId), any(ClientProfileRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/profiles/user/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Vardas",
                                    "lastName": "Pavardenis",
                                    "birthDate": "2000-05-10",
                                    "country": "Lithuania",
                                    "address": "Vilniaus g. 11",
                                    "phoneNumber": "+37061111111",
                                    "username": "vardenis"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/profiles/5"))
                .andExpect(jsonPath("$.clientId").value(5))
                .andExpect(jsonPath("$.username").value("vardenis"));

        verify(clientProfileService).create(eq(userId), any(ClientProfileRequest.class));
    }

    /* Happy Path (API) test. Profile is updated and returned with link to its user */
    @Test
    void update_shouldReturnUpdatedProfile() throws Exception {

        Long profileId = 5L;
        Long userId = 1L;

        ClientProfileResponse response = new ClientProfileResponse(
                profileId, userId, "Vardas", "Pavarde",
                LocalDate.of(2000, 5, 10), "Lithuania",
                "+37060000000", "anonimas123", null, null
        );

        when(clientProfileService.update(eq(profileId), any(ClientProfileRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Vardas",
                                    "lastName": "Pavarde",
                                    "birthDate": "2000-05-10",
                                    "country": "Lithuania",
                                    "address": "Vilniaus g. 11",
                                    "phoneNumber": "+37060000000",
                                    "username": "anonimas123"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Vardas"))
                .andExpect(jsonPath("$.links[2].rel").value("user"))
                .andExpect(jsonPath("$.links[2].href").value("http://localhost/api/users/1"));

        verify(clientProfileService).update(eq(profileId), argThat(request ->
                request.firstName().equals("Vardas")
                        && request.birthDate().equals(LocalDate.of(2000, 5, 10))
        ));
    }

    /* Happy Path (API) test. Self link uses profile id, user link and uses user id */
    @Test
    void getByUserId_shouldBuildLinksFromCorrectIds() throws Exception {

        Long userId = 1L;
        Long profileId = 5L;

        ClientProfileResponse response = new ClientProfileResponse(
                profileId, userId, "Vardas", "Pavardenis",
                LocalDate.of(1999, 1, 1), "Lithuania",
                null, "anonimas123", null, null
        );

        when(clientProfileService.findByUserId(userId)).thenReturn(response);

        mockMvc.perform(get("/api/profiles/user/{userId}", userId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(5))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.links[0].rel").value("self"))
                .andExpect(jsonPath("$.links[0].href").value("http://localhost/api/profiles/5"))
                .andExpect(jsonPath("$.links[1].rel").value("user"))
                .andExpect(jsonPath("$.links[1].href").value("http://localhost/api/users/1"));

        verify(clientProfileService).findByUserId(userId);
    }
}
