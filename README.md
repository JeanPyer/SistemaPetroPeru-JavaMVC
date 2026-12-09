# Sistema Integrado de Gestión Comercial y Despacho — PETROPERÚ S.A.

Prototipo desarrollado en **Java SE (Swing / Ant)** con arquitectura en **Capas + MVC + DAO**, persistencia en **MySQL (JDBC)**, control de acceso por roles (**RBAC**) y **Modo Accesible (RSU)** de alto contraste.

## 1. Requisitos previos
- **JDK 21** (o JDK 17+)
- **Apache NetBeans 19**
- **MySQL Server 8.0 / 9.x** y **MySQL Workbench**

## 2. Cómo descargar el proyecto
- Con Git: `git clone https://github.com/TU_USUARIO/SistemaPetroPeru-JavaMVC.git`
- Sin Git: En GitHub hacer clic en el botón verde **Code → Download ZIP** y descomprimir la carpeta.

## 3. Configurar la Base de Datos
1. Abrir **MySQL Workbench** e ingresar a tu conexión local (`root`).
2. Ir a **File → Open SQL Script...** y abrir `database/DB_PetroPeru.sql`.
3. Ejecutar todo el script con el ícono del **rayo amarillo** (`Ctrl + Shift + Enter`).
4. Refrescar el panel *Schemas* y verificar que aparezca **`petroperu_db`** con sus **10 tablas**.

## 4. Ejecutar el sistema en Apache NetBeans 19
1. Ir a **File → Open Project...** y seleccionar la carpeta `SistemaPetroPeru`.
2. Abrir `Source Packages → com.petroperu.sistema.config → ConexionBD.java`.
3. Colocar en `PASSWORD` la contraseña de tu instalación local de MySQL y guardar (`Ctrl + S`).
   *(Si NetBeans muestra "Resolve Reference Problems", seleccionar `lib/mysql-connector-j-9.6.0.jar` dentro del proyecto).*
4. Hacer clic derecho sobre `com.petroperu.sistema.vista → Main.java` y elegir **Run File** (`Shift + F6`).

## 5. Credenciales y flujo de prueba por rol (RBAC)

| Orden | Rol | Usuario | Contraseña | Qué probar / mostrar |
| :---: | :--- | :--- | :--- | :--- |
| 1 | **Operador de Planta** | `planta` | `planta123` | Ver alerta en tanques, registrar ingreso/ajuste de combustible, crear tanque y revisar Kárdex (`MOVIMIENTO_INVENTARIO`). |
| 2 | **Ejecutivo de Ventas** | `ventas` | `ventas123` | Consultar tanques (solo lectura), registrar cliente/ampliar crédito y crear pedidos B2B (aprobado vs. rechazado por crédito). |
| 3 | **Despachador** | `despacho` | `despacho123` | Programar cisterna para un pedido aprobado (`PROGRAMADA`) y registrar pesaje inicial/final (`LLENADO_CONCLUIDO`). |
| 4 | **Facturador** | `facturador` | `fact123` | Seleccionar orden concluida, emitir Guía de Remisión Electrónica con Hash SUNAT (`DESPACHADA`) y consultar guías previas. |
| 5 | **Administrador** | `admin` | `admin123` | Supervisión total, gestión de usuarios/roles, indicadores operativos, exportación de reportes y **Modo Accesible (RSU)**. |