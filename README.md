# Terminal Portuaria — Logística y Transporte de Cargas
 
## Contexto y Objetivos de la Clase
 
Este ejercicio está diseñado como puente entre **Programación con Objetos 1** y **Programación con Objetos 2**. El objetivo es modelar el dominio de una terminal portuaria y empresa de transporte, evolucionando el diseño de forma
incremental mediante refactorizaciones. Para tal fin haremos uso del lenguaje de programación **Java**.
 
## Etapa 1: Contenedores y Cargas
 
Para empezar a modelar nuestro sistema de logística, vamos a enfocarnos primero en la unidad básica de transporte: los **contenedores**.
 
Todo contenedor tiene un **código identificador** (por ejemplo, `"DRY-100"`), su **peso tara** (lo que pesa vacío, en toneladas) y el **peso de la carga** que lleva adentro (también en toneladas). Una vez creados, estos tres datos quedan fijos y no pueden modificarse.
 
En esta primera etapa vamos a trabajar con **dos tipos de contenedores**:
 
### 1.1: Contenedor Estándar (Dry Van)
 
Es el contenedor clásico cerrado para carga general seca, como autopartes, textiles o granos embolsados. No necesita equipamiento especial, por lo que se define únicamente con los datos básicos de cualquier contenedor.
 
### 1.2: Contenedor Refrigerado (Reefer)
 
Se utiliza para transportar mercadería que no puede perder la cadena de frío, como carne de exportación, frutas o medicamentos. Además de los datos básicos, necesitamos conocer su **temperatura objetivo** (en grados Celsius, ej. `-18.0`) y su **consumo eléctrico** (en kW/hora).
 
### 1.3: Cálculo de Costo Diario de Almacenamiento
 
Mantener un contenedor almacenado tiene un costo diario. Todos los contenedores parten de un **cargo fijo base** de `$10.000` y siguen siempre la misma fórmula general:
 
$$\text{Costo Diario} = \text{Tarifa Base} + \text{Costo por Peso} + \text{Adicional Específico}$$
 
- El **costo por peso** es siempre de `$1.500` por cada tonelada de peso total (`pesoTara + pesoCarga`).
- El **adicional específico** depende del tipo de contenedor:
  - **Contenedor Estándar:** no tiene recargos adicionales (`$0`).
  - **Contenedor Refrigerado:** suma `$400` por cada kW/hora de consumo. Además, si la temperatura objetivo es **inferior a `0°C`**, se agrega un recargo fijo de `$5.000` por mantenimiento criogénico.
 
### Requerimientos de la Etapa 1
 
#### Sobre la creación y validez de los contenedores
- **Inmutabilidad:** Garantizar que los datos de un contenedor no puedan modificarse una vez creado.
- **Reglas de seguridad:** Impedir la creación de contenedores inválidos verificando que:
  - Ningún contenedor supere las **30 toneladas** de peso total, ni tenga pesos negativos.
  - El código identificador respete estrictamente el formato `DRY-xxx` o `REF-xxx` (siempre con tres dígitos).
- **Fabricación simplificada:** Contar con una herramienta centralizada que facilite el alta de las configuraciones habituales de contenedores (como un estándar vacío con tara fija de `2.0` tn o un refrigerado congelado estándar a `-18.0°C`), evitando especificar todos sus parámetros técnicos cada vez.
 
#### Sobre las consultas y el cálculo de costos
- **Información básica:** Permitir consultar el código identificador, el peso tara, el peso de carga y el peso total de cualquier contenedor.
- **Costo diario:** Calcular el costo de almacenamiento diario de cualquier contenedor según su tipo y características.
 
#### Escenario de prueba etapa 1
 
Los contenedores trabajan bajo una tarifa base diaria de `$10.000`, un costo por peso de `$1.500` por tonelada y un límite máximo de `30` toneladas por contenedor.
 
