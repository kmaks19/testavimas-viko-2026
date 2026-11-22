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

import java.util.List;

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

    /* Happy Path (API). Reviews of a game are returned with link to the game */
    @Test
    void getByGameId_shouldReturnReviews() throws Exception {
        Long gameId = 2L;

        ReviewResponse first = new ReviewResponse(
                20L, 1L, "profas", gameId,
                "Skyrim", 5, "Gerulis", null
        );

        ReviewResponse second = new ReviewResponse(
                21L, 2L, "vardenis", gameId,
                "Skyrim", 3, "Vidutiniskas", null
        );

        when(reviewService.findByGameId(gameId)).thenReturn(List.of(first, second));

        mockMvc.perform(get("/api/reviews/game/{id}", gameId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[1].comment").value("Vidutiniskas"))
                .andExpect(jsonPath("$.content[0].links[1].rel").value("game"))
                .andExpect(jsonPath("$.content[0].links[1].href").value("http://localhost/api/games/2"));

        verify(reviewService).findByGameId(gameId);
    }

}
