# Diagrama UML de clases – CrediYa

> GitHub dibuja este diagrama automáticamente (Mermaid). Para editarlo o exportarlo a imagen
> puede pegarlo en <https://mermaid.live>.

## 1. Modelo de dominio

```mermaid
classDiagram
    direction LR

    class Identificable {
        <<interface>>
        +getId() int
        +setId(int)
    }

    class Persona {
        <<abstract>>
        -int id
        -String nombre
        -String documento
        -String correo
        +getTipo()* String
        +getDetalle()* String
    }

    class Empleado {
        -Rol rol
        -BigDecimal salario
        +getTipo() String
        +getDetalle() String
    }

    class Cliente {
        -String telefono
        +getTipo() String
        +getDetalle() String
    }

    class Rol {
        <<enumeration>>
        ASESOR
        COBRADOR
        ANALISTA
        ADMINISTRADOR
    }

    class Prestamo {
        -int id
        -int clienteId
        -int empleadoId
        -BigDecimal monto
        -BigDecimal interes
        -int cuotas
        -LocalDate fechaInicio
        -EstadoPrestamo estado
        -BigDecimal montoTotal
        -BigDecimal valorCuota
        -BigDecimal saldoPendiente
        +getFechaVencimiento() LocalDate
        +isActivo() boolean
        +isVencido(LocalDate) boolean
        +isEnMora(LocalDate) boolean
        +montoEnMora(LocalDate) BigDecimal
        +aplicarAbono(BigDecimal)
    }

    class EstadoPrestamo {
        <<enumeration>>
        PENDIENTE
        PAGADO
    }

    class Pago {
        -int id
        -int prestamoId
        -LocalDate fechaPago
        -BigDecimal monto
    }

    Identificable <|.. Persona
    Identificable <|.. Prestamo
    Identificable <|.. Pago
    Persona <|-- Empleado
    Persona <|-- Cliente
    Empleado --> Rol
    Prestamo --> EstadoPrestamo
    Cliente "1" -- "0..*" Prestamo : solicita
    Empleado "1" -- "0..*" Prestamo : otorga
    Prestamo "1" -- "0..*" Pago : recibe
```

## 2. Persistencia, servicios y patrones

```mermaid
classDiagram
    direction TB

    class Repositorio~T~ {
        <<interface>>
        +guardar(T) T
        +actualizar(T)
        +buscarPorId(int) Optional~T~
        +listar() List~T~
    }

    class ArchivoRepositorio~T~ {
        <<abstract>>
        -Path archivo
        -Map~Integer,T~ datos
        #aLinea(T)* String
        #desdeCampos(String[])* T
        +reemplazarTodo(Collection~T~)
    }

    class JdbcRepositorio~T~ {
        <<abstract>>
        #ConexionDB conexionDB
        #tabla()* String
        #columnas()* List~String~
        #asignarParametros(PreparedStatement, T, int)* int
        #mapear(ResultSet)* T
    }

    class RepositorioEspejo~T~ {
        -Repositorio~T~ principal
        -ArchivoRepositorio~T~ espejo
        +inicializar() int
    }

    class RepositorioFactory {
        -Modo modo
        +crear(Configuracion, boolean)$ RepositorioFactory
    }

    class ConexionDB {
        <<singleton>>
        +getInstancia()$ ConexionDB
        +obtenerConexion() Connection
        +probarConexion() boolean
    }

    class Configuracion {
        <<singleton>>
        +getInstancia()$ Configuracion
    }

    class CalculadoraInteres {
        <<interface>>
        +calcularMontoTotal(BigDecimal, BigDecimal, int) BigDecimal
        +calcularCuota(BigDecimal, int) BigDecimal
    }
    class InteresSimple
    class InteresCompuesto

    class EmpleadoServicio
    class ClienteServicio
    class PrestamoServicio
    class PagoServicio
    class ReporteServicio

    class MenuBase {
        <<abstract>>
        +iniciar()
        #titulo()* String
        #opciones()* String[]
        #ejecutar(int)*
    }
    class MenuPrincipal
    class MenuEmpleados
    class MenuClientes
    class MenuPrestamos
    class MenuPagos
    class MenuReportes

    Repositorio <|.. ArchivoRepositorio
    Repositorio <|.. JdbcRepositorio
    Repositorio <|.. RepositorioEspejo
    RepositorioEspejo o-- JdbcRepositorio : principal
    RepositorioEspejo o-- ArchivoRepositorio : espejo
    ArchivoRepositorio <|-- ArchivoEmpleadoRepositorio
    ArchivoRepositorio <|-- ArchivoClienteRepositorio
    ArchivoRepositorio <|-- ArchivoPrestamoRepositorio
    ArchivoRepositorio <|-- ArchivoPagoRepositorio
    JdbcRepositorio <|-- JdbcEmpleadoRepositorio
    JdbcRepositorio <|-- JdbcClienteRepositorio
    JdbcRepositorio <|-- JdbcPrestamoRepositorio
    JdbcRepositorio <|-- JdbcPagoRepositorio
    JdbcRepositorio --> ConexionDB
    ConexionDB --> Configuracion
    RepositorioFactory ..> RepositorioEspejo : crea
    RepositorioFactory ..> ArchivoRepositorio : crea

    CalculadoraInteres <|.. InteresSimple
    CalculadoraInteres <|.. InteresCompuesto

    EmpleadoServicio --> Repositorio
    ClienteServicio --> Repositorio
    PrestamoServicio --> Repositorio
    PrestamoServicio --> CalculadoraInteres
    PrestamoServicio --> ClienteServicio
    PrestamoServicio --> EmpleadoServicio
    PagoServicio --> PrestamoServicio
    ReporteServicio --> PrestamoServicio
    ReporteServicio --> PagoServicio

    MenuBase <|-- MenuPrincipal
    MenuBase <|-- MenuEmpleados
    MenuBase <|-- MenuClientes
    MenuBase <|-- MenuPrestamos
    MenuBase <|-- MenuPagos
    MenuBase <|-- MenuReportes
```