- Un **contenedor estándar `"DRY-001"`** con tara `2` tn y carga `18` tn:
  - tiene un peso total de **20 tn**: `2 + 18`.
  - tiene un costo diario de **$40.000**: `10.000 + (20 * 1.500)`.
- Un **contenedor estándar vacío `"DRY-002"`** creado mediante el método de fábrica:
  - tiene un peso total de **2 tn**: `2.0 + 0`.
  - tiene un costo diario de **$13.000**: `10.000 + (2 * 1.500)`.
- Un **contenedor estándar sobrecargado `"DRY-099"`** con tara `3` tn y carga `28` tn:
  - no puede crearse, ya que su peso total (`31` tn) supera el máximo permitido de `30` tn. Lanza una excepción de contenedor inválido (`ContenedorException`).
- Un **contenedor reefer `"REF-001"`** con tara `3` tn, carga `17` tn, temperatura objetivo `4.0°C` y consumo `10` kW/h:
  - tiene un peso total de **20 tn**: `3 + 17`.
  - tiene un costo diario de **$44.000**: `10.000 + (20 * 1.500) + (10 * 400)`.
- Un **contenedor reefer estándar `"REF-002"`** con tara `3` tn, carga `17` tn, temperatura objetivo `-18.0°C` y consumo `15` kW/h:
  - tiene un peso total de **20 tn**: `3 + 17`.
  - tiene un costo diario de **$51.000**: `10.000 + (20 * 1.500) + (15 * 400) + 5.000`.
 
---
 
## Etapa 2: Unidades de Transporte y Validaciones
 
Para sacar los contenedores del puerto hacia los centros de distribución, la empresa opera con **unidades de transporte de distinta naturaleza**: vehículos terrestres y embarcaciones fluviales.
 
Aunque funcionan de manera completamente diferente en su mecánica y tarifas, desde la operación logística todas las unidades de transporte cumplen el mismo rol y deben responder ante las mismas operaciones: **cargar y descargar contenedores**, y **cotizar el costo de traslado** para una distancia determinada (en kilómetros).
 
### 2.1: Transporte Terrestre (Camiones)
 
Todos los vehículos terrestres comparten una misma estructura operativa y exactamente el mismo protocolo de seguridad cada vez que se intenta cargar un contenedor en ellos:
 
1. Verificar que no supere la **cantidad máxima de contenedores** permitida para ese modelo.
2. Verificar que no supere su **capacidad máxima de peso** (en toneladas).
3. Verificar **compatibilidad térmica** (si el camión admite o no contenedores refrigerados).
4. Incorporar el contenedor a la carga del camión.
 
Actualmente la flota terrestre cuenta con dos tipos de camiones:
 
#### Camión con Semirremolque (Chasis y Acoplado)
- **Capacidad:** hasta **2 contenedores** y **45 toneladas** máximas.
- **Compatibilidad:** **no** admite contenedores refrigerados.
- **Costo de traslado:** `$1.200` por kilómetro recorrido + `$50` por cada tonelada transportada por kilómetro:
  $$\text{Costo} = \text{Distancia} \times (1.200 + 50 \times \text{Peso Total})$$
 
#### Camión Bitren Refrigerado
- **Capacidad:** hasta **3 contenedores** y **60 toneladas** máximas.
- **Compatibilidad:** admite tanto contenedores estándar como refrigerados.
- **Costo de traslado:** `$1.800` por kilómetro recorrido + `$40` por cada tonelada transportada por kilómetro. Además, si lleva al menos un contenedor refrigerado, suma un cargo fijo de `$15.000` por el uso del generador durante el viaje.
 
### 2.2: Transporte Fluvial (Hidrovía Paraná-Paraguay)
 
A diferencia de los camiones, las embarcaciones no tienen límites por cantidad de unidades ni siguen las restricciones viales del transporte terrestre, operando únicamente por tonelaje total de desplazamiento.
 
