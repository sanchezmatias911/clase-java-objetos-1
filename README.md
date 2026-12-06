# Terminal Portuaria Río de la Plata — Logística y Transporte de Cargas

## Contexto y Objetivos de la Clase
Este ejercicio está diseñado como puente entre **Programación con Objetos 1** y **Programación con Objetos 2**. El objetivo es modelar el dominio de una terminal portuaria y empresa de transporte en Buenos Aires aplicando **TDD (Test-Driven Development)** con tests jerárquicos (`@Nested` en JUnit 5), evolucionando el diseño de forma incremental mediante refactorizaciones.

A lo largo de las etapas se trabajarán los siguientes conceptos de Java y diseño orientado a objetos:
- **Herencia y Clases Abstractas:** Compartir estructura y comportamiento base evitando código duplicado.
- **Interfaces:** Definir contratos polimórficos entre entidades de distinta jerarquía.
- **Polimorfismo vs. Estados (Patrón State):** Modelar cambios de estado sin recurrir a *flags* booleanos ni condicionales rígidos.
- **Excepciones de Dominio:** Validar invariantes y precondiciones antes de ejecutar operaciones.
- **Streams y Lambdas:** Consultas declarativas sobre colecciones (`filter`, `map`, `anyMatch`, `max`, `sum`).
- **Pattern Matching (`switch` / `sealed`):** Inspección segura de tipos en reportes operativos sin `instanceof` + casteos manuales.

---

## Etapa 1: Contenedores y Cargas (Herencia y Clases Abstractas)

La terminal gestiona el movimiento de **contenedores** que llegan al Puerto de Buenos Aires. Todo contenedor posee un **código identificador** (ej. `"MSCU-1042"`), un **peso tara** (peso del contenedor vacío en toneladas) y un **peso de carga** (en toneladas).

El **peso total** de cualquier contenedor se calcula siempre como `pesoTara + pesoCarga`. Sin embargo, el **costo de almacenamiento diario** en la terminal depende del tipo de contenedor:

### 1.1: Contenedor Estándar (Dry Van)
Se utiliza para carga general seca (autopartes, textiles, granos embolsados).
- **Costo diario:** tiene un valor base de `$10.000` más `$1.500` por cada tonelada de peso total.
- **Validación:** al crearlo, ni el peso tara ni el peso de carga pueden ser negativos, y el peso total no puede superar las **30 toneladas** (límite estructural). Si no cumple, debe lanzar una excepción de dominio.

### 1.2: Contenedor Refrigerado (Reefer)
Se utiliza para exportación de carne argentina, frutas del Alto Valle o productos farmacéuticos que requieren cadena de frío. Además de los datos básicos, se conoce su **temperatura objetivo** (en grados Celsius, ej. `-18.0`) y su **consumo eléctrico** (en kW/hora).
- **Costo diario:** tiene el mismo costo base que un contenedor estándar (`10.000 + 1.500 * pesoTotal`), más un recargo energético de `$400` por cada kW/hora de consumo. Además, si la temperatura objetivo es **inferior a `0°C`**, se suma un adicional fijo de `$5.000` por mantenimiento criogénico.

### Requerimientos de la Etapa 1
- Calcular el peso total y el costo de almacenamiento diario de cada tipo de contenedor.
- Validar las restricciones de peso al instanciar un contenedor.

### Escenario de prueba sugerido (`ContenedoresTest` con `@Nested`)
- **Contenedor Estándar `"DRY-01"`:** tara `2` tn, carga `18` tn $\rightarrow$ peso total `20` tn, costo diario `$40.000`.
- **Contenedor Estándar sobrecargado:** tara `3` tn, carga `28` tn $\rightarrow$ lanza excepción.
- **Contenedor Reefer `"REF-01"` (frutas):** tara `3` tn, carga `17` tn, temperatura `4.0°C`, consumo `10` kW/h $\rightarrow$ peso total `20` tn, costo diario `$44.000` (`40.000 + 4.000`).
- **Contenedor Reefer `"REF-02"` (carne congelada):** tara `3` tn, carga `17` tn, temperatura `-18.0°C`, consumo `15` kW/h $\rightarrow$ peso total `20` tn, costo diario `$51.000` (`40.000 + 6.000 + 5.000`).

---

## Etapa 2: Unidades de Transporte y Validaciones (Interfaces y Excepciones)

Para sacar los contenedores del puerto hacia los centros de distribución (ej. Zárate, Rosario o Mercado Central), la empresa utiliza distintas **unidades de transporte**.

Toda unidad de transporte implementa la capacidad de **cargar contenedores** y calcular el **costo de traslado** a un destino ubicado a cierta **distancia en kilómetros**.

### 2.1: Camión con Semirremolque (Chasis y Acoplado)
- Puede transportar **hasta 2 contenedores** en simultáneo, siempre y cuando la **suma de los pesos totales** de los contenedores cargados no supere su **capacidad máxima de carga** (ej. `45` toneladas).
- **Restricción de refrigeración:** un camión estándar **no** posee generador autónomo; por lo tanto, **no puede transportar contenedores refrigerados** (debe rechazarlos lanzando una excepción).
- **Costo de traslado:** `$1.200` por kilómetro recorrido + `$50` por cada tonelada transportada por kilómetro (`distancia * (1200 + 50 * pesoTotalCargado)`).

### 2.2: Camión Bitren Refrigerado
Unidades habilitadas para corredores viales específicos con grupo electrógeno propio.
- Puede transportar **hasta 3 contenedores** (tanto estándar como refrigerados), con una capacidad máxima de **60 toneladas**.
- **Costo de traslado:** `$1.800` por kilómetro recorrido + `$40` por cada tonelada transportada por kilómetro. Si lleva al menos un contenedor refrigerado, suma un cargo fijo de `$15.000` por el uso del generador durante el viaje.

