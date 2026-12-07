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

Para sacar los contenedores del puerto hacia los centros de distribución, la empresa opera con **unidades de transporte de distinta naturaleza**: vehículos terrestres y embarcaciones fluviales.

Aunque funcionan de manera completamente diferente en su mecánica y tarifas, desde la operación logística todas las unidades de transporte cumplen el mismo rol y deben responder ante las mismas operaciones: **cargar y descargar contenedores**, y **cotizar el costo de traslado** para una distancia determinada (en kilómetros).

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

---

### Requerimientos de la Etapa 2

#### 1. Carga y descarga de contenedores
- **Incorporación de carga:** Permitir cargar contenedores en cualquier unidad de transporte respetando las reglas propias de su medio.
- **Descarga de contenedores:** Permitir retirar un contenedor previamente cargado en la unidad.
- **Límites operativos:** Impedir la carga si la unidad no está habilitada para operar, si excede su cantidad máxima de contenedores o si supera su peso máximo permitido.
- **Compatibilidad térmica:** Rechazar el intento de cargar un contenedor refrigerado en unidades que no cuentan con soporte para cadena de frío.
- **Manejo de errores:** Distinguir claramente los distintos motivos de rechazo (exceso de capacidad, incompatibilidad de carga o unidad no habilitada) dentro de una misma familia de errores de transporte.

#### 2. Cálculo de costos de traslado
- **Cotización por distancia:** Permitir calcular cuánto costaría trasladar la carga actual de una unidad a lo largo de una distancia dada (en kilómetros), aplicando la tarifa correspondiente según su tipo y peso acumulado.
- **Traslados sin recorrido:** Si la distancia consultada es `0` km, el costo es `$0` para cualquier unidad.
- **Distancias inválidas:** Rechazar cualquier consulta de costo con distancia negativa.

---

#### Escenario de prueba Etapa 2

Se utilizan contenedores de la etapa anterior (**`"DRY-001"`** de `20` tn, **`"DRY-002"`** vacío de `2` tn, **`"REF-001"`** de `20` tn y **`"REF-002"`** de `20` tn), junto con un contenedor estándar liviano **`"DRY-003"`** de tara `2` tn y carga `8` tn (peso total `10` tn). Se dispone de tres unidades de transporte: un **Camión con Semirremolque**, un **Camión Bitren Refrigerado** y una **Barcaza Fluvial**.

Probar la siguiente secuencia sobre el **Camión con Semirremolque** (capacidad máxima: `2` contenedores y `45` tn, sin refrigeración):

1. Estando vacío, se consulta el costo de traslado por `100` km: resulta en **$120.000** (`100 * (1.200 + 50 * 0)`).
2. Intenta cargar **`"REF-001"`**. No puede (se rechaza por carga incompatible, ya que no admite contenedores refrigerados).
3. Carga **`"DRY-001"`** (`20` tn). Puede. El costo de traslado para `100` km pasa a ser **$220.000** (`100 * (1.200 + 50 * 20)`).
4. Carga **`"DRY-003"`** (`10` tn). Puede (lleva `2` contenedores y `30` tn). El costo de traslado para `100` km pasa a ser **$270.000** (`100 * (1.200 + 50 * 30)`).
5. Intenta cargar **`"DRY-002"`** (`2` tn). No puede (se rechaza por exceso de capacidad, porque ya alcanzó el límite de `2` contenedores).
6. Descarga **`"DRY-003"`**. El camión queda con `1` contenedor (`20` tn) y vuelve a tener lugar disponible.

Probar la siguiente secuencia sobre el **Camión Bitren Refrigerado** (capacidad máxima: `3` contenedores y `60` tn, con refrigeración):

1. Carga **`"DRY-001"`** (`20` tn). Puede. Como no lleva carga refrigerada, su costo de traslado para `100` km es **$260.000** (`100 * (1.800 + 40 * 20)`).
2. Carga **`"REF-001"`** (`20` tn). Puede (acumula `40` tn). Ahora sí aplica el cargo fijo por generador activo, por lo que su costo de traslado para `100` km pasa a ser **$355.000** (`100 * (1.800 + 40 * 40) + 15.000`).
3. Carga **`"REF-002"`** (`20` tn) e intenta luego cargar **`"DRY-003"`** (`10` tn): **`"REF-002"`** entra justo (`60` tn y `3` contenedores), pero **`"DRY-003"`** es rechazado por exceso de capacidad.

Probar sobre la **Barcaza Fluvial** (capacidad máxima: `500` tn, sin límite de contenedores):

1. Carga **`"DRY-001"`** (`20` tn) y **`"REF-002"`** (`20` tn). Puede (peso total `40` tn).
2. Consulta el costo de traslado por `300` km, que resulta en **$170.800** (`80.000 + (300 * 300) + (40 * 20)`).
3. Si se consulta un traslado de distancia `0` km en cualquiera de las unidades, el costo es **$0**, y ante una distancia negativa se rechaza la operación.

---

## Etapa 3: Viajes, Desgaste y Mantenimiento

Ahora que las unidades pueden cargarse y cotizar sus recorridos, necesitamos incorporar la operación de **realizar viajes** (indicando la distancia en kilómetros a recorrer).

A medida que realizan viajes, las unidades terrestres sufren desgaste mecánico y atraviesan distintos **estados operativos** que condicionan su comportamiento:

1. **Operativo:** Es el estado inicial de toda unidad nueva. Puede cargar contenedores y realizar viajes normalmente. Cada vez que realiza un viaje largo (de más de `300` km), suma un punto de desgaste. Al acumular **3 viajes largos** (`> 300` km), pasa automáticamente a estado **Requiere Revisión**.

2. **Requiere Revisión:** Puede seguir cargando y viajando, pero su capacidad máxima de carga se reduce al **70%** de su capacidad nominal (si al momento de iniciar un viaje lleva más peso que ese nuevo límite, el viaje es rechazado) y su costo de traslado tiene un recargo del **15%** por ineficiencia mecánica. Si realiza **2 viajes más** en este estado (sin importar su distancia), pasa automáticamente a **Fuera de Servicio**.

3. **Fuera de Servicio:** La unidad queda inhabilitada y no puede cargar contenedores ni realizar viajes (cualquier intento es rechazado).

Toda unidad terrestre puede ser enviada a **taller de mantenimiento**, lo que restablece su estado a **Operativo**, recupera su capacidad nominal completa y reinicia su contador de desgaste en cero.

### Requerimientos de la Etapa 3

- **Ejecución de viajes:** Permitir que cualquier unidad realice un viaje por una distancia dada (en kilómetros), validando que la distancia sea mayor a `0` y que la unidad se encuentre en condiciones de circular.
- **Ciclo de desgaste y estados:** Gestion