#### Barcaza Fluvial
- **Capacidad:** sin límite de cantidad de contenedores, pero hasta **500 toneladas** máximas.
- **Compatibilidad:** admite cualquier tipo de contenedor.
- **Costo de traslado:** tarifa base fija de `$80.000` + `$20` por tonelada transportada. El costo **no depende de la distancia** recorrida.
 
---
 
### Requerimientos de la Etapa 2
 
#### 1. Carga y descarga de contenedores
- **Incorporación de carga:** Permitir cargar contenedores en cualquier unidad de transporte respetando las reglas propias de su medio.
- **Descarga de contenedores:** Permitir retirar un contenedor previamente cargado en la unidad.
- **Límites operativos:** Impedir la carga si se excede la cantidad máxima de contenedores de la unidad o si se supera su peso máximo permitido.
- **Compatibilidad térmica:** Rechazar el intento de cargar un contenedor refrigerado en unidades que no cuentan con soporte para cadena de frío.
- **Sin duplicados:** Un mismo contenedor no puede cargarse dos veces en la misma unidad.
- **Descarga válida:** Intentar descargar un contenedor que no está cargado en la unidad se rechaza.
- **Consulta de la carga:** Permitir conocer los contenedores cargados en una unidad, sin que quien realiza la consulta pueda alterar la carga de la unidad.
- **Consulta de viabilidad:** Permitir preguntar si una unidad puede cargar un determinado contenedor, sin que la consulta falle ni modifique nada.
- **Manejo de errores:** Distinguir claramente los distintos motivos de rechazo (exceso de cantidad de contenedores, exceso de peso, incompatibilidad de carga, contenedor ya cargado o contenedor no cargado) dentro de una misma familia de errores de transporte.
 
#### 2. Cálculo de costos de traslado
- **Cotización por distancia:** Permitir calcular cuánto costaría trasladar la carga actual de una unidad a lo largo de una distancia dada (en kilómetros), aplicando la tarifa correspondiente según su tipo y peso acumulado.
 
---
 
#### Escenario de prueba Etapa 2
 
Se utilizan contenedores de la etapa anterior (**`"DRY-001"`** de `20` tn, **`"DRY-002"`** vacío de `2` tn, **`"REF-001"`** de `20` tn y **`"REF-002"`** de `20` tn), junto con un contenedor estándar liviano **`"DRY-003"`** de tara `2` tn y carga `8` tn (peso total `10` tn). Se dispone de tres unidades de transporte: un **Camión con Semirremolque**, un **Camión Bitren Refrigerado** y una **Barcaza Fluvial**.
 
Probar la siguiente secuencia sobre el **Camión con Semirremolque** (capacidad máxima: `2` contenedores y `45` tn, sin refrigeración):
 
1. Estando vacío, se consulta el costo de traslado por `100` km: resulta en **$120.000** (`100 * (1.200 + 50 * 0)`).
2. Intenta cargar **`"REF-001"`**. No puede (se rechaza por carga incompatible, ya que no admite contenedores refrigerados).
3. Carga **`"DRY-001"`** (`20` tn). Puede. El costo de traslado para `100` km pasa a ser **$220.000** (`100 * (1.200 + 50 * 20)`).
4. Carga **`"DRY-003"`** (`10` tn). Puede (lleva `2` contenedores y `30` tn). El costo de traslado para `100` km pasa a ser **$270.000** (`100 * (1.200 + 50 * 30)`).
5. Intenta cargar **`"DRY-002"`** (`2` tn). No puede (se rechaza por exceso de cantidad de contenedores, porque ya alcanzó el límite de `2`).
6. Descarga **`"DRY-003"`**. El camión queda con `1` contenedor (`20` tn) y vuelve a tener lugar disponible.
7. Intenta cargar nuevamente **`"DRY-001"`**. No puede (se rechaza porque el contenedor ya está cargado en la unidad).
8. Intenta descargar **`"DRY-003"`**, que ya fue descargado. No puede (se rechaza porque el contenedor no está cargado en la unidad).
9. Consulta los contenedores cargados: solo se encuentra **`"DRY-001"`**. Aun así, no es posible alterar la carga del camión a través del resultado de la consulta.
10. Consulta si puede cargar **`"DRY-002"`**: **sí**. Consulta si puede cargar **`"REF-001"`**: **no**. Consulta si puede cargar **`"DRY-001"`**: **no**. Ninguna de estas consultas modifica la carga ni lanza errores.
 
