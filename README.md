# Sistema de Facturación – Paquete de modelos UML (Ae5)

Ingeniería de Software I (UCOM304) · Universidad Espíritu Santo · Semana 6
Autor: Steven Burgos Muñoz · Paralelo 1

Este repositorio guarda los archivos fuente de los diagramas de la Ae5 y sus imágenes exportadas.
El documento con la justificación, la consistencia y la trazabilidad se entrega en Blackboard.

## Contenido

| Archivo | Qué es | Origen |
|---|---|---|
| `modelos/CL01_diagrama_clases.puml` | Diagrama de clases principal del dominio | RF01, RF03 a RF09 v2 |
| `modelos/CL02_servicios.puml` | Servicios de aplicación y sus dependencias con el dominio | CU01, CU04, CU06 v2 |
| `modelos/SEQ01_emitir_factura_descuento.puml` | SEQ01: emitir factura con descuento sobre el límite | CU01 + CU04 (extend) |
| `modelos/SEQ02_anular_factura_autorizada.puml` | SEQ02: anular factura con autorización del gerente | CU06 v2 (cambio CC-01) |
| `modelos/CC03_clases_nota_credito.puml` | Fragmento de clases después del cambio CC-03 (nota de crédito) | RF13 propuesto |
| `modelos/_estilo.iuml` | Estilo común de los diagramas | — |
| `img/` | Imágenes PNG generadas desde los `.puml` | — |

Los diagramas de secuencia largos se dividen en dos imágenes con `newpage`
(`*_001.png` es la segunda parte). La numeración de mensajes continúa entre las dos.

## Verificación y validación (Ae6, Semana 7)

La carpeta `facturacion-vv/` tiene el proyecto Maven con las pruebas JUnit 5 de RF07 (descuento sobre el
límite con autorización del gerente), la salida de cada ejecución de `mvn test` y el registro de los
defectos DEF-01 y DEF-02. Los detalles están en `facturacion-vv/README.md`.

## Cómo regenerar las imágenes

Se necesita Java, Graphviz y el archivo `plantuml.jar` (se descarga desde https://plantuml.com/es/download). Desde la raíz del repositorio:

```bash
java -jar plantuml.jar -tpng -o ../img modelos/*.puml
```

## Identificadores que se usan

- Requisitos: RF01–RF12 (Ae3), RF09 v2 (cambio CC-01), RF13 propuesto (cambio CC-03)
- Casos de uso: CU01–CU07 (Ae3), CU08 propuesto
- Secuencias: SEQ01, SEQ02
- Backlog: PB01–PB17 (Ae4), PB18 propuesto
- Cambios: CC-01 (anulación autorizada), CC-02 (resumen por vendedor), CC-03 (nota de crédito)
- V&V (Ae6): criterios CA-01 a CA-04, casos CP-01 a CP-10, defectos DEF-01 y DEF-02

## Historial

Cada cambio de un modelo se sube con el ID del artefacto en el mensaje del commit,
por ejemplo `SEQ02: agrega fueSolicitadaPor() para separar funciones`.
