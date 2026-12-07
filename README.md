# Terminal Portuaria — Logística y Transporte de Cargas

## Contexto y Objetivos de la Clase

Este ejercicio está diseñado como puente entre **Programación con Objetos 1** y **Programación con Objetos 2**. El objetivo es modelar el dominio de una  terminal portuaria y empresa de transporte, evolucionando el diseño de forma
incremental mediante refactorizaciones. Para tal fin haremos uso del lenguaje de programacion **Java**.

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
- Un **contenedor estándar sobrecargado `"DRY-003"`** con tara `3` tn y carga `28` tn:
  - no puede crearse, ya que su peso total (`31` tn) supera el máximo permitido de `30` tn.Lanza una **ContenedorInvalidoException**
- Un **contenedor reefer `"REF-001"`** con tara `3` tn, carga `17` tn, temperatura objetivo `4.0°C` y consumo `10` kW/h:
  - tiene un peso total de **20 tn**: `3 + 17`.
  - tiene un costo diario de **$44.000**: `10.000 + (20 * 1.500) + (10 * 400)`.
- Un **contenedor reefer estándar`"REF-002"`**  con tara `3` tn, carga `17` tn, temperatura objetivo `-18.0°C` y consumo `15` kW/h:
  - tiene un peso total de **20 tn**: `3 + 17`.
  - tiene un costo diario de **$51.000**: `10.000 + (20 * 1.500) + (15 * 400) + 5.000`.

---

## Etapa 2: Unidades de Transporte y Validaciones

Para sacar los contenedores del puerto hacia los centros de distribución (ej. Zárate, Rosario o Mercado Central), la empresa opera con **unidades de transporte de distinta naturaleza**: vehículos terrestres y embarcaciones fluviales.

Aunque funcionan de manera completamente diferente en su mecánica y tarifas, desde la operación logística todas las unidades de transporte cumplen el mismo rol y deben responder ante las mismas tres operaciones: **cargar contenedores**, **cotizar el costo de traslado** para una distancia dada y **realizar viajes** hacia un destino concreto.

### 2.1: Transporte Terrestre (Camiones)

Todos los vehículos terrestres comparten una misma estructura operativa y exactamente el mismo protocolo de seguridad cada vez que se intenta cargar un contenedor en ellos:

1. Verificar que el camión esté habilitado para operar.
2. Verificar que no supere la **cantidad máxima de contenedores** permitida para ese modelo.
3. Verificar que no supere su **capacidad máxima de peso** (en toneladas).
4. Verificar **compatibilidad térmica** (si el camión admite o no contenedores refrigerados).
5. Incorporar el contenedor a la carga del camión.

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
- **Costo de traslado:** tarifa base fija de `$80.000` + `$300` por kilómetro + `$20` por tonelada transportada (sin multiplicar por kilómetro).


### Requerimientos de la Etapa 2

#### 1. Carga de contenedores y validaciones
- **Incorporación de carga:** Permitir cargar contenedores en cualquier unidad de transporte respetando las reglas propias de su medio.
- **Límites operativos:** Impedir la carga si la unidad no está habilitada para operar, si excede su cantidad máxima de contenedores o si supera su peso máximo permitido.
- **Compatibilidad térmica:** Rechazar el intento de cargar un contenedor refrigerado en unidades que no cuentan con soporte para cadena de frío.
- **Manejo de errores:** Distinguir claramente los distintos motivos de rechazo (exceso de capacidad, incompatibilidad de carga o unidad no habilitada) dentro de una misma familia de errores de transporte.

#### 2. Cálculo de costos de traslado
- **Cotización por distancia:** Permitir calcular cuánto costaría trasladar la carga actual de una unidad a lo largo de una distancia dada (en kilómetros), sin necesidad de ejecutar el viaje.
- **Viajes sin recorrido:** Si la distancia consultada es `0` km, el costo es `$0` para cualquier unidad.
- **Distancias inválidas:** Rechazar cualquier consulta de costo con distancia negativa.

