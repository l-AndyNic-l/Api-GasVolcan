package cl.duoc.productos.util;

import cl.duoc.productos.model.Producto;
import net.datafaker.Faker;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class ProductoTestData {
    private static final Faker faker = new Faker(new Locale("es-CL"));
    private static final AtomicInteger contadorSku = new AtomicInteger(1);

    public static Producto crearProductoValido() {
        Producto p = new Producto();

        p.setSku("SKU-" + contadorSku.getAndIncrement() + "-" + faker.number().digits(3));
        String marca = "Marca " + faker.company().name();
        p.setMarca(marca);
        p.setNombre("Cilindro " + marca + " 5kg");
        p.setCategoria("Gas");
        p.setPrecio(faker.number().numberBetween(5000, 50000));
        p.setStock(faker.number().numberBetween(1, 100));
        p.setDescripcion("Cilindro de gas de 5kg de la marca " + marca + ".");
        p.setDespacho("Domicilio");
        p.setFormato("Cilindro individual");
        p.setInformacion_adicional("Envase retornable. No incluye manguera ni regulador.");
        p.setImg("https://example.com/productos/" + faker.number().digits(6) + ".jpg");

        return p;
    }
}