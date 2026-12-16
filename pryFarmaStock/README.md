# FarmaStock – Gestión y control de medicamentos
**pryFarmaStock · Algoritmos y Estructuras de Datos II · Cuarto semestre**

## Problema y objetivo general
En una farmacia pequeña, buscar faltantes o vencimientos registro por registro consume tiempo y facilita omisiones. El objetivo es consultar y actualizar un inventario en memoria mediante operaciones funcionales de Java que permitan explicar cómo se obtiene cada resultado.

### Objetivos específicos
- Mantener una identidad única por medicamento al registrar, editar y eliminar.
- Combinar condiciones de búsqueda, existencias y vigencia sin cambiar la colección al consultar.
- Calcular indicadores y comparar agrupaciones, particiones y reducciones sobre los mismos datos.

## Ejecución en IntelliJ IDEA
1. Si recibiste el ZIP, extráelo. En **File → Open**, abre la carpeta **pryFarmaStock** que contiene este README.
2. En **File → Project Structure → Project**, selecciona un JDK 17 local o usa **Download JDK** y elige la versión 17. Si el SDK llamado 17 aparece en rojo, selecciona el nombre de tu instalación. Usa nivel de lenguaje 17 y codificación UTF-8.
3. El módulo incluido marca `src` como raíz de fuentes. Si importaste solo los archivos Java, haz clic derecho en esa carpeta y selecciona **Mark Directory as → Sources Root**.
4. Abre `src/principal/Main.java` y pulsa el triángulo verde junto a `main`. Aparecerán diez registros de demostración.