#### 3. Ejecución de viajes
- **Realizar traslado:** Permitir enviar cualquier unidad de transporte hacia un **destino** (ej. `"Zárate"`) indicando la **distancia** a recorrer (en kilómetros), siempre que se encuentre habilitada para operar.
- **Registro de recorrido:** Cada viaje realizado debe actualizar los **kilómetros totales recorridos** por la unidad y registrar su **último destino** alcanzado.
- **Validación del viaje:** Impedir iniciar un viaje si la unidad no está habilitada para operar o si la distancia indicada es menor o igual a `0` km.

#### Escenario de prueba Etapa 2

Se utilizan contenedores de la etapa anterior (**`"DRY-001"`** de `20` tn, **`"DRY-002"`** vacío de `2` tn, **`"REF-001"`** de `20` tn y **`"REF-002"`** de `20` tn), junto con un contenedor estándar liviano **`"DRY-003"`** de tara `2` tn y carga `8` tn (peso total `10` tn). Se dispone de tres unidades de transporte: un **Camión con Semirremolque**, un **Camión Bitren Refrigerado** y una **Barcaza Fluvial**.

Probar la siguiente secuencia sobre el **Camión con Semirremolque** (capacidad máxima: `2` contenedores y `45` tn, sin refrigeración):

1. Estando vacío, se consulta el costo de traslado por `100` km: resulta en **$120.000** (`100 * (1.200 + 50 * 0)`).
2. Intenta cargar **`"REF-001"`**. No puede (se rechaza por carga incompatible, ya que no admite contenedores refrigerados).
3. Carga **`"DRY-001"`** (`20` tn). Puede. El costo de traslado para `100` km pasa a ser **$220.000** (`100 * (1.200 + 50 * 20)`).
4. Carga **`"DRY-003"`** (`10` tn). Puede (lleva `2` contenedores y `30` tn). El costo de traslado para `100` km pasa a ser **$270.000** (`100 * (1.200 + 50 * 30)`).
5. Intenta cargar **`"DRY-002"`** (`2` tn). No puede (se rechaza por exceso de capacidad, porque ya alcanzó el límite de `2` contenedores).
6. Realiza un viaje a **`"Zárate"`** de `100` km. El camión registra `100` km recorridos y su último destino pasa a ser `"Zárate"`.

Probar la siguiente secuencia sobre el **Camión Bitren Refrigerado** (capacidad máxima: `3` contenedores y `60` tn, con refrigeración):

