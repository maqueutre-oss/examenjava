# Bruma Austral — Gestión de pedidos de café

Proyecto de la Evaluación Final Transversal de **DSY1102 Programación Orientada a Objetos**.

## Ficha de propuesta

**Negocio:** Tostaduría y Tienda de Café Bruma Austral. Hoy registra sus encargos en cuadernos y planillas,
lo que provoca errores en el cobro de recargos, códigos duplicados y pérdida de información.
Se desarrollará una aplicación de escritorio (JavaFX + MySQL) para registrar los pedidos de sus clientes,
conocer su estado de preparación y calcular el precio total de cada encargo.

| Condición | Definición |
|---|---|
| C1 Elemento principal con tipos | Pedido de café: variedad (3 a 60 caracteres), origen (Colombia, Brasil, Etiopía, Perú, Guatemala) e intensidad (1 a 10). Tipos: café en grano, café molido y cápsulas |
| C2 Valor calculado | Precio total del pedido en pesos chilenos, con una regla distinta por tipo |
| C3 Comportamiento común | Etiquetado y estimación de minutos de preparación |
| C4 Entidad relacionada | Cliente: RUT, nombre completo, teléfono (9 dígitos) y correo. Un cliente tiene varios pedidos |
| C5 Identificador | `CAF-` seguido de 4 dígitos (ej. `CAF-1001`), único y no modificable |
| C6 Estado | Recibido → En preparación → Listo → Entregado |
| C7 Validaciones | Obligatorios, rangos numéricos, listas cerradas y formato del código |
| C8 Datos ficticios | Sin datos personales reales ni servicios externos |

### Variantes sorteadas

- **Regla R2:** Límite por entidad relacionada — un cliente puede tener como máximo **5 pedidos**.
- **Interfaz I2:** Estado visible en la tabla — cada fila se distingue con un estilo según su estado.

## Tecnologías

Java 17+, JavaFX 21, Maven, MySQL 8.

## Integrantes

- Integrante 1: Johan Sanhueza
- Integrante 2: Matías Queutre