También puedes ejecutar el JAR entregado por separado con `java -jar FarmaStock.jar` desde su carpeta. Para compilar desde la raíz del proyecto en PowerShell con JDK 17 en PATH:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp out principal.Main
```

## Tecnologías, estructura y responsabilidades
Java 17, Swing, POO, interfaces de java.util.function, Stream API, Collectors, Optional, LocalDate y BigDecimal. No requiere bibliotecas externas.

| Archivo bajo src | Responsabilidad |
|---|---|
| modelo/Medicamento.java | Encapsula los siete datos. El código permanece fijo. setCantidad permite un ajuste puntual y conCategoria crea una copia. |
| logica/GestionMedicamentos.java | Administra el ArrayList, valida unicidad, combina filtros y crea los ejemplos con fechas relativas. |
| logica/ReporteMedicamentos.java | Lee una vista del mismo inventario y calcula resúmenes y textos. |
| utilidades/Validaciones.java | Convierte texto y rechaza campos vacíos, cantidades, fechas y precios inválidos. |
| vista/FrmPrincipal.java | Gestiona formulario, tabla, selección, mensajes y eventos. |
| vista/FrmReportes.java | Abre un diálogo modal y solicita el reporte elegido. |
| principal/Main.java | Inicia Swing con SwingUtilities.invokeLater. |

## Recorrido de uso
- Escribe un código, nombre, categoría nueva o existente, laboratorio, precio positivo con hasta dos decimales, cantidad entera no negativa y fecha AAAA-MM-DD. Pulsa **Registrar**. El código se guarda en mayúsculas.
- Selecciona una fila para editar sus datos, incluida la cantidad. Pulsa **Modificar** para guardar o **Eliminar** para confirmar la baja. **Limpiar** deja el editor listo para otra alta.
- Busca un fragmento de código o nombre con **Buscar** o Enter. Los filtros se combinan con la última búsqueda confirmada. Cambiar la consulta limpia el editor, así que guarda primero los cambios. **Mostrar todos** restablece la consulta. Las altas, bajas y modificaciones también vuelven a la lista completa.
- **Bajo** comprende de 1 a 10 unidades. **Agotado** equivale a cero. Si la fecha es anterior a hoy, el producto está vencido. El intervalo próximo incluye hoy y el día 30.
- Elige una categoría en el filtro superior antes de **Renombrar categoría**. El cambio alcanza a toda la categoría, incluso si hay filas ocultas por otros filtros.
- **Reportes** utiliza el inventario completo. Cambia la opción inferior para ver precios, ranking, categorías, laboratorios, vencimientos, existencias o listado. **Regresar** cierra el diálogo. Al abrirlo de nuevo se recalculan los resultados.

## Relación con Funciones listas de Java.html
El manual parte de estudiantes, carreras y notas. Aquí los medicamentos son los elementos, la categoría es la clave de agrupación y precio o cantidad son los valores numéricos. Como en la práctica del docente, primero se filtran objetos completos y después se proyectan campos. Cada operación terminal consume su stream.

En la tabla, **G** representa GestionMedicamentos, **R** ReporteMedicamentos, **P** FrmPrincipal y **F** FrmReportes.

| Funciones o interfaces | Clase y método | Uso |
|---|---|---|
| stream, filter, Predicate, and, or, negate, test | G.consultar, G.BAJO y G.vencido | Combinar código o nombre con categoría, laboratorio y estado. test es el método que filter invoca sobre el predicado. |
| map, distinct, sorted, toList, Function | G.opciones | Extraer y ordenar categorías o laboratorios únicos. |
| Comparator, comparing, comparingDouble, comparingInt, reversed, thenComparing | G.consultar y comparadores de G, R.ranking | Ordenar y desempatar por nombre o código. |
| sort | G.cargarEjemplos | Ordenar el ArrayList inicial. sorted deja intacto ese orden al consultar. |
| limit, skip | R.ranking | Separar los primeros tres del resto, como en el ejercicio del podio. |
| forEach, Consumer | P.refrescar | Agregar filas a la tabla. |
| count, allMatch | R.existencias | Contar stock bajo y verificar disponibilidad general. |
| anyMatch, findFirst | G.registrar, G.buscar | Rechazar duplicados y localizar por código. |
| noneMatch | R.vigencia | Avisar si no hay vencidos. |
| Optional.isEmpty, isPresent, ifPresent | G.modificar, G.actualizarCantidad, P.inventario | Validar existencia y actuar solo si se encontró el objeto. |
| max, min, Optional.map, orElse | R.precios | Presentar extremos o un mensaje sin datos. |
| mapToInt, asLongStream, sum | R.unidades | Sumar cantidades con acumulador long. |
| mapToDouble, average | R.promedio | Obtener un OptionalDouble sin inventar un precio para la lista vacía. |
| map, reduce, BinaryOperator | R.valor | Multiplicar precio por unidades y sumar desde cero con BigDecimal. |
| removeIf | G.eliminar | Borrar por clave. |
| replaceAll, UnaryOperator | G.modificar, G.renombrarCategoria | Sustituir un registro o reclasificar mediante copias como en el ejercicio 11. |
| collect, Collectors.groupingBy, counting, averagingDouble, mapping, toList | R.categorias | Obtener cantidad, precio medio y lista identificada por grupo, siguiendo los ejercicios 8 y 9. |
| Collectors.partitioningBy | R.vigencia | Formar dos listas con claves booleanas. |
| Collectors.joining | R.listado, R.ranking, R.fechas | Unir líneas y bloques de texto. |
| Collectors.toSet | R.laboratorios | Reunir laboratorios sin duplicados y ordenar al presentar. |
| Collectors.toMap, summarizingDouble | R.existencias | Indexar por código único y calcular mínimo, media y máximo de unidades. |
| Map.merge, computeIfAbsent, getOrDefault | R.laboratorios | Sumar unidades por laboratorio, abrir listas de reposición bajo demanda y mostrar “ninguno” cuando corresponda. |
| Map.forEach | R.categorias, R.existencias | Recorrer pares clave y valor en orden. |
| Supplier, get | F.constructor | Calcular solo el reporte seleccionado. El get pertenece a Supplier. |

### Cómo leer las lambdas
- `m -> m.getCantidad() > 0` recibe un medicamento y devuelve un booleano. Con **and** se agrega el máximo de diez y con **negate** se obtiene el caso sin stock a partir de CON_STOCK.
- `Medicamento::getCategoria` equivale a `m -> m.getCategoria()`. Se pasa la función para aplicarla a cada elemento.
- `m -> m.getCategoria().equals(anterior) ? m.conCategoria(destino) : m` devuelve una copia para los afectados y conserva las demás referencias. Un setter devuelve void y por eso no sirve como transformación de map.
- `BigDecimal::add` recibe el acumulado y el subtotal siguiente. En cambio, `reporte::ranking` se llama sin parámetros y produce texto.

El manual también muestra flatMap para listas anidadas, compose y andThen para encadenar transformaciones, y toCollection para escoger una colección destino. Aquí se parte de una lista plana, basta una proyección por campo y los resultados de consulta son de lectura. La lista de Stream.toList no se modifica. Tampoco se necesita Optional.get para extraer un resultado ausente.

## Verificación ejecutada
Compilación UTF-8 y ejecución con Amazon Corretto 17.0.21.1 en Windows. Una prueba auxiliar externa al proyecto realizó 40 comprobaciones y accionó los botones Swing mediante doClick. Se revisaron capturas de la ventana a 1050 × 620 y del diálogo a 820 × 550. Estos casos permiten repetir la demostración desde una carga nueva.

| Caso | Resultado observado |
|---|---|
| Inicio | 10 registros, 194 unidades, S/ 1084,00 y precio medio S/ 6,65. |
| Precios y clasificación | Máximo M03, mínimo M01. Primeros M06, M01 y M08 con 60, 40 y 35. |
| Antiinflamatorio | 3 registros. (4 + 9 + 10) / 3 se muestra como 7,67. |
| Laboratorios | Andes 32, Nova 59 y Sol 103 unidades. |
| Estado | Bajo M07, M04 y M02. Agotados M03 y M09. Vencidos M03 y M07. Próximos M02, M04 y M08. M05 queda fuera por vencer el día 31. |
| Buscar PRO, Antiinflamatorio, Andes y bajo | Solo Ibuprofeno. La búsqueda m01 también devolvió una coincidencia. |
| Orden | Se contrastaron ambas secuencias de precios, nombre en agotados y cantidad en bajo. Las consultas conservaron el orden original. |
| Alta X, categoría Test, precio 1,25 y cantidad 3 | 11 registros y S/ 1087,75. Se renombró Test a Nueva y se editó X desde la búsqueda a 5 unidades. Total de 199 unidades. |
| Limpiar, cancelar y confirmar baja | Se quitó la selección. Cancelar conservó X y confirmar restauró la lista inicial. |
| Datos inválidos | Se rechazaron duplicado, campos vacíos, precio cero o negativo, cantidad negativa y 2025-02-29. Hubo avisos al modificar o eliminar sin selección. |
| Buscar zzzz y mostrar todos | Aviso sin coincidencias y tabla vacía. Mostrar todos recuperó los registros. |
| Reportes | Las siete opciones produjeron texto y Regresar cerró el diálogo. |
| Sin registros | Tabla vacía, cero unidades y valor, promedio ausente, extremos sin datos y aviso de inventario vacío. |

**Control aritmético.** En orden M01 a M10, los subtotales son 100 + 40 + 0 + 40 + 132 + 480 + 7 + 105 + 0 + 180 = 1084. La suma de precios es 66,50. Se divide entre diez registros, sin ponderar por unidades.

## Limitaciones
- El almacenamiento dura una sesión. Al reiniciar se vuelven a cargar los ejemplos ficticios. Los totales incluyen existencias vencidas porque reflejan el conteo físico.
- Un registro tiene un único vencimiento. Categorías y laboratorios distinguen mayúsculas y tildes. El precio máximo es S/ 999999999,99 y la cantidad máxima por registro es 2147483647.
- Las ventanas se construyeron con Swing en Java. No se encontró el complemento GUI Designer en el entorno y no se incluyen archivos .form. Se verificó con el JDK directamente, sin ejecutar el proyecto desde IntelliJ.

## Conclusiones
Una misma colección permite responder preguntas distintas sin duplicar inventarios. El código único mantiene la edición correcta aunque cambie el orden visible. La diferencia entre una consulta y una actualización se aprecia al comparar sorted con sort y map con replaceAll.

## Guía breve de defensa
1. Abre Main y sigue el mismo objeto gestion hasta los reportes. Explica por qué listar devuelve una vista de solo lectura estructural.
2. Predice qué ocurre con 0, 1, 10 y 11 unidades. Muestra BAJO y cambia el filtro. Compara hoy, día 30 y día 31.
3. Ordena por precio y edita una fila filtrada. Enseña seleccion y modificar para justificar por qué se usa el código.
4. Abre Categorías y calcula el promedio de antiinflamatorios. Compara groupingBy con las dos claves de partitioningBy en Vencimientos.
5. Termina con valor y promedio. Explica por qué el acumulador tiene identidad cero y por qué una media sin registros se representa con un opcional.

