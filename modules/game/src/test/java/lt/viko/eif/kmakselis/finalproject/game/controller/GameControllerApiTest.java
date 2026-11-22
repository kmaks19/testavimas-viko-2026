package lt.viko.eif.kmakselis.finalproject.game.controller;

import lt.viko.eif.kmakselis.finalproject.game.dto.GameResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class GameControllerApiTest {

    @Mock
    private GameService gameService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        GameController controller = new GameController(gameService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    /* Happy path (API) test. All games are returned */
    @Test
    void getAll_shouldReturnGames() throws Exception {

        GameResponse witcher = new GameResponse(
                1L, "The Witcher 3", "RPG", new BigDecimal("29.99"),
                LocalDate.of(2015, 5, 19), "PEGI_18", null, "CD Projekt RED", null
        );

        GameResponse skyrim = new GameResponse(
                2L, "Skyrim", "RPG", new BigDecimal("19.99"),
                LocalDate.of(2011, 11, 11), "PEGI_18", null, "Bethesda", null
        );

        when(gameService.findAll()).thenReturn(List.of(witcher, skyrim));

        mockMvc.perform(get("/api/games"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("The Witcher 3"))
                .andExpect(jsonPath("$.content[1].title").value("Skyrim"));

        verify(gameService).findAll();
    }

    /* Boundary Test (API). Price just below the minimum (0.0) is rejected */
    @Test
    void create_shouldReturn400WhenPriceNegative() throws Exception {

        mockMvc.perform(post("/api/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Cyberpunk 2077",
                            "description": "Open world RPG",
                            "price": -0.01,
                            "releaseDate": "2020-12-10",
                            "ageRating": "PEGI_16",
                            "publisherId": 1
                        }
                        """))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verifyNoInteractions(gameService);
    }

    /* Happy Path (API) test. Game is deleted */
    @Test
    void delete_shouldReturn204() throws Exception {

        Long gameId = 1L;

        mockMvc.perform(delete("/api/games/{id}", gameId))
                .andDo(print())
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(gameService).delete(gameId);
    }


}
