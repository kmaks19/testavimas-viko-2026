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

    /* Happy Path (API). Review rating and comment are updated */
    @Test
    void update_shouldReturnUpdatedReview() throws Exception {
        Long reviewId = 20L;

        ReviewResponse response = new ReviewResponse(
                reviewId, 1L, "profas", 2L,
                "Skyrim", 3, "Pasikeite nuomone", null
        );

        when(reviewService.update(eq(reviewId), any(ReviewRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/reviews/{id}", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "gameId": 2,
                                    "rating": 3,
                                    "comment": "Pasikeite nuomone"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(3))
                .andExpect(jsonPath("$.comment").value("Pasikeite nuomone"));

        verify(reviewService).update(eq(reviewId), argThat(request ->
                request.rating() == 3 && request.comment().equals("Pasikeite nuomone")
        ));
    }
}
