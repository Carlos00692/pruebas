# BiblioUni

![CI](https://github.com/Carlos00692/pruebas/actions/workflows/ci.yml/badge.svg)

Sistema de gestión de préstamos de material bibliográfico (Spring Boot 3.3, Java 17, Maven). Proyecto del curso **Pruebas de software** (Uniempresarial).

## Requisitos
- JDK 17 o superior (para medir cobertura con JaCoCo 0.8.15 sirve hasta Java 26).
- Maven 3.9 o superior.

## Ejecutar la aplicación
```
mvn spring-boot:run
```
- API: http://localhost:8080/api/materiales
- Swagger UI: http://localhost:8080/swagger-ui.html
- Especificación OpenAPI: http://localhost:8080/v3/api-docs

## Endpoints
| Recurso | Operaciones |
|---|---|
| `/api/materiales` | `GET` lista, `POST` crea (201) |
| `/api/materiales/{id}` | `GET`, `PUT`, `DELETE` (204) |
| `/api/usuarios` | `POST` registra (201) |
| `/api/usuarios/{id}` | `GET` |
| `/api/prestamos` | `GET` lista, `POST` registra (201) |
| `/api/prestamos/{id}` | `GET` |
| `/api/prestamos/{id}/devolucion` | `PUT` devuelve y calcula la multa |

## Ejecutar las pruebas
```
mvn clean verify
```
Esto compila, ejecuta las pruebas unitarias (JUnit 5 + Mockito) y de API (MockMvc), genera el reporte de JaCoCo y falla si la cobertura de líneas de `com.bibliouni.servicio` es menor a 60 %.

## Consultar la cobertura
Abrir `target/site/jacoco/index.html` en el navegador. En GitHub, el reporte se descarga como artefacto `reporte-jacoco` del workflow **CI**.

## Colección Postman
1. Iniciar la aplicación (`mvn spring-boot:run`).
2. Importar `postman/BiblioUni.postman_collection.json` (y, opcionalmente, `postman/BiblioUni.postman_environment.json`).
3. Ejecutar la colección completa con el Collection Runner, o por consola:
```
npx newman run postman/BiblioUni.postman_collection.json --env-var baseUrl=http://localhost:8080
```

## Estructura
```
src/main/java/com/bibliouni/   modelo, repositorio, servicio, controlador, dto, excepcion
src/test/java/com/bibliouni/   servicio (unitarias) y controlador (API con MockMvc)
postman/                       colección y entorno de Postman
docs/pruebas/                  estrategia, plan IEEE 829, casos de prueba, TDD e informe final
.github/workflows/ci.yml       integración continua
```

## Documentación de pruebas
- `docs/pruebas/estrategia.md` (Unidad 1)
- `docs/pruebas/plan_de_pruebas.md`, `casos_de_prueba.md`, `evidencia_tdd.md` (Unidad 2)
- `docs/pruebas/swagger_vs_postman.md`, `informe_final.md` (Unidad 3)
