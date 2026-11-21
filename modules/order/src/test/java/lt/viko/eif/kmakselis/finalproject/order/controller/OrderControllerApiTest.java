
package lt.viko.eif.kmakselis.finalproject.order.controller;

import lt.viko.eif.kmakselis.finalproject.order.dto.OrderResponse;
import lt.viko.eif.kmakselis.finalproject.order.service.OrderService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(MockitoExtension.class)
class OrderControllerApiTest {

    @Mock
    private OrderService orderService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        OrderController controller = new OrderController(orderService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void getById_shouldReturnOrderSuccessfully() throws Exception {

        Long orderId = 1L;

        OrderResponse response = mock(OrderResponse.class);

        when(response.orderId()).thenReturn(orderId);
        when(response.clientId()).thenReturn(5L);

        when(orderService.findById(orderId))
                .thenReturn(response);

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.clientId").value(5))
                .andExpect(jsonPath("$.links[0].rel").value("self"))
                .andExpect(jsonPath("$.links[0].href").value("http://localhost/api/orders/1"))
                .andExpect(jsonPath("$.links[1].rel").value("client-orders"))
                .andExpect(jsonPath("$.links[1].href").value("http://localhost/api/orders/client/5"));

        verify(orderService, times(1)).findById(orderId);
    }


    @Test
    void getByClientId_shouldReturnClientOrders() throws Exception {

        Long clientId = 5L;
        Long orderId = 10L;

        OrderResponse response = mock(OrderResponse.class);

        when(response.orderId()).thenReturn(orderId);

        when(orderService.findByClientId(clientId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/orders/client/{clientId}", clientId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].orderId").value(10))
                .andExpect(jsonPath("$.links[0].rel").value("self"));

        verify(orderService, times(1)).findByClientId(clientId);
    }


    @Test
    void getByClientId_shouldReturnEmptyList() throws Exception {

        Long clientId = 5L;

        when(orderService.findByClientId(clientId))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/orders/client/{clientId}", clientId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.links[0].rel").value("self"));

        verify(orderService, times(1)).findByClientId(clientId);
    }

    @Test
    void create_shouldReturn201WhenOrderCreated() throws Exception {

        Long clientId = 5L;
        Long orderId = 10L;

        OrderResponse response = mock(OrderResponse.class);

        when(response.orderId()).thenReturn(orderId);

        when(orderService.createFromCart(clientId))
                .thenReturn(response);

        mockMvc.perform(post("/api/orders/{clientId}", clientId))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "http://localhost/api/orders/10"
                ))
                .andExpect(jsonPath("$.orderId").value(10))
                .andExpect(jsonPath("$.links[0].rel").value("self"))
                .andExpect(jsonPath("$.links[1].rel")
                        .value("client-orders"));

        verify(orderService, times(1)).createFromCart(clientId);
    }


    @Test
    void updateStatus_shouldReturnUpdatedOrder() throws Exception {

        Long orderId = 10L;
        Long clientId = 5L;
        String newStatus = "paid";

        OrderResponse response = mock(OrderResponse.class);

        when(response.orderId()).thenReturn(orderId);
        when(response.clientId()).thenReturn(clientId);
        when(response.status()).thenReturn(newStatus);

        when(orderService.findById(orderId))
                .thenReturn(response);

        mockMvc.perform(patch("/api/orders/{id}/status", orderId)
                        .param("status", newStatus))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(10))
                .andExpect(jsonPath("$.clientId").value(5))
                .andExpect(jsonPath("$.status").value("paid"))
                .andExpect(jsonPath("$.links[0].rel").value("self"))
                .andExpect(jsonPath("$.links[1].rel")
                        .value("client-orders"));

        InOrder inOrder = inOrder(orderService);

        inOrder.verify(orderService).updateStatus(orderId, newStatus);
        inOrder.verify(orderService).findById(orderId);
    }




}
