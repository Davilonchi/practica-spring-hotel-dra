# Hotel DRA

Práctica de persistencia con Java 25, Maven, JDBC y MySQL 8.4. Autor: David Rodríguez Álvarez.

## Preparación y ejecución

1. Ejecuta `mysql -u administrador -p < hotelDRA.sql` con una cuenta que pueda crear el esquema y la tabla.
2. Prepara una cuenta de MySQL con permisos `SELECT`, `INSERT`, `UPDATE` y `DELETE` en `hotelDRA.clienteDRA`.
3. Define `DB_USER` y `DB_PASSWORD` con esa cuenta. Si MySQL no usa el puerto local 3306, define también `DB_URL`, por ejemplo `jdbc:mysql://127.0.0.1:33306/hotelDRA`.
4. Desde esta carpeta, ejecuta `mvn compile exec:java`. En Eclipse, importa la carpeta con **File > Import > Maven > Existing Maven Projects**, configura un JDK 25 y ejecuta `TestHotelDRA` como **Java Application**. Define las mismas variables en la pestaña **Environment** de su configuración de lanzamiento.

Cada ejecución añade tres clientes de prueba, cambia el correo del primero y elimina el tercero. Usa una base de datos de prácticas. Los identificadores los genera MySQL y no tienen por qué empezar en 1. Las claves de ejemplo son ficticias y no se imprimen. En un sistema real se almacenaría el resultado de una función de hash de contraseñas, no la contraseña en claro.

Para comprobar el estado final desde MySQL:

```sql
SELECT idCliente, nombre, apellidos, email, dni
FROM clienteDRA ORDER BY idCliente;
```
