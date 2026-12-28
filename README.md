# Kata 6 - Persistencia con SQLite

## Objetivo de la entrega

El objetivo de esta práctica es implementar una aplicación Java capaz de obtener información desde una base de datos **SQLite** utilizando **JDBC**, aplicando los principios de la arquitectura de puertos y adaptadores.

El diseño permite mantener el modelo de dominio y el caso de uso independientes del sistema de almacenamiento, delegando en los adaptadores la responsabilidad de obtener y transformar los datos. De esta manera, es posible sustituir SQLite por un almacenamiento en memoria realizando cambios mínimos en la aplicación.

## Dependencias y JDK

- **Lenguaje:** Java (JDK 26)
- **Gestor de dependencias:** Maven
- **Base de datos:** SQLite
- **Driver SQLite:** sqlite-jdbc (`3.54.1.0`)
- **Acceso a datos:** JDBC
- **Entorno de desarrollo:** IntelliJ IDEA

## Estructura del proyecto y clases principales

El código fuente se organiza en dos paquetes principales dentro de `src/main/java/software/ulpgc/katas`:

- `architecture`: Contiene el modelo de dominio, el puerto de salida y el caso de uso de la aplicación.
  - `Person`: Record que representa una persona mediante los atributos `id`, `name` y `birthday`. Es independiente del sistema de almacenamiento.
  - `PersonStore`: Interfaz que actúa como puerto de salida y define el método `people()`, encargado de devolver una lista de personas.
  - `ListPeople`: Implementa el caso de uso encargado de obtener las personas mediante la interfaz `PersonStore` y mostrar los resultados por consola.
- `infrastructure`: Contiene los adaptadores encargados del acceso a los datos y la configuración de la aplicación.
  - `SqlitePersonStore`: Adaptador de persistencia que implementa `PersonStore`. Establece la conexión con SQLite, ejecuta consultas parametrizadas y transforma las filas del `ResultSet` en objetos `Person`.
  - `InMemoryPersonStore`: Adaptador alternativo que implementa `PersonStore` y obtiene los datos desde una lista almacenada en memoria.
  - `Main`: Punto de entrada de la aplicación. Inicializa el adaptador seleccionado, establece el filtro de búsqueda, ejecuta el caso de uso y gestiona las excepciones.

## Compilación y ejecución

### 1. Compilar el proyecto

Desde la terminal, situado en la carpeta raíz del proyecto donde se encuentra el archivo `pom.xml`, ejecutar el siguiente comando:

```bash
mvn clean compile
```

### 2. Ejecutar mediante Maven

```bash
mvn exec:java "-Dexec.mainClass=software.ulpgc.katas.infrastructure.Main"
```

### 3. Ejecutar mediante IntelliJ IDEA

1. Abrir el proyecto en IntelliJ IDEA.
2. Configurar el JDK 26.
3. Cargar las dependencias de Maven.
4. Comprobar que existe la base de datos en `db/sqlite/people.db`.
5. Ejecutar el método `main()` de la clase `Main` situada en el paquete `infrastructure`.

## Base de datos y consultas

La aplicación utiliza una base de datos SQLite ubicada en `db/sqlite/people.db`, que contiene una tabla denominada `NAMES` formada por los siguientes campos:

| Campo | Tipo | Descripción |
|-------|------|-------------|
| ID | INTEGER | Identificador único de la persona |
| NAME | TEXT | Nombre de la persona |
| BIRTHDAY | INTEGER | Valor numérico asociado a la fecha de nacimiento |

### 1. Creación de la tabla

El siguiente script permite reproducir la estructura de la base de datos y sus registros en una base SQLite vacía:

```sql
CREATE TABLE NAMES (
    ID INTEGER PRIMARY KEY AUTOINCREMENT,
    NAME TEXT,
    BIRTHDAY INTEGER
);

INSERT INTO NAMES (ID, NAME, BIRTHDAY) VALUES
    (1, 'jose', NULL),
    (2, 'luisa', 13540),
    (3, 'carlos', 50030),
    (4, 'carlos', 50030),
    (5, 'carlos', 50030),
    (6, 'carlos', 50030);
```

### 2. Consulta de personas mediante SQLite

- **Adaptador utilizado:** `SqlitePersonStore`
- **Tipo de consulta:** Consulta parametrizada mediante `PreparedStatement`.
- **Objetivo:** Obtener las personas cuyo identificador sea mayor o igual al valor mínimo establecido.
- **Consulta SQL:**

```sql
SELECT ID, NAME, BIRTHDAY
FROM NAMES
WHERE ID >= ?
ORDER BY ID;
```

- **Asignación del parámetro:**

```java
statement.setInt(1, minimumId);
```

- **Configuración desde Main:**

```java
int minimumId = 3;

PersonStore store = new SqlitePersonStore(
        "db/sqlite/people.db", minimumId
);
```

- **Resultado esperado:**

```text
Person[id=3, name=carlos, birthday=50030]
Person[id=4, name=carlos, birthday=50030]
Person[id=5, name=carlos, birthday=50030]
Person[id=6, name=carlos, birthday=50030]
```

### 3. Transformación de filas en objetos

El adaptador SQLite recorre los resultados obtenidos mediante un `ResultSet` y transforma cada fila en un objeto del modelo de dominio `Person`.

```java
while (rs.next()) {
    result.add(new Person(
            rs.getInt("ID"),
            rs.getString("NAME"),
            rs.getObject("BIRTHDAY", Integer.class)
    ));
}
```

