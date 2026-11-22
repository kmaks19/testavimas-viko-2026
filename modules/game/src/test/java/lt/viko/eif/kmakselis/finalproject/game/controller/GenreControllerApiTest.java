package lt.viko.eif.kmakselis.finalproject.game.controller;

import lt.viko.eif.kmakselis.finalproject.game.dto.GenreRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.GenreResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.GenreService;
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
public class GenreControllerApiTest {

    @Mock
    private GenreService genreService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        GenreController controller = new GenreController(genreService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    /* Happy Path (API). All genres are returned */
    @Test
    void getAll_shouldReturnGenres() throws Exception {
        when(genreService.findAll()).thenReturn(List.of(
                new GenreResponse(1L, "RPG"),
                new GenreResponse(2L, "Strategija")
        ));

        mockMvc.perform(get("/api/genres"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("RPG"))
                .andExpect(jsonPath("$.content[1].name").value("Strategija"));

        verify(genreService).findAll();
    }

    /* Happy Path (API). New genre is created */
    @Test
    void create_shouldReturn201WhenGenreCreated() throws Exception {
        when(genreService.create(any(GenreRequest.class))).thenReturn(new GenreResponse(3L, "Strategija"));

        mockMvc.perform(post("/api/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Strategija"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/genres/3"))
                .andExpect(jsonPath("$.name").value("Strategija"));

        verify(genreService).create(argThat(request -> request.name().equals("Strategija")));
    }

}
