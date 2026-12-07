# Correspondencia entre Swagger (OpenAPI) y la colección Postman

La aplicación publica su especificación en `/v3/api-docs` y la interfaz en `/swagger-ui.html` (springdoc-openapi). Cada operación documentada tiene al menos un request en `postman/BiblioUni.postman_collection.json`. La última fila de la colección descarga la especificación y verifica que contenga las siete rutas.

| Operación en Swagger | Códigos probados | Requests de Postman |
|---|---|---|
| `GET /api/materiales` | 200 | Listar materiales |
| `POST /api/materiales` | 201, 400 | Crear material; crear agotado; título vacío; ejemplares negativos |
| `GET /api/materiales/{id}` | 200, 400, 404 | Obtener; id inexistente; id no numérico; ya eliminado |
| `PUT /api/materiales/{id}` | 200, 404 | Actualizar; inexistente |
| `DELETE /api/materiales/{id}` | 204, 404 | Eliminar; inexistente |
| `POST /api/usuarios` | 201, 400 | Registrar usuario; correo inválido |
| `GET /api/usuarios/{id}` | 200, 404 | Obtener; inexistente |
| `GET /api/prestamos` | 200 | Listar préstamos |
| `POST /api/prestamos` | 201, 400, 404, 409 | Registrar; sin usuarioId; usuario inexistente; material sin ejemplares |
| `GET /api/prestamos/{id}` | 200, 404 | Obtener; inexistente |
| `PUT /api/prestamos/{id}/devolucion` | 200, 409 | Devolver con retraso; ya devuelto |

Cobertura: 11 de 11 operaciones documentadas (100 %). La colección tiene 27 requests.
