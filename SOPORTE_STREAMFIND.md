# Módulo de soporte StreamFind

## Funcionalidades añadidas
- Centro de ayuda en `/ayuda`, accesible desde el botón **Obtener ayuda**.
- Preguntas frecuentes con filtro de búsqueda en el navegador.
- Envío de tickets con tema, descripción y captura opcional (solo imágenes, máximo 5 MB).
- Listado de tickets del usuario que inició sesión.
- Administración de reportes en `/admin/reportes`.
- Detalle de reporte en `/admin/reportes/{id}` y cambio de estado entre `En Revisión` y `Resuelto`.
- Los adjuntos se guardan en MySQL junto con el ticket.

## Base de datos
La entidad `ReporteSoporte` usa JPA. Al arrancar Spring Boot con `spring.jpa.hibernate.ddl-auto=update`, Hibernate creará la tabla `reportes_soporte` si la cuenta de MySQL tiene permisos.

## Probar
1. Inicia MySQL y confirma que la base de datos `streamfind` existe.
2. Inicia la aplicación Spring Boot como lo haces normalmente.
3. Inicia sesión como usuario, pulsa **Obtener ayuda** y envía un ticket.
4. Inicia sesión como administrador y abre **Administración → Reportes de soporte**.
5. Pulsa **Leer**, comprueba el detalle y cambia el estado a `Resuelto`.

## Nota de verificación
El código se integró sobre el ZIP proporcionado. No se pudo completar la compilación automática en este entorno porque Maven Wrapper intentó descargar Maven y el entorno no tenía acceso a esa descarga. Ejecuta la aplicación localmente y revisa la consola para detectar cualquier ajuste específico de tu entorno.
