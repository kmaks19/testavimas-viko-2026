package lt.viko.eif.kmakselis.finalproject.game.controller;

import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.ReviewResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class ReviewControllerApiTest {

    @Mock
    private ReviewService reviewService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ReviewController controller = new ReviewController(reviewService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    /* Boundary Test. Maximum allowed rating (5) is accepted */
    @Test
    void create_shouldReturn201WhenRatingIsMaximum() throws Exception {

        Long clientId = 1L;

        ReviewResponse response = new ReviewResponse(
                20L, clientId, "profas", 2L,
                "Skyrim", 5, "Gerulis", null
        );

        when(reviewService.create(eq(clientId), any(ReviewRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/reviews")
                        .param("clientId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "gameId": 2,
                                  "rating": 5,
                                  "comment": "Gerulis!"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/reviews/20"))
                .andExpect(jsonPath("$.rating").value(5));

        verify(reviewService).create(eq(clientId), argThat(request ->
                request.rating() == 5 && request.gameId().equals(2L)
        ));
    }

    /* Boundary Test (API). Rating above the maximum (6) is rejected */
    @Test
    void create_shouldReturn400WhenRatingAboveMaximum() throws Exception {

        mockMvc.perform(post("/api/reviews")
                        .param("clientId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "gameId": 2,
                                  "rating": 6,
                                  "comment": "Very good"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reviewService);
    }
}
