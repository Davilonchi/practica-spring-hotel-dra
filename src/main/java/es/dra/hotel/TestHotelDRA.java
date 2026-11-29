package es.dra.hotel;

import java.util.List;

import static es.dra.hotel.ClientePersistenciaDRA.actualizarCliente;
import static es.dra.hotel.ClientePersistenciaDRA.crearCliente;
import static es.dra.hotel.ClientePersistenciaDRA.eliminarCliente;
import static es.dra.hotel.ClientePersistenciaDRA.leerCliente;

public final class TestHotelDRA {
    private TestHotelDRA() {
    }

    public static void main(String[] args) {
        var david = new ClienteDRA("David", "Rodríguez Álvarez", "david@example.com",
                "DEMO-001", "clave-de-prueba-1");
        var lucia = new ClienteDRA("Lucía", "Martín Vega", "lucia@example.com",
                "DEMO-002", "clave-de-prueba-2");
        var hugo = new ClienteDRA("Hugo", "Santos Ruiz", "hugo@example.com",
                "DEMO-003", "clave-de-prueba-3");

        System.out.println("1. CREAR Y LEER LOS TRES CLIENTES");
        for (ClienteDRA cliente : List.of(david, lucia, hugo)) {
            int id = crearCliente(cliente.getNombre(), cliente.getApellidos(),
                    cliente.getEmail(), cliente.getDni(), cliente.getClave());
            cliente.setIdCliente(id);
            comprobar(id > 0 && cliente.getEmail().equals(leerCliente(id, "email")),
                    "alta y lectura del cliente " + id);
            mostrar(id);
        }

        int idDavid = david.getIdCliente();
        String correoNuevo = "david.hotel@example.com";
        System.out.println("\n2. ACTUALIZAR EL CORREO DEL CLIENTE " + idDavid);
        System.out.println("Correo anterior: " + leerCliente(idDavid, "email"));
        boolean actualizado = actualizarCliente(idDavid, "email", correoNuevo);
        System.out.println("actualizarCliente: " + actualizado);
        String correoGuardado = leerCliente(idDavid, "email");
        comprobar(actualizado && correoNuevo.equals(correoGuardado), "correo persistido");
        System.out.println("Correo leído:    " + correoGuardado);

        int idHugo = hugo.getIdCliente();
        System.out.println("\n3. ELIMINAR EL CLIENTE " + idHugo);
        boolean eliminado = eliminarCliente(idHugo);
        String ausente = leerCliente(idHugo, "nombre");
        comprobar(eliminado && ausente == null, "baja persistida");
        System.out.println("eliminarCliente: " + eliminado);
        System.out.println("Lectura tras eliminar: " + ausente);
        comprobar(!actualizarCliente(idHugo, "email", correoNuevo), "actualizar ID ausente");
        comprobar(!eliminarCliente(idHugo), "eliminar ID ausente");
        System.out.println("Actualizar y eliminar un ID ausente: false en ambos casos");

        try {
            leerCliente(idDavid, "campoNoValido");
            throw new AssertionError("Se aceptó una columna desconocida.");
        } catch (IllegalArgumentException esperado) {
            System.out.println("Columna no permitida: rechazada");
        }
        System.out.println("\n4. REGISTROS QUE PERMANECEN EN MYSQL");
        mostrar(idDavid);
        mostrar(lucia.getIdCliente());
        System.out.println("CRUD verificado correctamente.");
    }

    private static void mostrar(int id) {
        System.out.printf("ID %d | %s %s | %s | %s%n", id, leerCliente(id, "nombre"),
                leerCliente(id, "apellidos"), leerCliente(id, "email"), leerCliente(id, "dni"));
    }

    private static void comprobar(boolean condicion, String operacion) {
        if (!condicion) {
            throw new AssertionError("Falló la comprobación: " + operacion);
        }
    }
}