1. Carga **`"DRY-001"`** (`20` tn). Puede. Como no lleva carga refrigerada, su costo de traslado para `100` km es **$260.000** (`100 * (1.800 + 40 * 20)`).
2. Carga **`"REF-001"`** (`20` tn). Puede (acumula `40` tn). Ahora sí aplica el cargo fijo por generador activo, por lo que su costo de traslado para `100

---

## Etapa 3: Mantenimiento y Desgaste de Unidades:

Las unidades terrestres sufren desgaste con los viajes realizados y pasan por distintos **estados operativos**:

1. **Operativo:** Es el estado inicial. Puede cargar contenedores y realizar viajes normalmente. Cada vez que realiza un viaje de más de `300 km`, suma un desgaste. Al acumular **3 viajes largos** (`> 300 km`), pasa automáticamente a estado **Requiere Revisión**.

2. **Requiere Revisión:** Puede seguir viajando, pero su capacidad máxima de carga se reduce al **70%** de su capacidad nominal (si actualmente tiene más peso que ese límite, no puede iniciar un viaje) y su costo de traslado tiene un recargo del **15%** por ineficiencia mecánica. Si realiza 2 viajes más en este estado, pasa a **Fuera de Servicio**.

3. **Fuera de Servicio:** La unidad no puede cargar contenedores ni realizar viajes (cualquier intento lanza una excepción).

Toda unidad puede ser enviada a **taller de mantenimiento**, lo que restablece su estado a **Operativo** y reinicia su contador de desgaste en cero.

### Requerimientos de la etapa 3

> **Restricción:** No está permitido modelar los estados utilizando enumerativos ni variables booleanas. Debe resolverse mediante composición y delegación polimórfica .

#### Escenario de prueba etapa 3

Se utiliza un **Camión con Semirremolque** nuevo (en estado **Operativo**, capacidad nominal `45` tn) y dos contenedores estándar: **`"DRY-001"`** (`20` tn) y **`"DRY-004"`** (tara `3` tn, carga `17` tn $\rightarrow$ `20` tn; sumados totalizan `40` tn).

Probar la siguiente secuencia de operaciones y viajes:

1. Se cargan **`"DRY-001"`** y **`"DRY-004"`** (`40` tn en total). El camión realiza un viaje corto de `200` km a Campana. Puede. Su costo es **$640.000**: `200 * (1.200 + 50 * 40)`. Como la distancia no supera los `300` km, no suma desgaste y sigue **Operativo**.
2. Realiza un viaje largo de `400` km a Rosario. Puede. Acumula **1 viaje largo** de desgaste, sigue **Operativo**.
3. Realiza un segundo viaje largo de `350` km. Acumula **2 viajes largos**, sigue **Operativo**.
4. Realiza un tercer viaje largo de `500` km. Al llegar a **3 viajes largos**, el camión pasa automáticamente a estado **Requiere Revisión**.
5. Estando en **Requiere Revisión**, su capacidad máxima se reduce al 70% de `45` tn, es decir, **31.5 tn**. Como actualmente lleva `40` tn encima, intenta iniciar un viaje de `100` km y **no puede** (lanza excepción por superar la capacidad reducida).
6. Se descarga **`"DRY-004"`**, quedando con **`"DRY-001"`** (`20` tn $\le 31.5$ tn). Ahora intenta realizar un viaje de `100` km y **puede**. Debido al recargo del 15% por ineficiencia mecánica, el costo del traslado pasa a ser **$253.000**: `(100 * (1.200 + 50 * 20)) * 1.15`. Lleva **1 viaje** en revisión.
7. Realiza un segundo viaje de `100` km en este estado. Al completar **2 viajes** en revisión, pasa automáticamente a estado **Fuera de Servicio**.
8. Estando **Fuera de Servicio**, intenta cargar **`"DRY-002"`** y **no puede** (lanza excepción). Intenta realizar un viaje de `50` km y **tampoco puede** (lanza excepción).
9. Se envía el camión al **taller de mantenimiento**. Vuelve a estado **Operativo**, recupera su capacidad máxima de `45` tn y reinicia su desgaste en `0`, pudiendo volver a cargar **`"DRY-PESADO"`** (`40` tn totales) y viajar sin recargo.

---

## Etapa 4: Centro de Despacho

El **Centro de Despacho** administra la flota de unidades de transporte de la empresa y el historial de viajes realizados.

### Modelado de Viajes con record

Cada vez que una unidad realiza un traslado exitoso, se registra un comprobante inmutable del viaje denominado ** Hoja de ruta**:
Compuesta por destino, distanciaKM, pesoTransportado,costoTotal


### Requerimientos del Centro de Despacho

1. **Unidades disponibles para un contenedor:** Dada una lista de unidades en playa y un contenedor, obtener todas las unidades que actualmente están en condiciones de cargarlo.

2. **Mejor cotización:** Dado un contenedor y una distancia en kilómetros, devolver un `Optional` con la unidad disponible que ofrezca el **menor costo de traslado**. Luego, proveer un método que devuelva la unidad elegida o lance una excepción de dominio si no existe una unidad disponible.

3. **Peso total en tránsito:** Calcular el peso total de todos los contenedores actualmente cargados en toda la flota.

4. **¿Hay alerta de flota?:** Determinar si **más de la mitad** de las unidades terrestres de la flota se encuentran en estado `Requiere Revisión` o `Fuera de Servicio`.

5. **Total facturado en hojas de ruta:** Sumar el `costoTotal()` de todos los registros `HojaDeRuta` emitidos hacia un destino particular.

### Requerimientos de Aduana y Facturación :

La terminal portuaria debe poder emitir el **Manifiesto de Carga de Aduana (AFIP / DGA)** detallando todos los contenedores actualmente cargados en sus unidades. Como la normativa aduanera solo reconoce los tipos de contenedores homologados en el sistema, cada línea del manifiesto debe formatearse según la clasificación de la carga:

- **Carga estándar:** `"ESTANDAR [<codigo>] - Peso: <pesoTotal> tn - Seguro carga seca"`
- **Carga refrigerada bajo cero (temperatura objetivo menor a `0°C`):** `"REEFER CONGELADO [<codigo>] - Temp: <temperatura>°C - Consumo: <consumo> kW/h - Precinto Senasa"`
- **Carga refrigerada sobre cero (temperatura objetivo mayor o igual a `0°C`):** `"REEFER REFRIGERADO [<codigo>] - Temp: <temperatura>°C - Consumo: <consumo> kW/h - Precinto Senasa"`

**Nota de diseño:** El formato aduanero es una responsabilidad externa de exportación y reporte; los contenedores del dominio no deben conocer las reglas de presentación de AFIP ni de Senasa.

#### Escenario de prueba Etapa 4:

El **Centro de Despacho Buenos Aires** administra una flota compuesta por tres unidades:
- **Semirremolque 01** (Operativo, vacío).
- **Bitren 01** (Operativo, vacío).
- **Semirremolque 02** (en estado **Requiere Revisión**, vacío).

Se cuenta con los contenedores **`"DRY-001"`** (`20` tn), **`"REF-001"`** (`20` tn, `4.0°C`, `10` kW/h) y **`"REF-002"`** (`20` tn, `-18.0°C`, `15` kW/h).

Probar la siguiente secuencia:

1. **Consultas iniciales:**
   - Al consultar qué unidades están disponibles para cargar **`"REF-001"`**, solo devuelve al **Bitren 01** (los semirremolques no admiten frío).
   - Al consultar la mejor cotización para trasladar **`"DRY-001"`** a `100` km, devuelve al **Semirremolque 01** (su costo es `$220.000`, menor que los `$260.000` del Bitren 01 y que los `$253.000` con recargo del Semirremolque 02).
   - El peso total en tránsito de la flota es **0 tn** y **no hay alerta de flota** (solo 1 de 3 unidades está degradada, no supera la mitad).
2. **Despacho y emisión de Hojas de Ruta:**
   - Se carga **`"DRY-001"`** en el **Semirremolque 01** y se despacha a `"Córdoba"` (`700` km). Se registra una `HojaDeRuta` con costo **$1.540.000** (`700 * (1.200 + 50 * 20)`).
   - Se cargan **`"REF-001"`** y **`"REF-002"`** en el **Bitren 01** y se despachan a `"Rosario"` (`300` km). Se registra una `HojaDeRuta` con costo **$1.035.000** (`300 * (1.800 + 40 * 40) + 15.000`).
   - Luego, el **Semirremolque 01** realiza dos viajes largos más y pasa a **Requiere Revisión**.
3. **Verificaciones finales:**
   - El peso total en tránsito de toda la flota es **60 tn** (`20` tn en Semirremolque 01 + `40` tn en Bitren 01).
   - Ahora **sí hay alerta de flota** (2 de 3 unidades están en revisión).
   - El total facturado en hojas de ruta con destino `"Córdoba"` es **$1.540.000**, y hacia `"Mendoza"` es **$0**.
   - Si se pide despachar un contenedor de `25` tn tras enviar todas las unidades a **Fuera de Servicio**, la cotización devuelve un `Optional` vacío y el método de asignación directa lanza una excepción de dominio.
   - Al emitir el **Manifiesto de Carga de Aduana (AFIP / DGA)**, se obtienen las siguientes 3 líneas:
     - `"ESTANDAR [DRY-01] - Peso: 20.0 tn - Seguro carga seca"`
     - `"REEFER REFRIGERADO [REF-001] - Temp: 4.0°C - Consumo: 10.0 kW/h - Precinto Senasa"`
     - `"REEFER CONGELADO [REF-002] - Temp: -18.0°C - Consumo: 15.0 kW/h - Precinto Senasa"`