Probar la siguiente secuencia sobre el **Camión Bitren Refrigerado** (capacidad máxima: `3` contenedores y `60` tn, con refrigeración):
 
1. Carga **`"DRY-001"`** (`20` tn). Puede. Como no lleva carga refrigerada, su costo de traslado para `100` km es **$260.000** (`100 * (1.800 + 40 * 20)`).
2. Carga **`"REF-001"`** (`20` tn). Puede (acumula `40` tn). Ahora sí aplica el cargo fijo por generador activo, por lo que su costo de traslado para `100` km pasa a ser **$355.000** (`100 * (1.800 + 40 * 40) + 15.000`).
3. Carga **`"REF-002"`** (`20` tn) e intenta luego cargar **`"DRY-003"`** (`10` tn): **`"REF-002"`** entra justo (`60` tn y `3` contenedores), pero **`"DRY-003"`** es rechazado (la unidad ya llegó al máximo de `3` contenedores y de `60` tn).
 
Probar sobre la **Barcaza Fluvial** (capacidad máxima: `500` tn, sin límite de contenedores):
 
1. Carga **`"DRY-001"`** (`20` tn) y **`"REF-002"`** (`20` tn). Puede (peso total `40` tn).
2. Consulta el costo de traslado por `300` km, que resulta en **$80.800** (`80.000 + (40 * 20)`). La distancia no influye en el costo.
3. Como la tarifa de la barcaza no depende de la distancia, consultar el traslado por `1` km o por `300` km da el mismo costo: **$80.800**.
 
---
 
## Etapa 3: Viajes, Desgaste y Mantenimiento
 
Ahora que las unidades de transporte pueden cargarse y cotizar sus recorridos, necesitamos incorporar la operación de **realizar viajes** (indicando la distancia en kilómetros a recorrer).
 
A medida que realizan viajes, las unidades terrestres acumulan desgaste y atraviesan distintos **estados operativos** que determinan si pueden salir a ruta, cuánto cuesta operarlas y qué operaciones de carga admiten:
 
1. **Operativo:** Es el estado inicial de toda unidad nueva. Puede realizar viajes con normalidad y sin recargos en su tarifa, y admite tanto la carga como la descarga de contenedores. Cada viaje realizado suma kilómetros a su contador de desgaste; al superar los **1.000 km acumulados** desde su última revisión, pasa automáticamente a estado **Requiere Revisión**.
 
2. **Requiere Revisión:** La unidad aún puede circular y operar su carga con normalidad (admite cargas y descargas), pero su costo de traslado sufre un recargo del **15%** por ineficiencia mecánica (tanto al cotizar como al viajar). Además, solo soporta un último viaje de emergencia: al completar **1 viaje más** en este estado (sin importar su distancia), pasa automáticamente a **Fuera de Servicio**.
 
3. **Fuera de Servicio:** La unidad queda inhabilitada para circular: cualquier intento de realizar un viaje o cotizar un traslado es rechazado. Tampoco admite **nuevas cargas** (se rechazan por unidad no habilitada), pero sí puede **descargarse**, para poder vaciarla antes de enviarla a taller.
 
En resumen:
 
| Estado            | Cargar | Descargar | Viajar / Cotizar                 |
|-------------------|--------|-----------|----------------------------------|
| Operativo         | Sí     | Sí        | Sí, sin recargo                  |
| Requiere Revisión | Sí     | Sí        | Sí, con 15% de recargo (último viaje de emergencia) |
| Fuera de Servicio | No     | Sí        | No                               |
 
