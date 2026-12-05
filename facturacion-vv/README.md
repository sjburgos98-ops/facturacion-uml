# facturacion-vv · Verificación y validación de RF07 (Ae6)

Ingeniería de Software I (UCOM304) · Universidad Espíritu Santo · Semana 7
Autor: Steven Burgos Muñoz · Paralelo 1

Proyecto Maven con el corte del Sistema de Facturación que necesito para probar **RF07**:
«El sistema deberá impedir emitir una factura con un descuento superior al límite vigente si esa
venta no tiene registrada la autorización del gerente». También cubre lo que pide **RF08**
(porcentaje, motivo y usuario que autorizó). Parte de la estructura del proyecto base de la Semana 7
(Java 17, JUnit 5.11.4, Surefire 3.5.2, repositorios en memoria) y de las clases del diagrama CL01 de la Ae5.

## Requisitos

- Java 17 o superior
- Maven 3.9 o superior

## Ejecutar

```bash
mvn test
```

El reporte de cobertura queda en `target/site/jacoco/index.html`. Para el reporte HTML de pruebas:
`mvn surefire-report:report-only` (queda en `target/reports/surefire.html`).

## Qué hay

| Carpeta / archivo | Contenido |
|---|---|
| `src/main/java/.../facturacion` | Factura, LineaFactura, Descuento, PoliticaDescuento, SecuenciaNumeracion, Usuario, Rol, Producto, Cliente, ServicioFacturacion y un repositorio en memoria |
| `src/test/java/.../PoliticaDescuentoTest.java` | CP-03: valores de frontera del límite de 10 % (prueba parametrizada) |
| `src/test/java/.../ServicioFacturacionDescuentoTest.java` | CP-01, CP-02, CP-04a, CP-04b, CP-05 a CP-10 |
| `evidencias/logs` | Salida completa de `mvn test` en cada ejecución |
| `evidencias/capturas` | Capturas de las ejecuciones, del reporte Surefire y de JaCoCo |
| `evidencias/surefire-ejecucion1` | Reportes de la primera ejecución, con las 3 fallas |
| `evidencias/surefire-final` | Reportes de la ejecución final, 23 de 23 aprobadas |
| `evidencias/jacoco.csv` | Cobertura por clase de la ejecución final |

## Pruebas y criterios

| Caso | Criterio | Prueba JUnit |
|---|---|---|
| CP-01 | CA-01 (CA04.1) | `cp01_descuento_en_el_limite_se_emite` |
| CP-02 | CA-02 (CA04.2) | `cp02_descuento_sobre_limite_sin_gerente_no_se_emite` |
| CP-03 | CA-01 / CA-02 | `PoliticaDescuentoTest.cp03_frontera_del_limite` (7 valores) |
| CP-04a | CA-04 (CU04 E1) | `cp04a_vendedor_no_puede_autorizar` |
| CP-04b | CA-04 (CU04 E1) | `cp04b_gerente_desactivado_no_puede_autorizar` |
| CP-05 | CA-03 (CA04.3) | `cp05_gerente_autoriza_y_se_emite` |
| CP-06 | CA-02 / CA-03 | `cp06_subir_porcentaje_despues_de_autorizar_exige_nueva_autorizacion` |
| CP-07 | RF08 | `cp07_descuento_sin_motivo_se_rechaza` (3 valores) |
| CP-08 | RF07 (validación de entrada) | `cp08_porcentaje_fuera_de_rango` (3 valores) |
| CP-09 | RF04 / RF08 | `cp09_calculo_del_monto` (3 valores) |
| CP-10 | Regresión DEF-01 (CU04 E2) | `cp10_bajar_al_limite_despues_del_bloqueo_permite_emitir` |

## Defectos

| ID | Severidad | Detectado por | Estado | Commit de la corrección |
|---|---|---|---|---|
| DEF-01 | Alta | CP-02 y CP-06 | Cerrado | `DEF-01: el descuento sobre el límite queda pendiente y bloquea la emisión` |
| DEF-02 | Media | CP-04b | Cerrado | `DEF-02: tieneRol() solo es verdadero si el usuario está activo` |

La SRI y la factura electrónica siguen fuera del alcance, igual que en la Ae3, la Ae4 y la Ae5.
