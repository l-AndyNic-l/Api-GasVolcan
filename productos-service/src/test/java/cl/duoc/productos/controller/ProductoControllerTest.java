package cl.duoc.productos.controller;

import cl.duoc.productos.model.Producto;
import cl.duoc.productos.security.JwtUtil;
import cl.duoc.productos.service.ProductoService;
import cl.duoc.productos.util.ProductoTestData;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Pruebas del Controlador de Productos")
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("Crear producto: debe retornar 201 con el producto creado")
    void crearProducto() throws Exception {

        // Arrange:
        Producto producto = ProductoTestData.crearProductoValido();
        producto.setId(1L);

        when(productoService.save(any(Producto.class))).thenReturn(producto);

        // Act - Assert:
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value(producto.getNombre()))
                .andExpect(jsonPath("$.sku").value(producto.getSku()));
    }

    @Test
    @DisplayName("Obtener todos los productos: debe retornar 200 y la lista")
    void listarProductos() throws Exception {

        // Arrange:
        Producto p1 = ProductoTestData.crearProductoValido();
        p1.setId(1L);
        Producto p2 = ProductoTestData.crearProductoValido();
        p2.setId(2L);

        when(productoService.getAll()).thenReturn(List.of(p1, p2));

        // Act - Assert:
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.productoList.length()").value(2))
                .andExpect(jsonPath("$._embedded.productoList[0].id").value(1L))
                .andExpect(jsonPath("$._embedded.productoList[1].id").value(2L))
                .andExpect(jsonPath("$._embedded.productoList[0].nombre").value(p1.getNombre()))
                .andExpect(jsonPath("$._embedded.productoList[0].sku").value(p1.getSku()));
    }

    @Test
    @DisplayName("Actualizar producto: debe retornar 200 con el producto actualizado")
    void actualizarProducto() throws Exception {

        // Arrange:
        Producto producto = ProductoTestData.crearProductoValido();
        producto.setId(1L);
        producto.setNombre("Cilindro Lipigas 5kg");

        when(productoService.update(eq(1L), any(Producto.class))).thenReturn(producto);

        // Act - Assert:
        mockMvc.perform(put("/api/v1/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Cilindro Lipigas 5kg"))
                .andExpect(jsonPath("$.sku").value(producto.getSku()));
    }

    @Test
    @DisplayName("Eliminar producto: debe retornar 204 sin contenido")
    void borrarProducto() throws Exception {

        // Arrange:
        Long id = 1L;
        doNothing().when(productoService).delete(id);

        // Act - Assert:
        mockMvc.perform(delete("/api/v1/productos/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }
}