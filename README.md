# CintaViva - Sistema de Gestión de Digitalización

El sistema está pensado para administrar los pedidos de **CintaViva**, un taller dedicado a rescatar y digitalizar recuerdos analógicos, permitiendo llevar el control de cintas de video (VHS, MiniDV, Hi8) y escaneo de fotografías (papel, negativos y diapositivas) con respaldo en una base de datos MySQL.

## Integrantes
* **Jorge Abarca**
* **Matías Manzano**

## ¿Qué permite hacer la aplicación?
* **Registrar pedidos y clientes:** Ingreso de trabajos de video o fotografía asociando cada pedido a un cliente mediante su RUT.
* **Códigos automáticos:** Genera de forma correlativa el código de cada trabajo (`DIG-0001`, `DIG-0002`, etc.).
* **Cálculo de precios y descuentos:** Calcula el valor según la tarifa base, duración o cantidad de fotos, y aplica automáticamente un 10% de descuento cuando un cliente acumula 3 o más trabajos.
* **Estimación de peso y etiqueta de entrega:** Calcula cuántos MB ocupará el archivo digital y genera una etiqueta resumen lista para entregar al cliente.
* **Control de estados y cupos del taller:** Permite avanzar cada trabajo en orden (`RECIBIDO` → `DIGITALIZANDO` → `LISTO`) y muestra en pantalla los cupos disponibles (máximo 10 videos activos, 15 escaneos activos y hasta 5 trabajos por cliente).
* **Búsqueda en tiempo real:** Filtra la tabla al instante mientras se escribe por código, nombre del cliente, RUT, tipo o descripción.
* **Persistencia en MySQL:** Todos los clientes, trabajos y cambios de estado quedan guardados en la base de datos.

## Estructura del proyecto
* `org.example.model`: Clases del modelo (`Cliente`, `TrabajoDigitalizacion`, `DigitalizacionVideo`, `EscaneoFotografico`, `EstadoDigitalizacion` y validaciones).
* `org.example.dao`: Interfaces DAO y sus clases conectadas a MySQL (`ClienteDaoBD`, `TrabajoDigitalizacionDaoBD`).
* `org.example.repository`: Clase `CintaVivaRepository`, donde se centralizan las reglas del negocio, límites de cupos y cálculos.
* `org.example.controller`: `MainController`, encargado de manejar los eventos de los botones, la tabla y los filtros de la vista.
* `org.example.database`: `DatabaseConnection`, clase que centraliza la conexión con MySQL.
* `resources/view`: Archivo `main-view.fxml` con el diseño de la pantalla principal.


## Cómo ejecutar el proyecto
1. Clonar o descargar este repositorio.
2. Abrir tu gestor de MySQL y ejecutar el script `.sql` incluido en el proyecto para crear la base de datos `cintaviva_db` y sus tablas.
3. Verificar en `DatabaseConnection.java` que el usuario y la contraseña coincidan con los de tu instalación local de MySQL.
4. Abrir el proyecto en IntelliJ IDEA y dejar que Maven cargue las dependencias.
5. Ejecutar la clase `Launcher.java`.

## Declaracion de material complementario
Se utilizaron proyectos compartidos por el profesor y proyectos trabajados durante el semestre como guía y referencia. (PatagoniaTrails, PataVerde y Fonda_EFT).  
Se utilizaron los videos compartidos por el profesor mediante youtube @DonKiwiKawaii .
