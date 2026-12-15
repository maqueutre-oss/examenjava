# Bruma Austral — Gestión de pedidos de café

Aplicación de escritorio para la **Tostaduría y Tienda de Café Bruma Austral**, desarrollada para la
Evaluación Final Transversal de **DSY1102 Programación Orientada a Objetos**.

Permite registrar los pedidos de los clientes (café en grano, café molido y cápsulas), conocer su estado
de preparación y calcular el precio total de cada encargo. Toda la información se guarda en MySQL.

## Ficha del caso

| Condición | Implementación |
|---|---|
| C1 Elemento principal con tipos | `Pedido` (abstracta) → `CafeGrano`, `CafeMolido`, `Capsulas` |
| C2 Valor calculado por tipo | `calcularPrecioTotal()` redefinido en cada subclase |
| C3 Comportamiento común | Interfaz `Etiquetable`: `generarEtiqueta()` y `calcularMinutosPreparacion()` |
| C4 Entidad relacionada | `Cliente` (1 cliente → N pedidos) |
| C5 Identificador | Código `CAF-` + 4 dígitos (ej. `CAF-1001`), único y no editable |
| C6 Estado | Recibido → En preparación → Listo → Entregado (todo pedido nuevo parte en Recibido) |
| C7 Validaciones | `Validador` + `ValidacionException` con mensajes que indican qué corregir |
| C8 Datos ficticios | Todos los datos de prueba son inventados |

### Variantes sorteadas

- **Regla R2 — Límite por entidad relacionada:** un cliente puede tener como máximo **5 pedidos**.
  Un registro que supere ese límite se rechaza con un mensaje que indica el motivo (`LimitePedidosException`).
- **Interfaz I2 — Estado visible en la tabla:** cada fila de la tabla tiene un color distinto según el estado
  del pedido (amarillo = Recibido, naranjo = En preparación, verde = Listo, gris = Entregado).

### Precios

| Tipo | Regla |
|---|---|
| Café en grano | $32 por gramo + $1.500 si el tueste es oscuro o $1.000 si es claro |
| Café molido | $8.500 por bolsa + $1.200 por bolsa si es espresso o $600 por bolsa si es moka |
| Cápsulas | $6.200 por caja + $1.800 por caja si es Compostable Pro o $900 por caja si es Dolce Gusto |

## Tecnologías

- Java 17 o superior
- JavaFX 21 (FXML + CSS)
- Maven
- MySQL 8 con MySQL Connector/J

## Cómo ejecutar

1. Ejecutar en MySQL el script `database/bruma_austral.sql` (crea la base `bruma_austral`).
2. (Opcional) Ejecutar `database/datos_prueba.sql` para cargar clientes y pedidos de ejemplo.
3. Revisar usuario y clave de MySQL en `src/main/java/cl/duoc/brumaaustral/dao/ConexionBD.java`.
4. Abrir la carpeta del proyecto en IntelliJ IDEA (se detecta como proyecto Maven).
5. Ejecutar la clase `cl.duoc.brumaaustral.Launcher`, o desde la pestaña Maven: `Plugins > javafx > javafx:run`.

## Estructura

```
src/main/java/cl/duoc/brumaaustral
├── BrumaAustralApp.java      Clase de inicio (JavaFX)
├── Launcher.java             main para ejecutar desde el IDE
├── model/                    Pedido, CafeGrano, CafeMolido, Capsulas, Cliente, Etiquetable y enums
├── exception/                ValidacionException, LimitePedidosException, PersistenciaException
├── util/                     Validador (validaciones), Formato (moneda)
├── dao/                      Interfaces DAO + implementaciones MySQL + ConexionBD
├── repository/               PedidoRepository (centraliza operaciones y regla R2)
└── controller/               MainController, PedidoFormController, ClienteFormController
src/main/resources/cl/duoc/brumaaustral
├── view/                     main-view.fxml, pedido-form.fxml, cliente-form.fxml
└── css/estilos.css           Hoja de estilos de la aplicación
database/
├── bruma_austral.sql         Script de creación (3FN)
├── datos_prueba.sql          Datos ficticios
└── MER.md                    Modelo entidad-relación
```

## Flujo de una operación

Vista (FXML) → Controlador → `PedidoRepository` → interfaz DAO → `PedidoDAOMySQL` → MySQL
→ el Repository actualiza su colección → el controlador refresca la `ObservableList` → la tabla se actualiza.

## Requisitos funcionales

- **RF1** Registrar pedido en una vista secundaria, eligiendo un cliente o registrándolo en ese momento.
- **RF2** Tabla con código, tipo, cliente, estado y precio total.
- **RF3** Búsqueda en tiempo real por código o por nombre/RUT del cliente.
- **RF4** Edición con los datos cargados y el código bloqueado.
- **RF5** Eliminación con confirmación.
- **RF6** Al elegir el tipo, solo se habilitan sus datos propios.
- **RF7** Hoja de estilos propia en todas las vistas.
- **RF8** Persistencia en MySQL: los datos se mantienen al cerrar y abrir la aplicación.

## Integrantes

- Integrante 1: Johan Sanhueza
- Integrante 2: Matías Queutre
