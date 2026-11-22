package lt.viko.eif.kmakselis.finalproject.game.controller;

import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherRequest;
import lt.viko.eif.kmakselis.finalproject.game.dto.PublisherResponse;
import lt.viko.eif.kmakselis.finalproject.game.service.PublisherService;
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
public class PublisherControllerApiTest {

    @Mock
    private PublisherService publisherService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PublisherController controller = new PublisherController(publisherService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    /* Happy Path (API). New publisher is created */
    @Test
    void create_shouldReturn201WhenPublisherCreated() throws Exception {
        PublisherResponse response = new PublisherResponse(
                3L, "Naujas leidejas", "Lietuva",
                "naujas@gmail.com", "+37062222222", null
        );

        when(publisherService.create(any(PublisherRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/publishers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Naujas leidejas",
                                    "country": "Lietuva",
                                    "email": "naujas@gmail.com",
                                    "phoneNumber": "+37062222222"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/publishers/3"))
                .andExpect(jsonPath("$.name").value("Naujas leidejas"));

        verify(publisherService).create(argThat(request ->
                request.name().equals("Naujas leidejas") && request.country().equals("Lietuva")
        ));
    }

    /* Happy Path (API). All publishers are returned */
    @Test
    void getAll_shouldReturnPublishers() throws Exception {
        when(publisherService.findAll()).thenReturn(List.of(
                new PublisherResponse(1L, "Testinis leidejas", "Lietuva", null, null, null),
                new PublisherResponse(2L, "Kitas leidejas", "Latvija", null, null, null)
        ));

        mockMvc.perform(get("/api/publishers"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Testinis leidejas"))
                .andExpect(jsonPath("$.content[1].country").value("Latvija"));

        verify(publisherService).findAll();
    }
}
