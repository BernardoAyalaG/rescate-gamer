# Rescate Gamer

Aplicación de escritorio para gestionar los pedidos de **Rescate Gamer**, una tienda de videojuegos que vende juegos físicos y retro, hardware y periféricos, y ediciones especiales. Permite registrar los pedidos de los clientes, calcular su precio final según el tipo de producto y controlar su estado hasta la entrega.

Proyecto de la Evaluación Final Transversal (EFT) de **DSY1102 · Programación Orientada a Objetos**.

## Integrantes

- Bernardo Ayala
- Francisco Vargas

## Funcionalidades

- Tabla de pedidos con código, producto, tipo, cliente, estado y precio final.
- Búsqueda en tiempo real por código del pedido o por RUT, nombre o teléfono del cliente.
- Registro y edición de pedidos en una ventana secundaria. Al elegir el tipo de pedido solo se habilitan sus datos propios.
- Registro de un cliente nuevo al momento de crear un pedido, o selección de uno ya registrado.
- Eliminación de pedidos con confirmación previa.
- Validación de todos los datos, con mensajes que indican qué corregir.
- Persistencia en una base de datos Oracle.

## Tipos de pedido y cálculo del precio

| Tipo | Código | Datos propios | Precio final |
|---|---|---|---|
| Juego físico/retro | `JF-0000` | condición (Nuevo, Usado, Retro) y año de lanzamiento | Nuevo: precio base. Usado: menos 20%. Retro: más 15% |
| Hardware/periférico | `HW-0000` | tipo de dispositivo y meses de garantía (0, 6, 12, 18 o 24) | precio base más 5% por cada 6 meses de garantía |
| Edición especial | `ED-0000` | formato (Digital deluxe, Coleccionista, Limitada) y unidades de la edición | precio base más 20%, y 10% adicional si hay menos de 1.000 unidades |

Los estados de un pedido, en orden, son: Solicitado, En preparación, Listo para retiro y Entregado.

## Arquitectura

El proyecto está organizado en capas con el patrón Modelo-Vista-Controlador, más una capa de datos con Repository y DAO:

```
Vista (FXML + CSS) → Controlador → Repository → DAO (interfaz) → DAO con Oracle → Base de datos
```

```
src/main/java/cl/duoc/rescategamer/
├── App.java            punto de entrada; conecta el Repository con la implementación del DAO
├── model/              Pedido (abstracta), JuegoFisico, Hardware, EdicionEspecial,
│                       Cliente, la interfaz Garantizable y las listas cerradas (enums)
├── view/               utilidades de la vista (rutas y cuadros de diálogo)
├── controller/         MainController y PedidoFormController
├── repository/         RescateGamerRepository
├── dao/                PedidoDAO, ClienteDAO, sus implementaciones y PersistenciaException
└── conexion/           ConexionBD
src/main/resources/cl/duoc/rescategamer/view/
                        main-view.fxml, pedido-form.fxml y estilos.css
scripts/                script de la base de datos Oracle
docs/                   ficha de propuesta y modelo entidad-relación
```

## Requisitos

- JDK 21
- Maven 3.9 o superior
- Una base de datos Oracle y su wallet (si es Autonomous Database)

## Cómo ejecutarlo

1. Ejecuta el script `scripts/rescategamer_oracle.sql` en tu base de datos Oracle. Crea las tablas `tipo_pedido`, `cliente` y `pedido`, y carga algunos datos de prueba.
2. Abre `src/main/java/cl/duoc/rescategamer/conexion/ConexionBD.java` y completa las constantes `URL`, `USUARIO` y `CLAVE` con los datos de tu base. Si usas wallet, la URL lleva la ruta de la carpeta, por ejemplo `?TNS_ADMIN=C:/ruta/Wallet_miBase`.
3. Desde la raíz del proyecto, ejecuta:

```bash
mvn clean javafx:run
```

Si la aplicación no logra conectarse a la base de datos, igual abre y muestra un mensaje de error.

## Base de datos

El modelo entidad-relación y la justificación de su normalización están en [`docs/MER_Rescate_Gamer.pdf`](docs/MER_Rescate_Gamer.pdf). Todos los datos del proyecto son ficticios.
