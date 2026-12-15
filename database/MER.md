# Modelo Entidad-Relación — Bruma Austral

El diagrama se genera a partir del script `bruma_austral.sql` (GitHub lo dibuja automáticamente).

```mermaid
erDiagram
    CLIENTE ||--o{ PEDIDO : "realiza"
    ORIGEN ||--o{ PEDIDO : "procede de"
    ESTADO_PEDIDO ||--o{ PEDIDO : "se encuentra en"
    PEDIDO ||--o| PEDIDO_GRANO : "detalle grano"
    PEDIDO ||--o| PEDIDO_MOLIDO : "detalle molido"
    PEDIDO ||--o| PEDIDO_CAPSULAS : "detalle capsulas"

    CLIENTE {
        int id_cliente PK
        varchar rut UK "10"
        varchar nombre_completo "100"
        char telefono "9 digitos"
        varchar correo "100"
    }
    ORIGEN {
        tinyint id_origen PK
        varchar nombre UK "30"
    }
    ESTADO_PEDIDO {
        tinyint id_estado PK "define el orden"
        varchar nombre UK "30"
    }
    PEDIDO {
        char codigo PK "CAF-0000"
        enum tipo "GRANO, MOLIDO, CAPSULAS"
        varchar variedad "3 a 60"
        tinyint id_origen FK
        tinyint intensidad "1 a 10"
        tinyint id_estado FK
        int id_cliente FK
    }
    PEDIDO_GRANO {
        char codigo PK, FK
        smallint peso_gramos "250 a 5000"
        enum nivel_tueste "CLARO, MEDIO, OSCURO"
    }
    PEDIDO_MOLIDO {
        char codigo PK, FK
        tinyint cantidad_bolsas "1 a 20"
        enum tipo_molienda "ESPRESSO, FILTRADO, PRENSA_FRANCESA, MOKA"
    }
    PEDIDO_CAPSULAS {
        char codigo PK, FK
        tinyint cantidad_cajas "1 a 15"
        enum compatibilidad "NESPRESSO, DOLCE_GUSTO, COMPOSTABLE_PRO"
    }
```

## Relaciones

| Relación | Cardinalidad | Implementación |
|---|---|---|
| cliente → pedido | 1 a N | `pedido.id_cliente` FK a `cliente.id_cliente` |
| origen → pedido | 1 a N | `pedido.id_origen` FK a `origen.id_origen` |
| estado_pedido → pedido | 1 a N | `pedido.id_estado` FK a `estado_pedido.id_estado` |
| pedido → pedido_grano / pedido_molido / pedido_capsulas | 1 a 0..1 | PK compartida (`codigo`) con `ON DELETE CASCADE` |

## Normalización

- **1FN**: todos los atributos son atómicos (no hay listas ni campos repetidos).
- **2FN**: cada tabla tiene una clave primaria simple, así que no hay dependencias parciales.
- **3FN**: no hay dependencias transitivas:
  - el nombre del origen y del estado están en sus propias tablas (catálogos), el pedido solo guarda su id;
  - los datos del cliente están solo en `cliente`, el pedido guarda únicamente `id_cliente`;
  - los datos propios de cada tipo están en su tabla de detalle, evitando columnas nulas en `pedido`;
  - el **precio total no se almacena**, porque se deriva de otros atributos y lo calcula el modelo (`calcularPrecioTotal()`).

## Correspondencia con el modelo OOP

| Clase Java | Tabla |
|---|---|
| `Cliente` | `cliente` |
| `Pedido` (abstracta) | `pedido` |
| `CafeGrano` | `pedido` + `pedido_grano` |
| `CafeMolido` | `pedido` + `pedido_molido` |
| `Capsulas` | `pedido` + `pedido_capsulas` |
| `Origen` (enum) | `origen` |
| `EstadoPedido` (enum) | `estado_pedido` |