Cuando una carga es admitida por el estado de la unidad, se le sigue aplicando el mismo protocolo de seguridad de la Etapa 2 (capacidad, peso, compatibilidad térmica y duplicados).
 
En cualquier momento, una unidad terrestre puede ser enviada a **taller de mantenimiento**, lo que restablece su estado a **Operativo** y reinicia su contador de kilómetros acumulados desde la última revisión en `0`. La carga que la unidad tuviera en ese momento no se modifica.
 
La **Barcaza Fluvial** no atraviesa estados operativos: se considera siempre habilitada, no acumula desgaste y sus viajes no tienen recargos.
 
### Requerimientos de la Etapa 3
 
- **Ejecución de viajes:** Permitir que cualquier unidad realice un viaje por una distancia dada (en kilómetros), validando que la distancia sea mayor a `0` y que la unidad esté habilitada para circular.
- **Ciclo de desgaste y estados:** Gestionar dinámicamente el estado operativo de las unidades terrestres (`Operativo`, `Requiere Revisión`, `Fuera de Servicio`) a medida que suman recorridos, afectando la posibilidad de viajar, el cálculo de costos de traslado y las operaciones de carga permitidas.
- **Carga según estado:** Una unidad terrestre debe rechazar nuevas cargas cuando se encuentra Fuera de Servicio (unidad no habilitada, dentro de la misma familia de errores de transporte), pero debe permitir siempre su descarga.
- **Mantenimiento preventivo:** Permitir enviar una unidad al taller de mantenimiento para restaurar su estado operativo y reiniciar su contador de desgaste.
- **Restricción de diseño:** Los estados operativos no deben modelarse mediante enumerativos (`enum`), constantes ni variables booleanas; el comportamiento variable según el estado debe resolverse mediante composición y delegación polimórfica.
 
---
 
#### Escenario de prueba Etapa 3
 
Se utiliza un **Camión con Semirremolque** nuevo (en estado **Operativo**) con los contenedores **`"DRY-001"`** (`20` tn) y **`"DRY-004"`** (`20` tn) cargados (`40` tn en total).
 
Probar la siguiente secuencia de viajes y mantenimiento:
 
1. Realiza un primer viaje de `400` km. Puede. Su costo es **$1.280.000** (`400 * (1.200 + 50 * 40)`). Acumula `400` km de desgaste y sigue **Operativo**.
2. Realiza un segundo viaje de `450` km. Puede. Acumula `850` km de desgaste y sigue **Operativo**.
3. Realiza un tercer viaje de `300` km. Puede. Al alcanzar `1.150` km acumulados (superando el límite de `1.000` km), pasa automáticamente a estado **Requiere Revisión**.
4. Estando en **Requiere Revisión**, se consulta el costo de un traslado de `100` km: debido al recargo del 15%, pasa a ser **$368.000** (`100 * (1.200 + 50 * 40) * 1.15`).
5. Realiza un viaje de `100` km en este estado. Puede (con costo **$368.000**), pero al completar ese viaje de emergencia pasa automáticamente a estado **Fuera de Servicio**.
6. Estando **Fuera de Servicio**, intenta realizar un viaje de `50` km y **no puede** (se rechaza por unidad inhabilitada). Tampoco permite cotizar traslados.
7. Estando **Fuera de Servicio**, intenta cargar **`"DRY-003"`** (`10` tn) y **no puede** (se rechaza por unidad no habilitada). En cambio, descarga **`"DRY-004"`** y **sí puede**: el camión queda con `1` contenedor (`20` tn).
8. Se envía el camión al **taller de mantenimiento**. Vuelve a estado **Operativo** con `0` km de desgaste acumulado, conserva su carga (`"DRY-001"`) y puede volver a cargar y a viajar sin recargos.
 
---
 
