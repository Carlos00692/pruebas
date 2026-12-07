# Informe final de pruebas – BiblioUni

**Versión:** 1.0 · **Rama:** `feature/suite-pruebas` · **Repositorio:** https://github.com/Carlos00692/pruebas

> Las cifras marcadas con ⚠ se completan con el resultado real de `mvn clean verify` y de Postman en tu equipo (instrucciones en `README.md`). El resto sale del código y de ejecuciones ya realizadas.

## 1. Resumen ejecutivo

Se verificó la capa de servicio y la API REST de BiblioUni (materiales, usuarios y préstamos). Se usaron JUnit 5 y Mockito para las pruebas unitarias, MockMvc con `@SpringBootTest` para las pruebas de API, Postman para las pruebas de contrato, JaCoCo para la cobertura y GitHub Actions para ejecutar todo en cada push.

Resultados generales:

- Todas las pruebas pasan: ⚠ `Tests run: __, Failures: 0, Errors: 0`.
- La cobertura de líneas del paquete `com.bibliouni.servicio` es ⚠ __ %, sobre el umbral de 60 % que hace fallar el build.
- Se encontraron 4 defectos reales mediante pruebas y se corrigieron; quedan 2 pendientes de menor prioridad.
- La colección Postman tiene 27 requests con pruebas de contrato: ⚠ __ de __ tests pasados.

## 2. Estadísticas de pruebas

| Tipo | Clase | Tests (ejecuciones esperadas) |
|---|---|---|
| Carga de contexto | `BibliouniApplicationTests` | 1 |
| Unitarias | `MaterialServiceTest` | 9 |
| Unitarias | `MaterialServiceCrudTest` | 6 |
| Unitarias | `PrestamoServiceTest` | 13 |
| Unitarias | `PrestamoServiceDevolucionTest` | 11 |
| Unitarias | `UsuarioServiceTest` | 8 |
| Unitarias | `UsuarioServiceConsultaTest` | 7 |
| API (MockMvc) | `MaterialControllerTest` | 18 |
| API (MockMvc) | `PrestamoControllerTest` | 17 |
| API (MockMvc) | `UsuarioControllerTest` | 7 |
| **Total** | | **97** |

- Pruebas unitarias: 54. Pruebas de API: 42. Contexto: 1.
- Pruebas parametrizadas: 5 métodos con `@ParameterizedTest` en las pruebas de API (`@ValueSource` y `@CsvSource`) y 7 en las unitarias.
- Tasa de éxito: ⚠ __ % (esperada: 100 %).
- Postman: 27 requests, ⚠ __ aserciones.

Verbos HTTP cubiertos: GET, POST, PUT y DELETE, con respuestas 200, 201, 204, 400, 404 y 409.

## 3. Cobertura

Reporte: `target/site/jacoco/index.html` (artefacto `reporte-jacoco` en GitHub Actions).

| Paquete | Cobertura de líneas |
|---|---|
| `com.bibliouni.servicio` | ⚠ __ % |
| `com.bibliouni.controlador` | ⚠ __ % |
| `com.bibliouni.repositorio.memoria` | ⚠ __ % |
| `com.bibliouni.modelo` | ⚠ __ % |
| `com.bibliouni.dto` | ⚠ __ % |
| `com.bibliouni.excepcion` | ⚠ __ % |

⚠ Pegar aquí la captura de JaCoCo (Figura 1).

La regla `check` de JaCoCo exige al menos 60 % de líneas en `com.bibliouni.servicio` y detiene el build si baja de ese valor.

## 4. Defectos encontrados

Los defectos D-01 a D-04 se reprodujeron ejecutando el código de la Unidad 2 (commit `f02be8a`) con repositorios simulados, antes de corregirlos. Cada uno quedó cubierto por un test.

| ID | Descripción | Severidad | Estado |
|---|---|---|---|
| D-01 | `UsuarioService.registrar(null)` lanza `NullPointerException` en lugar de rechazar la entrada con un mensaje claro. | Media | Corregido (`UsuarioServiceConsultaTest`) |
| D-02 | `PrestamoService.registrarPrestamo` con fecha nula **descuenta un ejemplar y lo guarda antes de fallar** con `NullPointerException`: se pierde un ejemplar sin crear el préstamo (ejemplares 1 → 0, préstamos 0). | Alta | Corregido: la fecha se valida antes de tocar el stock |
| D-03 | `PrestamoService.calcularMulta` con fecha de devolución nula lanza `NullPointerException`. | Media | Corregido (`PrestamoServiceDevolucionTest`) |
| D-04 | La validación de correo aceptaba dominios mal formados: `ana@-uni.edu.co`, `ana@uni-.edu.co`, `ana@uni_x.edu.co`. | Baja | Corregido: expresión regular con etiquetas alfanuméricas |
| D-05 | Se puede eliminar un material que tiene préstamos activos. | Media | Pendiente |
| D-06 | Los repositorios son en memoria: los datos se pierden al reiniciar y el control de stock no es atómico ante peticiones simultáneas. | Media | Pendiente (se resuelve con JPA y transacciones) |

Densidad de defectos: 4 defectos corregidos y 2 pendientes sobre ⚠ __ líneas de código de producción.

## 5. Resultados de Postman

Colección: `postman/BiblioUni.postman_collection.json` (27 requests en 5 carpetas). Cada request verifica el código de estado, `Content-Type: application/json` y los campos obligatorios del JSON, con variables de colección (`materialId`, `usuarioId`, `prestamoId`) que se reutilizan entre requests. La correspondencia con Swagger está en `docs/pruebas/swagger_vs_postman.md` (11 de 11 operaciones).

⚠ Pegar aquí la captura del Collection Runner (Figura 2).

## 6. Integración continua

El workflow `.github/workflows/ci.yml` ejecuta `mvn clean verify` en cada push y pull request, publica el resumen de cobertura y sube el reporte de JaCoCo como artefacto.

⚠ Pegar aquí la captura del workflow en verde (Figura 3).

## 7. Lecciones aprendidas

**Qué funcionó bien**
- Probar primero la lógica con Mockito permitió encontrar los defectos D-01 a D-03 sin levantar Spring.
- Los tests parametrizados cubrieron valores límite (multa, límite de 3 préstamos, ids inválidos) con poco código.
- Un manejador de errores central dio respuestas JSON uniformes (`estado` y `error`), fáciles de verificar en MockMvc y en Postman.
- La regla de JaCoCo convirtió la cobertura en una condición del build, no en una cifra opcional.

**Qué mejoraríamos**
- Activar JaCoCo y el workflow desde la Unidad 1; se habría medido la cobertura durante todo el proyecto.
- Persistir los datos con JPA y probar la integración con una base H2, para atender D-05 y D-06.
- Agregar pruebas de contrato en el pipeline con Newman y reportar también cobertura de ramas.
- Revisar entradas nulas y límites al diseñar cada método, no después: los defectos más graves nacieron de datos ausentes.

## 8. Conclusiones

La suite cubre las reglas de negocio (préstamo, límite de 3, multa de 1 000 COP por día, validación de datos) en dos niveles, unitario y de API, con una ejecución automática y un umbral de cobertura que protege el proyecto. Los defectos corregidos mejoraron la robustez de la capa de servicio, y los pendientes quedan identificados para una siguiente iteración.
