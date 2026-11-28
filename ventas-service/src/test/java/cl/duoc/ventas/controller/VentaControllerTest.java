package cl.duoc.ventas.controller;

import cl.duoc.ventas.model.Venta;
import cl.duoc.ventas.security.JwtUtil;
import cl.duoc.ventas.service.VentaService;
import cl.duoc.ventas.util.VentaTestData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VentaController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Pruebas del Controlador de Ventas")
class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VentaService ventaService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("Obtener venta: debe retornar 200 y los datos de la venta")
    void obtenerVenta() throws Exception {

        // Arrange:
        Venta venta = VentaTestData.crearVentaValida();
        venta.setId(1L);

        when(ventaService.getOne(1L)).thenReturn(venta);

        // Act - Assert:
        mockMvc.perform(get("/api/v1/ventas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.subtotal").value(venta.getSubtotal()))
                .andExpect(jsonPath("$.total").value(venta.getTotal()));
    }

    @Test
    @DisplayName("Eliminar venta: debe retornar 204 cuando la venta existe")
    void eliminarVenta() throws Exception {

        // Act - Assert
        mockMvc.perform(delete("/api/v1/ventas/1"))
                .andExpect(status().isNoContent());

        // Verify:
        verify(ventaService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("Obtener todas las ventas: debe retornar 200 y la lista")
    void obtenerVentas() throws Exception {

        // Arrange:
        Venta v1 = VentaTestData.crearVentaValida();
        v1.setId(1L);

        Venta v2 = VentaTestData.crearVentaValida();
        v2.setId(2L);

        when(ventaService.getAll()).thenReturn(List.of(v1, v2));

        // Act - Assert:
        mockMvc.perform(get("/api/v1/ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.ventaList.length()").value(2))
                .andExpect(jsonPath("$._embedded.ventaList[0].id").value(1L))
                .andExpect(jsonPath("$._embedded.ventaList[1].id").value(2L));
    }

    @Test
    @DisplayName("Crear venta: debe retornar 201 con la venta creada")
    void crearVenta() throws Exception {

        // Arrange:
        Venta venta = VentaTestData.crearVentaValida();
        venta.setId(1L);

        when(ventaService.save(any(Venta.class))).thenReturn(venta);

        // Act - Assert:
        mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(venta)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.subtotal").value(venta.getSubtotal()))
                .andExpect(jsonPath("$.total").value(venta.getTotal()));
    }
}