Se utiliza el tipo `Integer` para el atributo `birthday` con el objetivo de admitir posibles valores nulos procedentes de la base de datos.

El `ResultSet` permanece encapsulado dentro del adaptador, permitiendo que el resto de la aplicación trabaje directamente con objetos del dominio.

### 4. Sustitución del adaptador SQLite por memoria

Para comprobar la independencia del sistema de almacenamiento, se ha implementado un segundo adaptador denominado `InMemoryPersonStore`.

Para utilizarlo únicamente es necesario modificar la creación del adaptador en la clase `Main`.

- **Adaptador SQLite:**

```java
PersonStore store = new SqlitePersonStore(
        "db/sqlite/people.db", minimumId
);
```

- **Adaptador en memoria:**

```java
PersonStore store = new InMemoryPersonStore(minimumId);
```

El adaptador en memoria aplica el mismo filtro utilizando Streams de Java:

```java
.filter(person -> person.id() >= minimumId)
```

Ambos adaptadores implementan la interfaz `PersonStore`, por lo que el caso de uso `ListPeople` permanece sin modificaciones.

- **Resultado esperado con el adaptador en memoria:**

```text
Person[id=3, name=carlos, birthday=50030]
Person[id=4, name=carlos, birthday=50030]
Person[id=5, name=carlos, birthday=50030]
Person[id=6, name=carlos, birthday=50030]
```

## Gestión de errores y cierre de recursos

La aplicación incorpora mecanismos de control de errores para gestionar posibles problemas durante el acceso a la base de datos.

### 1. Base de datos inexistente

Antes de establecer la conexión se comprueba que el archivo de la base de datos existe.

```java
if (!new File(dbPath).isFile()) {
    throw new IllegalStateException(
            "No se encuentra la base de datos: " + dbPath
    );
}
```

- **Ejemplo de prueba:** Renombrar temporalmente el archivo `people.db` y ejecutar la aplicación.
- **Resultado esperado:**

```text
No se encuentra la base de datos: db/sqlite/people.db
```

### 2. Gestión de excepciones SQL

Los errores producidos durante la conexión o ejecución de consultas se gestionan mediante la captura de `SQLException`.

```java
catch (SQLException e) {
    throw new IllegalStateException(
            "Error al consultar SQLite: " + e.getMessage(), e
    );
}
```

La clase `Main` captura la excepción y muestra un mensaje descriptivo por consola, evitando ocultar los errores mediante listas vacías.

### 3. Cierre automático de recursos

Se utiliza `try-with-resources` para garantizar el cierre automático de los siguientes recursos:

- **Connection:** Conexión con la base de datos.
- **PreparedStatement:** Sentencia SQL parametrizada.
- **ResultSet:** Conjunto de resultados obtenidos mediante la consulta.

Este mecanismo permite liberar los recursos incluso cuando se produce una excepción durante la ejecución.

## Repetición deliberada

Siguiendo la metodología de la kata, se han desarrollado **tres versiones** de la aplicación manteniendo el mismo objetivo, la estructura general y la separación de responsabilidades:

- **Rama `master`:** Primera iteración funcional con conexión a SQLite mediante JDBC, consulta general mediante `SELECT * FROM NAMES`, transformación de registros en objetos `Person` y utilización del puerto de salida `PersonStore`.
- **Rama `develop1`:** Segunda iteración introduciendo la selección explícita de las columnas `ID`, `NAME` y `BIRTHDAY`, adaptando los registros almacenados en memoria para facilitar la comparación entre ambos adaptadores.
- **Rama `develop2` (Versión final):** Tercera iteración incorporando una consulta parametrizada mediante `PreparedStatement`, permitiendo filtrar las personas según un identificador mínimo y aplicando el mismo criterio de filtrado al adaptador en memoria.

Las tres iteraciones mantienen la conexión, consulta, transformación de resultados, utilización del puerto de salida y ejecución desde la clase `Main`, introduciendo pequeñas variaciones sin aumentar la complejidad de la arquitectura.

## Evidencias de verificación

Se han realizado comprobaciones manuales sobre la base de datos SQLite y el adaptador en memoria:

1. **Consulta de datos:** La ejecución directa de la consulta SQL con un identificador mínimo de `3` devuelve correctamente cuatro registros, correspondientes a los identificadores `3`, `4`, `5` y `6`.
2. **Transformación de datos:** El adaptador SQLite implementa la conversión de cada fila del `ResultSet` en un objeto `Person`, conservando los valores nulos mediante el tipo `Integer`.
3. **Comparación de adaptadores:** La consulta ejecutada directamente sobre SQLite y la ejecución del adaptador `InMemoryPersonStore` devuelven los mismos cuatro registros utilizando el mismo filtro.
4. **Control de errores:** Al ejecutar la aplicación sin la base de datos disponible en la ruta configurada, se muestra un mensaje descriptivo indicando que el archivo no se encuentra.
5. **Independencia del dominio:** La sustitución del adaptador SQLite por el adaptador en memoria únicamente requiere modificar la inicialización de `PersonStore` en la clase `Main`, manteniendo el modelo de dominio y el caso de uso sin modificaciones.
6. **Gestión de recursos:** La utilización de `try-with-resources` garantiza el cierre automático de las conexiones, sentencias y resultados utilizados durante las consultas.

## Vídeo explicativo

- **Enlace al vídeo (duración máxima 7 minutos):** [Ver vídeo explicativo](https://drive.google.com/file/d/1Bqrrrz8lc4Kjwch_PTyFKMBECP9HVrXg/view?usp=sharing)