### 2.3: Barcaza Fluvial (Hidrovía Paraná-Paraguay)
Para envíos hacia terminales portuarias de Rosario o Santa Fe.
- No tiene límite de cantidad de contenedores, solo límite de peso total (ej. **500 toneladas**). Acepta cualquier tipo de contenedor.
- **Costo de traslado:** tarifa base de `$80.000` + `$300` por kilómetro + `$20` por tonelada transportada (sin multiplicar por kilómetro).

### Requerimientos de la Etapa 2
- Cargar un contenedor en una unidad de transporte (validando cantidad máxima, peso máximo y compatibilidad de refrigeración).
- Calcular el peso actual cargado y el costo de traslado para una distancia dada.
- Saber si una unidad de transporte **puede llevar** un contenedor determinado (útil para consultas previas sin lanzar excepción).

> **Nota de diseño:** Para evitar el uso de `instanceof` al verificar si un contenedor requiere refrigeración, cada contenedor debe saber responder polimórficamente si requiere conexión eléctrica (`requiereRefrigeracion()`).

---

## Etapa 3: Mantenimiento y Desgaste de Unidades (Patrón State)

Las unidades de transporte (particularmente los camiones) sufren desgaste con los viajes realizados y pasan por distintos **estados operativos**:

1. **Operativo:** Es el estado inicial. Puede cargar contenedores y realizar viajes normalmente. Cada vez que realiza un viaje de más de `300 km`, suma un desgaste. Al acumular **3 viajes largos** (`> 300 km`), pasa automáticamente a estado **Requiere Revisión**.
2. **Requiere Revisión:** Puede seguir viajando, pero su capacidad máxima de carga se reduce al **70%** de su capacidad nominal (si actualmente tiene más peso que ese límite, no puede iniciar un viaje) y su costo de traslado tiene un recargo del **15%** por ineficiencia mecánica. Si realiza 2 viajes más en este estado, pasa a **Fuera de Servicio**.
3. **Fuera de Servicio:** La unidad no puede cargar contenedores ni realizar viajes (cualquier intento lanza una excepción).

Toda unidad puede ser enviada a **taller de mantenimiento**, lo que restablece su estado a **Operativo** y reinicia su contador de desgaste en cero.

> **Restricción:** No está permitido modelar los estados utilizando enumerados con `switch` de comportamiento ni variables booleanas. Debe resolverse mediante composición y delegación polimórfica (**Patrón State**).

---

## Etapa 4: Centro de Despacho de la Terminal (Streams y Pattern Matching)

El **Centro de Despacho** administra la flota de unidades de transporte de la empresa y el registro de viajes realizados.

### Requerimientos de la Etapa 4 (Consultas con Streams)
1. **Unidades disponibles para un contenedor:** Dada una lista de unidades en playa y un contenedor, obtener todas las unidades que actualmente están en condiciones de cargarlo.
2. **Unidad más económica para un envío:** Dado un contenedor y una distancia en kilómetros, encontrar la unidad disponible que ofrezca el **menor costo de traslado** (lanzar una excepción si ninguna unidad puede realizar el traslado).
3. **Peso total en tránsito:** Calcular el peso total de todos los contenedores actualmente cargados en toda la flota.
4. **¿Hay alerta de flota?:** Determinar si **más de la mitad** de las unidades de la flota se encuentran en estado `Requiere Revisión` o `Fuera de Servicio`.

### Requerimientos de Aduana y Facturación (Pattern Matching moderno en Java)
Para emitir el **Manifiesto de Carga de Aduana (AFIP / DGA)**, el sistema debe generar una línea de resumen formateada según el tipo concreto de contenedor (`sealed interface` o `sealed class` `Contenedor` + `switch` con *Pattern Matching*):
- Si es `ContenedorEstandar`: `"ESTANDAR [<codigo>] - Peso: <pesoTotal> tn - Seguro carga seca"`
- Si es `ContenedorReefer`: `"REEFER [<codigo>] - Temp: <temperatura>°C - Consumo: <consumo> kW/h - Precinto Senasa"`

*(Este punto permite discutir en clase cuándo conviene el polimorfismo clásico dentro del modelo de dominio y cuándo resulta útil el Pattern Matching con jerarquías selladas para capas de presentación, exportación o serialización externa).*

---

## Guía Sugerida para el Desarrollo en Clase (TDD)

1. **Iteración 1 (40 min):** Crear `ContenedoresTest` con `@Nested` para `ContenedorEstandar` y `ContenedorReefer`. Implementar la clase abstracta `Contenedor` y sus subclases.
2. **Iteración 2 (45 min):** Crear `TransporteTest` con `@Nested` por cada tipo de transporte (`CamionStandardTest`, `BitrenTest`, `BarcazaTest`). Introducir la interfaz `MedioDeTransporte` y extraer lógica común de validación de peso.
3. **Iteración 3 (45 min):** Agregar `@Nested class EstadosOperativosTest` dentro de `TransporteTest`. Refactorizar los camiones para delegar su comportamiento operativo a una jerarquía `EstadoOperativo` (Patrón State).
4. **Iteración 4 (30 min):** Crear `CentroDeDespachoTest`. Implementar las consultas de flota con la API de `Stream` (`filter`, `min`, `mapToDouble`, `count`) y el generador de manifiesto de aduana usando `switch` con Pattern Matching (`Java 21+`).