package cl.duoc.usuarios.util;

import cl.duoc.usuarios.model.Usuario;
import net.datafaker.Faker;
import java.util.Locale;

public class UsuarioTestData {
    private static final Faker faker = new Faker(new Locale("es-CL"));

    public static Usuario crearUsuarioValido() {
        Usuario u = new Usuario();

        int rut = faker.number().numberBetween(10000000, 99999999);
        u.setRut(String.valueOf(rut));
        u.setDv_rut(generarDvAleatorio());
        u.setNombre(faker.name().firstName());
        u.setApellido(faker.name().lastName());
        u.setTelefono("9" + faker.number().digits(8));
        u.setDireccion(faker.address().fullAddress());
        u.setCorreo(faker.internet().emailAddress());
        u.setClave("Password" + faker.number().digits(4));
        u.setTipo_compra("Presencial");
        u.setTipo_cliente("Estándar");
        u.setFrecuencia_compra("Semanal");
        u.setLocal_comercial("Sucursal " + faker.address().cityName());
        u.setTipo_usuario("Cliente");

        return u;
    }

    private static String generarDvAleatorio() {
        int dv = faker.number().numberBetween(1, 11); // 1 a 10 inclusive
        return dv == 10 ? "K" : String.valueOf(dv);
    }
}
