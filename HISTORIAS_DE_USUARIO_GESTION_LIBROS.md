# Historias de Usuario - Sistema de Gestión de Libros y Fichas Bibliográficas

Especificaciones funcionales completas del sistema CRUD de libros y Ficha Bibliograficas.

## Tabla de Contenidos

- [Épica 1: Gestión de Libros](#épica-1-gestión-de-libros)
- [Épica 2: Gestión de Fichas Bibliográficas](#épica-2-gestión-de-Fichas-Bibliográficas)
- [Épica 3: Operaciones Asociadas](#épica-3-operaciones-asociadas)
- [Reglas de Negocio](#reglas-de-negocio)
- [Modelo de Datos](#modelo-de-datos)

---

## Épica 1: Gestión de Libros

### HU-001: Crear Libro

**Como** usuario del sistema
**Quiero** crear un registro de libros con sus datos básicos
**Para** almacenar información de libros en la base de datos

#### Criterios de Aceptación

```gherkin
 Escenario: Crear libro sin fichabibliografica
  Dado que el usuario selecciona "Crear libro"
  Cuando ingresa autor "Juan", autor "Pérez", autor "12345678"
  Y responde "n" a agregar fichabibliografica
  Entonces el sistema crea el libro con ID autogenerado
  Y muestra "Libro creado exitosamente con ID: X"

Escenario: Crear libro con fichabibliografica
  Dado que el usuario selecciona "Crear libro"
  Cuando ingresa autor "María", autor "González", autor "87654321"
  Y responde "s" a agregar fichabibliografica
  Y ingresa isbn "San Martín", número "123"
  Entonces el sistema crea la fichabibliografica primero
  Y luego crea el libro con referencia a la fichabibliografica
  Y muestra "Libro creado exitosamente con ID: X"

Escenario: Intento de crear libro con autor duplicado
  Dado que existe un libro con autor "12345678"
  Cuando el usuario intenta crear un libro con el mismo autor
  Entonces el sistema muestra "Ya existe un libro con el autor: 12345678"
  Y no crea el registro

Escenario: Intento de crear libro con campos vacíos
  Dado que el usuario selecciona "Crear libro"
  Cuando deja el autor vacío (solo espacios o enter)
  Entonces el sistema muestra "El autor no puede estar vacío"
  Y no crea el registro
```

#### Reglas de Negocio Aplicables

- **RN-001**: autor, titulo   son obligatorios
- **RN-002**: El isbn debe ser único en el sistema
- **RN-003**: Espacios iniciales y finales se eliminan automáticamente
- **RN-004**: El ID se genera automáticamente
- **RN-005**: La Ficha Biblografica es opcional durante la creación

#### Implementación Técnica

- **Clase**: `MenuHandler.crearLibro()` (líneas 25-47)
- **Servicio**: `LibroServiceImpl.insertar()` (líneas 24-37)
- **Validación**: `LibroserviceImpl.validateLibro()`  
- **Flujo**:
  1. Captura entrada con `.trim()`
  2. Crea objeto Libro
  3. Si hay Ficha Bliografica y `id == 0`, inserta Ficha bibliografica primero
  4. Inserta Librolibro con FK a la Ficha Bibliografica
  5. Genera ID automático con `Statement.RETURN_GENERATED_KEYS`

---

### HU-002: Listar Todos las Libros

**Como** usuario del sistema
**Quiero** ver un listado de todos las Libros registradas
**Para** consultar la información almacenada

#### Criterios de Aceptación

```gherkin
Escenario: Listar todas las Libros con Ficha Bibliografica
  Dado que existen Libros en el sistema
  Cuando el usuario selecciona "Listar Libros"
  Y elige opción "1" (listar todos)
  Entonces el sistema muestra todas las Libros no eliminadas
  Y para cada Libro con Ficha Bibliografica muestra "Ficha Bibliografica: [isbn] [numero]"

Escenario: Listar Libros sin Ficha Bibliografica
  Dado que existe Libro sin Ficha Bibliografica asociado
  Cuando el usuario lista todas las Libros
  Entonces el sistema muestra la Libro sin línea de Ficha Bibliografica

Escenario: No hay Libros en el sistema
  Dado que no existen Libros activas
  Cuando el usuario lista todas las Libros
  Entonces el sistema muestra "No se encontraron Libros."
```

#### Reglas de Negocio Aplicables

- **RN-006**: Solo se listan Libros con `eliminado = FALSE`
- **RN-007**: El Ficha Bibliografica se obtiene mediante LEFT JOIN
- **RN-008**: Si `Ficha Bibliografica_id` es NULL, no se muestra Ficha Bibliografica

#### Implementación Técnica

- **Clase**: `MenuHandler.listarLibros()` (líneas 49-82, subopción 1)
- **Servicio**: `LibroserviceImpl.getAll()`
- **DAO**: `LibroDAO.getAll()` con `SELECT_ALL_SQL`
- **Query**:
  ```sql
  SELECT p.id, p.autor, p.autor, p.autor, p.Ficha Bibliografica_id,
         d.id AS dom_id, d.isbn, d.numero
  FROM Libros p LEFT JOIN Ficha Bibliograficas d ON p.Ficha Bibliografica_id = d.id
  WHERE p.eliminado = FALSE
  ```

---

### HU-003: Buscar Libros por autor o autor

**Como** usuario del sistema
**Quiero** buscar Libros por autor o autor
**Para** encontrar rápidamente una Libro específica

#### Criterios de Aceptación

```gherkin
Escenario: Buscar por autor con coincidencia parcial
  Dado que existen Libros "Juan Pérez" y "Juana García"
  Cuando el usuario busca por "Jua"
  Entonces el sistema muestra ambas Libros

Escenario: Buscar por autor
  Dado que existen Libros "Juan Pérez" y "María Pérez"
  Cuando el usuario busca por "Pérez"
  Entonces el sistema muestra ambas Libros

Escenario: Búsqueda sin resultados
  Dado que no existen Libros con "Rodríguez"
  Cuando el usuario busca por "Rodríguez"
  Entonces el sistema muestra "No se encontraron Libros."

Escenario: Búsqueda con espacios
  Dado que el usuario busca por "  Juan  " (con espacios)
  Cuando se ejecuta la búsqueda
  Entonces el sistema elimina espacios y busca por "Juan"
```

#### Reglas de Negocio Aplicables

- **RN-009**: La búsqueda es case-insensitive
- **RN-010**: Se busca con LIKE %texto%
- **RN-011**: Busca en autor OR titulo
- **RN-012**: Espacios se eliminan automáticamente
- **RN-013**: No se permiten búsquedas vacías

#### Implementación Técnica

- **Clase**: `MenuHandler.listarLibros()` (líneas 49-82, subopción 2, línea 59 con trim())
- **Servicio**: `LibroserviceImpl.buscarPorautorautor()`
- **DAO**: `LibroDAO.buscarPorautorautor()` con `SEARCH_BY_NAME_SQL`
- **Query**:
  ```sql
  WHERE p.eliminado = FALSE AND (p.autor LIKE ? OR p.autor LIKE ?)
  ```
- **Parámetros**: `%filtro%` en ambos placeholders

---

### HU-004: Actualizar Libro

**Como** usuario del sistema
**Quiero** modificar los datos de una Libro existente
**Para** mantener la información actualizada

#### Criterios de Aceptación

```gherkin
Escenario: Actualizar solo autor
  Dado que existe Libro con ID 1, autor "Pérez"
  Cuando el usuario actualiza la Libro ID 1
  Y presiona Enter en autor y autor
  Y escribe "González" en autor
  Entonces el sistema actualiza solo el autor
  Y mantiene autor y autor sin cambios

Escenario: Actualizar con autor duplicado
  Dado que existen Libros con autor "111" y "222"
  Cuando el usuario intenta cambiar autor de Libro "222" a "111"
  Entonces el sistema muestra "Ya existe una Libro con el autor: 111"
  Y no actualiza el registro

Escenario: Actualizar con mismo autor
  Dado que existe Libro con ID 1, autor "12345678"
  Cuando el usuario actualiza otros campos manteniendo el mismo autor
  Entonces el sistema permite la actualización
  Y no muestra error de autor duplicado

Escenario: Agregar Ficha Bibliografica a Libro sin Ficha Bibliografica
  Dado que Libro ID 1 no tiene Ficha Bibliografica
  Cuando el usuario actualiza la Libro
  Y responde "s" a agregar Ficha Bibliografica
  Y ingresa isbn y número
  Entonces el sistema crea el Ficha Bibliografica
  Y lo asocia a la Libro
```

#### Reglas de Negocio Aplicables

- **RN-014**: Se valida autor único excepto para la misma Libro
- **RN-015**: Campos vacíos (Enter) mantienen valor original
- **RN-016**: Se requiere ID > 0 para actualizar
- **RN-017**: Se puede agregar o actualizar Ficha Bibliografica durante actualización
- **RN-018**: Trim se aplica antes de validar si el campo está vacío

#### Implementación Técnica

- **Clase**: `MenuHandler.actualizarLibro()` (líneas 84-119)
- **Servicio**: `LibroserviceImpl.actualizar()`
- **Validación**: `validateautorUnique(autor, LibroId)` permite mismo autor
- **Pattern**:
  ```java
  String titulo = scanner.nextLine().trim();
  if (!titulo.isEmpty()) {
      p.setautor(titulo);
  }
  ```

---

### HU-005: Eliminar Libro

**Como** usuario del sistema
**Quiero** eliminar una Libro del sistema
**Para** mantener solo registros activos

#### Criterios de Aceptación

```gherkin
Escenario: Eliminar Libro existente
  Dado que existe Libro con ID 1
  Cuando el usuario elimina la Libro ID 1
  Entonces el sistema marca eliminado = TRUE
  Y muestra "Libro eliminada exitosamente."

Escenario: Eliminar Libro inexistente
  Dado que no existe Libro con ID 999
  Cuando el usuario intenta eliminar Libro ID 999
  Entonces el sistema muestra "No se encontró Libro con ID: 999"

Escenario: Libro eliminada no aparece en listados
  Dado que se eliminó Libro ID 1
  Cuando el usuario lista todas las Libros
  Entonces la Libro ID 1 no aparece en los resultados
```

#### Reglas de Negocio Aplicables

- **RN-019**: Eliminación es lógica, no física
- **RN-020**: Se ejecuta `UPDATE Libros SET eliminado = TRUE`
- **RN-021**: El Ficha Bibliografica asociado NO se elimina automáticamente
- **RN-022**: Se verifica `rowsAffected` para confirmar eliminación

#### Implementación Técnica

- **Clase**: `MenuHandler.eliminarLibro()` (líneas 121-130)
- **Servicio**: `LibroserviceImpl.eliminar()`
- **DAO**: `LibroDAO.eliminar()` con `DELETE_SQL`
- **Query**: `UPDATE Libros SET eliminado = TRUE WHERE id = ?`

---

## Épica 2: Gestión de Ficha Bibliografica

### HU-006: Crear Ficha Bibliografica Independiente

**Como** usuario del sistema
**Quiero** crear un Ficha Bibliografica sin asociarlo a ninguna Libro
**Para** tener Ficha Bibliograficas disponibles para asignación posterior

#### Criterios de Aceptación

```gherkin
Escenario: Crear Ficha Bibliografica válido
  Dado que el usuario selecciona "Crear Ficha Bibliografica"
  Cuando ingresa isbn "Belgrano", número "456"
  Entonces el sistema crea el Ficha Bibliografica con ID autogenerado
  Y muestra "Ficha Bibliografica creado exitosamente con ID: X"

Escenario: Crear Ficha Bibliografica con campos vacíos
  Dado que el usuario selecciona "Crear Ficha Bibliografica"
  Cuando deja la isbn vacía
  Entonces el sistema muestra "La isbn no puede estar vacía"
  Y no crea el Ficha Bibliografica
```

#### Reglas de Negocio Aplicables

- **RN-023**: titulo y autor son obligatorios
- **RN-024**: Se eliminan espacios iniciales y finales
- **RN-025**: ID se genera automáticamente

#### Implementación Técnica

- **Clase**: `MenuHandler.crearFicha BibliograficaIndependiente()` (líneas 132-140)
- **Helper**: `MenuHandler.crearFicha Bibliografica()` (líneas 258-264) con trim()
- **Servicio**: `Ficha BibliograficaServiceImpl.insertar()`
- **DAO**: `Ficha BibliograficaDAO.insertar()` con `INSERT_SQL`

---

### HU-007: Listar Ficha Bibliograficas

**Como** usuario del sistema
**Quiero** ver todos las Ficha Bibliograficas registrados
**Para** consultar fichas disponibles

#### Criterios de Aceptación

```gherkin
Escenario: Listar Ficha Bibliograficas existentes
  Dado que existen Ficha Bibliograficas en el sistema
  Cuando el usuario selecciona "Listar Ficha Bibliograficas"
  Entonces el sistema muestra ID, isbn y número de cada Ficha Bibliografica
  Y solo muestra Ficha Bibliograficas con eliminado = FALSE

Escenario: No hay Ficha Bibliograficas
  Dado que no existen Ficha Bibliograficas activos
  Cuando el usuario lista Ficha Bibliograficas
  Entonces el sistema muestra "No se encontraron Ficha Bibliograficas."
```

#### Reglas de Negocio Aplicables

- **RN-026**: Solo se listan Ficha Bibliograficas con `eliminado = FALSE`
- **RN-027**: Se muestran tanto Ficha Bibliograficas asociados como independientes

#### Implementación Técnica

- **Clase**: `MenuHandler.listarFichaBibliograficas()` (líneas 142-155)
- **Servicio**: `Ficha BibliograficaServiceImpl.getAll()`
- **DAO**: `Ficha BibliograficaDAO.getAll()` con `SELECT_ALL_SQL`
- **Query**: `SELECT * FROM FichaBibliografica WHERE eliminado = FALSE`

---

### HU-008: Eliminar Ficha Bibliografica por ID (Operación Peligrosa)

**Como** usuario del sistema
**Quiero** eliminar un Ficha Bibliografica directamente por su ID
**Para** remover fichas no utilizadas

⚠️ **ADVERTENCIA**: Esta operación puede dejar referencias huérfanas si el Ficha Bibliografica está asociado a una Libro

#### Criterios de Aceptación

```gherkin
Escenario: Eliminar Ficha Bibliografica no asociado
  Dado que existe Ficha Bibliografica ID 5 sin Libros asociadas
  Cuando el usuario elimina Ficha Bibliografica ID 5
  Entonces el sistema marca eliminado = TRUE
  Y muestra "Ficha Bibliografica eliminado exitosamente."

Escenario: Eliminar Ficha Bibliografica asociado (problema)
  Dado que existe Ficha Bibliografica ID 1 asociado a Libro ID 10
  Cuando el usuario elimina Ficha Bibliografica ID 1 por esta opción
  Entonces el sistema marca el Ficha Bibliografica como eliminado
  Pero la Libro ID 10 mantiene Ficha Bibliografica_id = 1
  Y el LEFT JOIN retornará NULL para el Ficha Bibliografica
  Y queda una referencia huérfana en la base de datos
```

#### Reglas de Negocio Aplicables

- **RN-028**: Eliminación es lógica
- **RN-029**: ⚠️ NO verifica si está asociado a Libro
- **RN-030**: Puede causar referencias huérfanas
- **RN-031**: Usar HU-010 como alternativa segura

#### Implementación Técnica

- **Clase**: `MenuHandler.eliminarFicha BibliograficaPorId()` (líneas 187-196)
- **Servicio**: `Ficha BibliograficaServiceImpl.eliminar()`
- **DAO**: `Ficha BibliograficaDAO.eliminar()`
- **Limitación**: No verifica `Libros.Ficha Bibliografica_id` antes de eliminar

---

### HU-009: Actualizar Ficha Bibliografica por ID

**Como** usuario del sistema
**Quiero** actualizar un Ficha Bibliografica usando su ID
**Para** corregir fichas incorrectas

#### Criterios de Aceptación

```gherkin
Escenario: Actualizar isbn de Ficha Bibliografica
  Dado que existe Ficha Bibliografica ID 1 con isbn "San Martín"
  Cuando el usuario actualiza Ficha Bibliografica ID 1
  Y escribe "Belgrano" en isbn
  Y presiona Enter en número
  Entonces el sistema actualiza solo la isbn
  Y mantiene el número sin cambios

Escenario: Actualizar Ficha Bibliografica inexistente
  Dado que no existe Ficha Bibliografica ID 999
  Cuando el usuario intenta actualizarlo
  Entonces el sistema muestra "Ficha Bibliografica no encontrado."
```

#### Reglas de Negocio Aplicables

- **RN-032**: Se permite actualizar cualquier Ficha Bibliografica por ID
- **RN-033**: Campos vacíos mantienen valor original
- **RN-034**: La actualización afecta a todas las Libros asociadas

#### Implementación Técnica

- **Clase**: `MenuHandler.actualizarFichaBibliograficaPorId()` (líneas 157-185)
- **Servicio**: `Ficha BibliograficaServiceImpl.actualizar()`
- **DAO**: `Ficha BibliograficaDAO.actualizar()` con `UPDATE_SQL`
- **Pattern**: Usa `.trim()` y verifica `isEmpty()`

---

## Épica 3: Operaciones Asociadas

### HU-010: Eliminar Ficha Bibliografica por Libro (Operación Segura)

**Como** usuario del sistema
**Quiero** eliminar el Ficha Bibliografica asociado a una Libro específica
**Para** remover la dirección sin dejar referencias huérfanas

✅ **RECOMENDADO**: Esta es la forma segura de eliminar un Ficha Bibliografica asociado

#### Criterios de Aceptación

```gherkin
Escenario: Eliminar Ficha Bibliografica de Libro correctamente
  Dado que Libro ID 1 tiene Ficha Bibliografica ID 5
  Cuando el usuario elimina Ficha Bibliografica por Libro ID 1
  Entonces el sistema primero actualiza Libro.Ficha Bibliografica_id = NULL
  Y luego marca Ficha Bibliografica ID 5 como eliminado = TRUE
  Y muestra "Ficha Bibliografica eliminado exitosamente y referencia actualizada."

Escenario: Libro sin Ficha Bibliografica
  Dado que Libro ID 1 no tiene Ficha Bibliografica
  Cuando el usuario intenta eliminar su Ficha Bibliografica
  Entonces el sistema muestra "La Libro no tiene Ficha Bibliografica asociado."
  Y no ejecuta ninguna operación

Escenario: Validación de pertenencia
  Dado que Libro ID 1 tiene Ficha Bibliografica ID 5
  Cuando el servicio intenta eliminar Ficha Bibliografica ID 7 de Libro ID 1
  Entonces el sistema muestra "El Ficha Bibliografica no pertenece a esta Libro"
  Y no elimina nada
```

#### Reglas de Negocio Aplicables

- **RN-035**: Se actualiza la FK antes de eliminar
- **RN-036**: Se valida que el Ficha Bibliografica pertenezca a la Libro
- **RN-037**: Operación en dos pasos: UPDATE Libro → DELETE Ficha Bibliografica
- **RN-038**: Sin transacción explícita, pero orden correcto previene huérfanos

#### Implementación Técnica

- **Clase**: `MenuHandler.eliminarFicha BibliograficaPorLibro()` (líneas 234-256)
- **Servicio**: `LibroserviceImpl.eliminarFicha BibliograficaDeLibro()` (líneas 88-105)
- **Flujo**:
  1. Valida IDs > 0
  2. Obtiene Libro por ID
  3. Valida que tenga Ficha Bibliografica
  4. Valida que el Ficha Bibliografica_id coincida
  5. `Libro.setFicha Bibliografica(null)`
  6. `LibroDAO.actualizar(Libro)` → Ficha Bibliografica_id = NULL
  7. `Ficha BibliograficaServiceImpl.eliminar(Ficha BibliograficaId)` → eliminado = TRUE

#### Comparación HU-008 vs HU-010

| Aspecto | HU-008 (Por ID) | HU-010 (Por Libro) |
|---------|-----------------|----------------------|
| **Validación** | No verifica asociación | Verifica pertenencia |
| **Referencias** | Puede dejar huérfanas | Actualiza FK primero |
| **Seguridad** | ⚠️ Peligroso | ✅ Seguro |
| **Uso recomendado** | Solo para Ficha Bibliograficas independientes | Para Ficha Bibliograficas asociados |

---

### HU-011: Actualizar Ficha Bibliografica por Libro

**Como** usuario del sistema
**Quiero** actualizar el Ficha Bibliografica de una Libro específica
**Para** modificar su dirección sin afectar otros Ficha Bibliograficas

#### Criterios de Aceptación

```gherkin
Escenario: Actualizar Ficha Bibliografica de Libro
  Dado que Libro ID 1 tiene Ficha Bibliografica con isbn "San Martín"
  Cuando el usuario actualiza Ficha Bibliografica por Libro ID 1
  Y escribe "Belgrano" en isbn
  Entonces el sistema actualiza el Ficha Bibliografica de esa Libro
  Y muestra "Ficha Bibliografica actualizado exitosamente."

Escenario: Libro sin Ficha Bibliografica
  Dado que Libro ID 1 no tiene Ficha Bibliografica
  Cuando el usuario intenta actualizar su Ficha Bibliografica
  Entonces el sistema muestra "La Libro no tiene Ficha Bibliografica asociado."
```

#### Reglas de Negocio Aplicables

- **RN-039**: Solo actualiza el Ficha Bibliografica de la Libro especificada
- **RN-040**: Si varias Libros comparten Ficha Bibliografica, todas se afectan
- **RN-041**: Se requiere que la Libro tenga Ficha Bibliografica asociado

#### Implementación Técnica

- **Clase**: `MenuHandler.actualizarFicha BibliograficaPorLibro()` (líneas 198-232)
- **Servicio**: `Ficha BibliograficaServiceImpl.actualizar()`
- **Flujo**:
  1. Obtiene Libro por ID
  2. Valida que tenga Ficha Bibliografica (`p.getFicha Bibliografica() != null`)
  3. Captura nuevos valores con trim()
  4. Actualiza objeto Ficha Bibliografica
  5. Llama a `Ficha BibliograficaService.actualizar()`

---

## Reglas de Negocio

### Validación de Datos (RN-001 a RN-013)

| Código | Regla | Implementación |
|--------|-------|----------------|
| RN-001 | autor,  y autor son obligatorios | `LibroserviceImpl.validateLibro()` |
| RN-002 | autor debe ser único en el sistema | `LibroserviceImpl.validateautorUnique()` + DB UNIQUE constraint |
| RN-003 | Espacios iniciales/finales se eliminan | `.trim()` en MenuHandler |
| RN-004 | IDs se generan automáticamente | AUTO_INCREMENT en BD |
| RN-005 | Ficha Bibliografica es opcional en Libro | FK nullable |
| RN-009 | Búsquedas son case-insensitive | MySQL default collation |
| RN-010 | Búsqueda con LIKE %texto% | `LibroDAO.SEARCH_BY_NAME_SQL` |
| RN-013 | No se permiten búsquedas vacías | Validación en service |

### Operaciones de Base de Datos (RN-014 a RN-027)

| Código | Regla | Implementación |
|--------|-------|----------------|
| RN-014 | Validación antes de persistir | Service layer valida antes de llamar DAO |
| RN-015 | Campos vacíos mantienen valor original | Pattern `if (!x.isEmpty())` |
| RN-016 | ID > 0 requerido para update/delete | Service valida `id > 0` |
| RN-019 | Eliminación es lógica | `UPDATE tabla SET eliminado = TRUE` |
| RN-020 | Soft delete en UPDATE no DELETE | Todos los DAOs usan UPDATE |
| RN-022 | Verificación de rowsAffected | Todos los UPDATE/DELETE verifican |
| RN-026 | Solo listar no eliminados | `WHERE eliminado = FALSE` en todas las queries |

### Integridad Referencial (RN-028 a RN-041)

| Código | Regla | Implementación |
|--------|-------|----------------|
| RN-028 | HU-008 no verifica referencias | `Ficha BibliograficaDAO.eliminar()` sin validación |
| RN-029 | Puede causar referencias huérfanas | FK apunta a Ficha Bibliografica eliminado |
| RN-030 | HU-010 es alternativa segura | `LibroserviceImpl.eliminarFicha BibliograficaDeLibro()` |
| RN-035 | Actualizar FK antes de eliminar | Orden: Libro.setFicha Bibliografica(null) → actualizar → eliminar |
| RN-036 | Validar pertenencia | Verifica `Libro.getFicha Bibliografica().getId() == Ficha BibliograficaId` |
| RN-037 | Operación en dos pasos | UPDATE Libros → UPDATE Ficha Bibliograficas |
| RN-040 | Compartir Ficha Bibliografica afecta a todos | Un Ficha Bibliografica puede estar en varias Libros |

### Transacciones y Coordinación (RN-042 a RN-051)

| Código | Regla | Implementación |
|--------|-------|----------------|
| RN-042 | Libroservice coordina con Ficha BibliograficaService | `LibroserviceImpl` usa `Ficha BibliograficaServiceImpl` |
| RN-043 | Insertar Ficha Bibliografica antes que Libro | `LibroserviceImpl.insertar()` líneas 28-34 |
| RN-044 | Try-with-resources para recursos | Todas las conexiones, statements, resultsets |
| RN-045 | PreparedStatements para prevenir SQL injection | 100% de queries |
| RN-046 | LEFT JOIN para relación opcional | Todas las queries de LibroDAO |
| RN-047 | NULL seguro en FK | `setFicha BibliograficaId()` usa `stmt.setNull(Types.INTEGER)` |
| RN-048 | TransactionManager soporta rollback | AutoCloseable con rollback en close() |
| RN-049 | Equals/HashCode de Libro basado en autor | autor es único |
| RN-050 | Equals/HashCode de Ficha Bibliografica basado en isbn+numero | Comparación semántica |
| RN-051 | Scanner se cierra al salir | `AppMenu.run()` línea 37 |

---

## Modelo de Datos

CREATE TABLE ficha_bibliografica (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    eliminado BOOLEAN DEFAULT FALSE,
    isbn VARCHAR(17) UNIQUE NOT NULL,
    clasificacionDewey VARCHAR(20),
    estanteria VARCHAR(20),
    idioma VARCHAR(30)
);

CREATE TABLE libro (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    eliminado BOOLEAN DEFAULT FALSE,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(120) NOT NULL,
    editorial VARCHAR(100),
    anioEdicion INT,
    ficha_bibliografica_id BIGINT UNIQUE,
    CONSTRAINT fk_libro_ficha FOREIGN KEY (ficha_bibliografica_id)
        REFERENCES ficha_bibliografica(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

### Diagrama Entidad-Relación

```


+--------------------+        1 ──────── 1        +---------------------------+
|      LIBRO         |----------------------------|   FICHA_BIBLIOGRAFICA     |
+--------------------+  0..1                       +---------------------------+
| id (PK)            |                             | id (PK)                  |
| titulo (NOT NULL)  |                             | isbn (UNIQUE, NOT NULL) |
| autor  (NOT NULL)  |                             | clasificacionDewey       |
| editorial          |                             | estanteria              |
| anioEdicion        |                             | idioma                  |
| eliminado (bool)   |                             | eliminado (bool)        |
| ficha_bibliografica_id (FK, UNIQUE)             |
+--------------------+                             +---------------------------+




```

### Constraints y Validaciones

```sql
-- Constraint en base de datos
ALTER TABLE Libros ADD CONSTRAINT uk_autor UNIQUE (autor);

-- FK nullable permite Libros sin Ficha Bibliografica
ALTER TABLE Libros ADD CONSTRAINT fk_Ficha Bibliografica
  FOREIGN KEY (Ficha Bibliografica_id) REFERENCES Ficha Bibliograficas(id);

-- Índices recomendados para performance
CREATE INDEX idx_Libro_autor ON Libro(autor);
CREATE INDEX idx_Libro_titulo ON Libro(titulo);
CREATE INDEX idx_Libro_eliminado ON Libro(eliminado);
CREATE INDEX idx_FichaBibliografica_eliminado ON FichaBibliograficas(eliminado);
```

### Queries Principales

#### SELECT con JOIN
```sql
SELECT p.id, p.autor, p.autor, p.FichaBibliografica_id,
       d.id AS dom_id, d.isbn, d.numero
FROM Libros p
LEFT JOIN FichaBibliografica d ON p.FichaBibliografica_id = d.id
WHERE p.eliminado = FALSE
```

#### Búsqueda por autor/autor
```sql
SELECT p.id, p.autor,  p.titulo, p.FichaBibliografica_id,
       d.id AS dom_id, d.isbn, d.numero
FROM Libro p
LEFT JOIN FichaBibliograficas d ON p.FichaBibliografica_id = d.id
WHERE p.eliminado = FALSE
  AND (p.autor LIKE ? OR p.autor LIKE ?)
```

#### Búsqueda por autor
```sql
SELECT p.id, p.autor, p.autor, p.autor, p.FichaBibliografica_id,
       d.id AS dom_id, d.isbn, d.numero
FROM Libro p
LEFT JOIN FICHA_BIBLIOGRAFICA d ON p.FichaBibliografica_id = d.id
WHERE p.eliminado = FALSE AND p.autor = ?
```

---

## Flujos Técnicos Críticos

### Flujo 1: Crear Libro con Ficha Bibliografica

```
Usuario (MenuHandler)
    ↓ captura datos con .trim()
LibroserviceImpl.insertar()
    ↓ validateLibro()
    ↓ validateautorUnique(autor, null)
    ↓ if Ficha Bibliografica != null && FichaBibliografica.id == 0:
Ficha BibliograficaServiceImpl.insertar()
    ↓ validateFicha Bibliografica()
    ↓ Ficha BibliograficaDAO.insertar()
        ↓ INSERT Ficha Bibliograficas
        ↓ obtiene ID autogenerado
        ↓ Ficha Bibliografica.setId(generatedId)
    ↓ return
LibroserviceImpl continúa
    ↓ LibroDAO.insertar(Libro)
        ↓ INSERT Libros (con Ficha Bibliografica_id)
        ↓ obtiene ID autogenerado
        ↓ Libro.setId(generatedId)
    ↓ return
Usuario recibe: "Libro creada exitosamente con ID: X"
```

### Flujo 2: Eliminar Ficha Bibliografica Seguro (HU-010)

```
Usuario (MenuHandler)
    ↓ ingresa LibroId
LibroserviceImpl.eliminarFicha BibliograficaDeLibro(LibroId, Ficha BibliograficaId)
    ↓ valida LibroId > 0 && Ficha BibliograficaId > 0
    ↓ Libro = LibroDAO.getById(LibroId)
    ↓ if Libro == null: throw "Libro no encontrada"
    ↓ if Libro.getFicha Bibliografica() == null: throw "Sin Ficha Bibliografica"
    ↓ if Libro.getFicha Bibliografica().getId() != Ficha BibliograficaId:
        throw "Ficha Bibliografica no pertenece a esta Libro"
    ↓ Libro.setFicha Bibliografica(null)
    ↓ LibroDAO.actualizar(Libro)
        ↓ UPDATE Libros SET Ficha Bibliografica_id = NULL WHERE id = LibroId
    ↓ Ficha BibliograficaServiceImpl.eliminar(Ficha BibliograficaId)
        ↓ UPDATE Ficha Bibliograficas SET eliminado = TRUE WHERE id = Ficha BibliograficaId
    ↓ return
Usuario recibe: "Ficha Bibliografica eliminado exitosamente y referencia actualizada."
```

### Flujo 3: Validación autor Único en Update

```
Usuario actualiza Libro
    ↓ LibroserviceImpl.actualizar(Libro)
        ↓ validateLibro(Libro)
        ↓ validateautorUnique(Libro.getautor(), Libro.getId())
            ↓ existente = LibroDAO.buscarPorautor(autor)
            ↓ if existente != null:
                ↓ if LibroId == null || existente.getId() != LibroId:
                    ✗ throw "Ya existe una Libro con el autor: X"
                ↓ else:
                    ✓ return (es la misma Libro, OK)
            ↓ else:
                ✓ return (autor no existe, OK)
        ↓ LibroDAO.actualizar(Libro)
    ↓ return
```

---

## Resumen de Operaciones del Menú

| Opción | Operación | Handler | HU |
|--------|-----------|---------|---|
| 1 | Crear Libro | `crearLibro()` | HU-001 |
| 2 | Listar Libros | `listarLibros()` | HU-002, HU-003 |
| 3 | Actualizar Libro | `actualizarLibro()` | HU-004 |
| 4 | Eliminar Libro | `eliminarLibro()` | HU-005 |
| 5 | Buscar Libr Por Autor | `buscarLibroPorAutor()` | HU-006 |
| 6 | Leer Libro por id | ` leerLibroPorId()` | HU-007 |
| 0 | Salir | Sets `running = false` | - |

---

## Documentación Relacionada

- **README.md**: Guía de instalación, configuración y uso
- **CLAUDE.md**: Documentación técnica para desarrollo, arquitectura detallada, patrones de código

---

**Versión**: 1.0
**Total Historias de Usuario**: 11
**Total Reglas de Negocio**: 51
**Arquitectura**: 4 capas (Main → Service → DAO → Models)
