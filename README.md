# CrediYa – Sistema de Cobros de Cartera

Aplicación de consola en **Java 17** para que **CrediYa S.A.S.** gestione empleados, clientes, préstamos y pagos.
Guarda la información en **MySQL (JDBC)** y, al mismo tiempo, en **archivos de texto** (`datos/*.txt`).

## Contenido

- [Funcionalidades](#funcionalidades)
- [Requisitos](#requisitos)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Diseño](#diseño)
- [Reglas de negocio](#reglas-de-negocio)
- [Ejemplos de uso](#ejemplos-de-uso)
- [Archivos de datos](#archivos-de-datos)

## Funcionalidades

| Módulo | Qué permite hacer |
|---|---|
| **Empleados** | Registrar empleados (nombre, documento, rol, correo, salario), listarlos, consultar uno por id o documento y filtrarlos por rol. |
| **Clientes** | Registrar clientes (nombre, documento, correo, teléfono), listarlos, buscarlos por id, documento o nombre y ver sus préstamos con el saldo total. |
| **Préstamos** | Simular un crédito, crear préstamos asociando cliente y empleado (el **monto total con interés** y la **cuota mensual** se calculan solos), listarlos, filtrarlos por estado, ver el detalle y cambiar el estado (pendiente/pagado). |
| **Pagos** | Registrar abonos (el **saldo pendiente** se actualiza y el préstamo pasa a PAGADO cuando llega a cero), ver el histórico de pagos de un préstamo y el histórico general. |
| **Reportes** | Resumen de cartera, préstamos activos, préstamos **vencidos**, clientes **morosos**, cartera por empleado, top 5 de deudores, pagos en un rango de fechas, préstamos sobre un monto y exportación a `datos/reporte_cartera.txt`. Todo con **lambdas y Stream API**. |

## Requisitos

- JDK 17 o superior
- Maven 3.6 o superior
- MySQL 8 (opcional: sin MySQL la aplicación trabaja solo con archivos)

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/BL8X3R/PROYECTO--JAVA.git
cd PROYECTO--JAVA
```

### 2. Crear la base de datos

En MySQL Workbench abra y ejecute [`sql/crediya_db.sql`](sql/crediya_db.sql), o desde la terminal:

```bash
mysql -u root -p < sql/crediya_db.sql
```

> ⚠️ El script hace `DROP DATABASE IF EXISTS crediya_db`, así que borra una base anterior con ese nombre.

### 3. Configurar la conexión

Los valores por defecto están en `src/main/resources/config.properties` (usuario `root`, sin contraseña).
Para usar los suyos, cree un archivo `config.properties` en la carpeta desde donde ejecuta la aplicación. Sus valores reemplazan a los de por defecto, y el `.gitignore` evita que se suba al repositorio:

```properties
db.url=jdbc:mysql://localhost:3306/crediya_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota&connectTimeout=3000
db.usuario=root
db.clave=SU_CONTRASEÑA
datos.directorio=datos
interes.tipo=SIMPLE
```

O con variables de entorno, que tienen prioridad y evitan guardar la contraseña en un archivo:

```bash
export CREDIYA_DB_USER=root
export CREDIYA_DB_PASSWORD='SU_CONTRASEÑA'
```

### 4. Compilar y ejecutar

```bash
mvn package                      # genera target/crediya.jar y target/lib/
java -jar target/crediya.jar     # ejecutar
```

O con el script incluido: `./run.sh`.

Argumentos opcionales:

| Argumento | Efecto |
|---|---|
| `--demo` | Carga datos de ejemplo (3 empleados, 5 clientes, 6 préstamos y sus pagos) si no hay empleados registrados. |
| `--archivo` | Trabaja solo con archivos aunque MySQL esté disponible. |

### Modos de persistencia

Al iniciar, la aplicación intenta conectarse a MySQL:

- **Con MySQL disponible** → modo `MySQL + archivos`. MySQL es la fuente principal y después de cada cambio los `.txt` se reescriben con su contenido. Si una tabla está vacía y su `.txt` tiene datos, se **importan** a MySQL conservando los ids (así los datos de ejemplo de `datos/` pasan a la base la primera vez).
- **Sin MySQL** → modo `solo archivos`, con un aviso en pantalla. Todo funciona igual usando los `.txt`.

## Estructura del proyecto

```
PROYECTO--JAVA/
├── pom.xml
├── run.sh
├── README.md
├── sql/crediya_db.sql                 Script de base de datos (ajustado)
├── docs/diagrama-uml.md               Diagrama UML de clases (Mermaid)
├── datos/                             Archivos generados (empleados.txt, clientes.txt, ...)
└── src/main/
    ├── resources/config.properties
    └── java/com/crediya/
        ├── App.java                   Punto de entrada: arma las dependencias
        ├── config/                    Configuracion y ConexionDB (Singleton)
        ├── modelo/                    Persona, Empleado, Cliente, Prestamo, Pago, enums
        ├── excepcion/                 CrediYaException y sus subclases
        ├── calculo/                   CalculadoraInteres (Strategy): simple y compuesto
        ├── repositorio/               Repositorio<T>, RepositorioEspejo, RepositorioFactory
        │   ├── archivo/               Implementaciones con archivos .txt
        │   └── jdbc/                  Implementaciones con MySQL (JDBC)
        ├── servicio/                  Reglas de negocio, reportes y datos demo
        └── ui/                        Consola, tablas y menús
```

## Diseño

El diagrama completo está en [`docs/diagrama-uml.md`](docs/diagrama-uml.md).

```mermaid
classDiagram
    Persona <|-- Empleado
    Persona <|-- Cliente
    Cliente "1" -- "0..*" Prestamo
    Empleado "1" -- "0..*" Prestamo
    Prestamo "1" -- "0..*" Pago
    class Persona {
        <<abstract>>
        +getTipo()* String
        +getDetalle()* String
    }
```

### Programación orientada a objetos

- **Herencia**: `Empleado` y `Cliente` extienden la clase abstracta `Persona`. Los repositorios concretos extienden `ArchivoRepositorio<T>` o `JdbcRepositorio<T>`. Los menús extienden `MenuBase`.
- **Polimorfismo**: `Persona.getTipo()` y `getDetalle()` se redefinen en cada subclase, y `Tablas.ficha(Persona)` muestra a cualquiera de las dos. Los servicios trabajan con `Repositorio<T>` sin saber si detrás hay archivos o MySQL.
- **Encapsulamiento**: atributos privados con getters y setters. Los cálculos de vencimiento y mora viven dentro de `Prestamo`.

### SOLID

- **S**: cada capa tiene una responsabilidad (modelo, persistencia, negocio, consola).
- **O**: se puede agregar otra forma de calcular intereses implementando `CalculadoraInteres`, sin tocar los servicios.
- **L**: cualquier `Repositorio<T>` puede reemplazar a otro.
- **I**: interfaces pequeñas (`Identificable`, `Repositorio<T>`, `CalculadoraInteres`).
- **D**: los servicios reciben sus dependencias por constructor y dependen de interfaces; `App` las conecta.

### Patrones de diseño

| Patrón | Dónde |
|---|---|
| Singleton | `Configuracion`, `ConexionDB` |
| Repository / DAO | `Repositorio<T>` y sus implementaciones |
| Factory | `RepositorioFactory`, `CalculadoraInteres.desdeTipo()` |
| Decorator | `RepositorioEspejo` (MySQL + copia en archivo) |
| Strategy | `CalculadoraInteres` → `InteresSimple`, `InteresCompuesto` |
| Template Method | `MenuBase.iniciar()`, `ArchivoRepositorio`, `JdbcRepositorio` |

### Manejo de excepciones

`CrediYaException` es la base, con tres subclases: `ValidacionException` (datos inválidos), `EntidadNoEncontradaException` (id inexistente) y `PersistenciaException` (envuelve `IOException` y `SQLException`). Los menús las capturan y muestran el mensaje sin cerrar la aplicación. La lectura por consola repite la pregunta si el dato no es válido.

### Colecciones, Streams y lambdas

- `LinkedHashMap<Integer, T>` en los repositorios de archivo.
- `ReporteServicio` usa `filter`, `map`, `reduce`, `sorted`, `limit`, `Collectors.groupingBy`, `counting`, `reducing`, `toMap` y `joining`.
- `filtrarPrestamos(Predicate<Prestamo>)` recibe cualquier condición como lambda, p. ej. `p -> p.getMonto().compareTo(minimo) > 0`.

## Reglas de negocio

- **Interés**: la tasa ingresada es **mensual**. Por defecto se usa interés simple:
  `monto total = monto + monto × (tasa / 100) × cuotas` y `cuota = monto total / cuotas`.
  Con `interes.tipo=COMPUESTO`: `monto total = monto × (1 + tasa / 100)^cuotas`.
- **Vencimiento**: la cuota *n* vence *n* meses después de la fecha de inicio. El préstamo vence con la última cuota.
- **Préstamo vencido**: sigue PENDIENTE y ya pasó la fecha de la última cuota.
- **Cliente moroso**: tiene al menos un préstamo pendiente en el que lo pagado es menor que lo que debía haber pagado a hoy (cuotas vencidas × valor de la cuota).
- **Abonos**: deben ser mayores que cero, no pueden superar el saldo y la fecha no puede ser anterior al inicio ni futura. Cuando el saldo llega a cero el préstamo pasa a **PAGADO**.
- **Cambio manual de estado**: a PAGADO deja el saldo en cero (pago por fuera del sistema o condonación). A PENDIENTE recalcula el saldo con los pagos registrados.
- No se permiten documentos repetidos entre empleados ni entre clientes. Se validan el formato del correo y del teléfono.

## Ejemplos de uso

**Simular un préstamo** (Préstamos → 1): $1.000.000 al 2 % mensual en 12 cuotas

```
── Interés simple mensual ──
  Monto:          $1.000.000,00
  Intereses:      $240.000,00
  Total a pagar:  $1.240.000,00
  Cuota mensual:  12 x $103.333,33
```

**Registrar un abono** (Pagos → 1)

```
Id del préstamo: 4
  Saldo pendiente: $832.000,00 | Cuota: $104.000,00
Valor del abono: 50000
Fecha del pago (AAAA-MM-DD, Enter = 2026-12-09):
✔ Abono registrado. Nuevo saldo: $782.000,00 | Estado: PENDIENTE
```

**Clientes morosos** (Reportes → 4)

```
ID   CLIENTE                  DOCUMENTO    TELÉFONO       PRÉSTAMOS            EN MORA           SALDO
4    Sofía Herrera            1004004004   3157654321     #4               $416.000,00     $832.000,00
1    Juan Rodríguez           1001001001   3001234567     #1               $413.333,36     $413.333,36
```

**Resumen de cartera** (Reportes → 1)

```
── Resumen al 2026-12-09 ──
  Préstamos: 6  (activos 5 | pagados 1 | vencidos 1)
  Capital prestado:   $8.800.000,00
  Total a recaudar:   $12.829.000,00
  Total recaudado:    $2.711.333,29
  Saldo de cartera:   $10.117.666,71
```

**Validaciones**

```
Correo: mal-correo
✘ Correo no válido: mal-correo
```

## Archivos de datos

Están en `datos/`. Una línea por registro, campos separados por `;` y la primera línea (con `#`) indica las columnas.

| Archivo | Columnas |
|---|---|
| `empleados.txt` | id;nombre;documento;rol;correo;salario |
| `clientes.txt` | id;nombre;documento;correo;telefono |
| `prestamos.txt` | id;cliente_id;empleado_id;monto;interes;cuotas;fecha_inicio;estado;monto_total;valor_cuota;saldo_pendiente |
| `pagos.txt` | id;prestamo_id;fecha_pago;monto |
| `reporte_cartera.txt` | Reporte generado desde Reportes → 9 |

Los archivos incluidos se generaron con `--demo` el 2026-12-09.
