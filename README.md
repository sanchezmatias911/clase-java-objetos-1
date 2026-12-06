# Terminal Portuaria Río de la Plata — Logística y Transporte de Cargas

## Contexto y Objetivos de la Clase

Este ejercicio está diseñado como puente entre **Programación con Objetos 1** y **Programación con Objetos 2**. El objetivo es modelar el dominio de una
terminal portuaria y empresa de transporte en Buenos Aires en lenguaje de Programacion Java, evolucionando el diseño de forma
incremental mediante refactorizaciones.

## Etapa 1: Contenedores y Cargas 

La terminal gestiona el movimiento de **contenedores** que llegan al Puerto de Buenos Aires. Todo contenedor posee un **código identificador** (ej. `"MSCU-1042"`), un **peso tara** (peso del contenedor vacío en toneladas) y un **peso de carga** (en toneladas).

Una vez fabricado o despachado un contenedor, su **código**, su **peso tara** y su **peso de carga** no pueden modificarse.

* **Reglas globales**: Por normativa portuaria (Prefectura / Puerto Buenos Aires), ningún contenedor puede superar las **30 toneladas** de peso total (`PESO_MAXIMO_PERMITIDO`), ni tener pesos negativos. Además, existe un **cargo fijo base** de `$10.000` (`TARIFA_BASE_DIARIA`) común a todos los contenedores, que sirve para costear el almacenamiento de los mismos en el puerto.

### Algoritmo de Costo Diario 

El cálculo del **costo de almacenamiento diario** sigue siempre la misma estructura general para cualquier contenedor:

$$\text{Costo Diario} = \text{Tarifa Base} + \text{Costo por Peso} + \text{Adicional Específico}$$

* El **costo por peso** es siempre `$1.500` por cada tonelada de peso total (`pesoTara + pesoCarga`).

* El **adicional específico** depende de cada subtipo de contenedor.

### 1.1: Contenedor Estándar (Dry Van)

Se utiliza para carga general seca (autopartes, textiles, granos embolsados).

* **Adicional específico:** `$0` (no tiene recargos adicionales).

### 1.2: Contenedor Refrigerado (Reefer)

Se utiliza para exportación de carne argentina, frutas del Alto Valle o productos farmacéuticos que requieren cadena de frío. Además de los datos básicos , se conoce su **temperatura objetivo** (en grados Celsius, ej. `-18.0`) y su **consumo eléctrico** (en kW/hora).

* **Adicional específico:** `$400` por cada kW/hora de consumo. Además, si la temperatura objetivo es **inferior a `0°C`**, se suma un recargo fijo de `$5.000` por mantenimiento criogénico.

### Requerimientos de la Etapa 1

* Garantizar que los atributos de los contenedores sean inmutables.
* Implementar `costoDiario()` en `Contenedor`
* Crear una excepción propia de dominio (por ejemplo, `ContenedorInvalidoException`) 
* Crear un método de fábrica para crear contenedores estándar de carga vacía (tara `2.0` tn).

### Escenario de prueba `ContenedoresTest`

* **Contenedor Estándar `"DRY-01"`:** tara `2` tn, carga `18` tn $\rightarrow$ peso total `20` tn, costo diario `$40.000`.

* **Contenedor Estándar sobrecargado:** tara `3` tn, carga `28` tn $\rightarrow$ lanza excepción.

* **Contenedor Reefer `"REF-01"` (frutas):** tara `3` tn, carga `17` tn, temperatura `4.0°C`, consumo `10` kW/h $\rightarrow$ peso total `20` tn, costo diario `$44.000` (`40.000 + 4.000`).

* **Contenedor Reefer `"REF-02"` (carne congelada):** tara `3` tn, carga `17` tn, temperatura `-18.0°C`, consumo `15` kW/h $\rightarrow$ peso total `20` tn, costo diario `$51.000` (`40.000 + 6.000 + 5.000`).

## Etapa 2: Unidades de Transporte y Validaciones

Para sacar los contenedores del puerto hacia los centros de distribución (ej. Zárate, Rosario o Mercado Central), la empresa utiliza distintas **unidades de transporte**.

Toda unidad de transporte implementa la interfaz `MedioDeTransporte`, que define las operaciones de **cargar contenedores**, calcular el **costo de traslado** a un destino.

### 2.1: Protocolo de Carga en `UnidadTerrestre`

Los camiones comparten la misma secuencia de validación al cargar un contenedor:

1. Verificar que la unidad esté habilitada para operar 

2. Verificar que no supere la **cantidad máxima de contenedores**.

3. Verificar que no supere la **capacidad máxima de peso** (en toneladas).

4. Verificar **compatibilidad de carga** (si acepta o no contenedores refrigerados).

5. Agregar el contenedor a la carga.


### 2.2: Camión con Semirremolque (Chasis y Acoplado)

* Capacidad: **hasta 2 contenedores** y **45 toneladas** máximas.

* **No** admite contenedores refrigerados (lanza excepción si se intenta cargar uno).

* **Costo de traslado:** `$1.200` por kilómetro recorrido + `$50` por cada tonelada transportada por kilómetro (`distancia * (1200 + 50 * pesoTotalCargado)`).

### 2.3: Camión Bitren Refrigerado

* Capacidad: **hasta 3 contenedores** y **60 toneladas** máximas. Admite contenedores estándar y refrigerados.

* **Costo de traslado:** `$1.800` por kilómetro recorrido + `$40` por cada tonelada transportada por kilómetro. Si lleva al menos un contenedor refrigerado, suma un cargo fijo de `$15.000` por el uso del generador durante el viaje.

### 2.4: Barcaza Fluvial (Hidrovía Paraná-Paraguay)

* Implementa `MedioDeTransporte`.

* Capacidad: sin límite de cantidad de contenedores, pero hasta **500 toneladas** máximas. Acepta cualquier tipo de contenedor.

* **Costo de traslado:** tarifa base de `$80.000` + `$300` por kilómetro + `$20` por tonelada transportada (sin multiplicar por kilómetro).
* 
### Requerimientos de la Etapa 2

- **Carga de contenedores y validaciones:** Permitir cargar contenedores en una unidad verificando que el peso acumulado no supere su capacidad máxima y que la unidad sea compatible con los requerimientos térmicos de la carga.
- **Manejo de errores de transporte:** Las fallas al intentar cargar una unidad deben reportarse mediante excepciones específicas de dominio bajo el ámbito de `TransporteException` (distinguiendo al menos el exceso de capacidad de la incompatibilidad de carga), evitando dispersar definiciones sueltas por el modelo.
- **Cálculo de costos de traslado:** Saber el costo de traslado de una unidad para una distancia dada (en kilómetros), contemplando:
  - La tarifa base por kilómetro propia de cada tipo de unidad y el adicional proporcional al peso total de los contenedores cargados.
  - Que una unidad vacía abone únicamente su tarifa base por la distancia recorrida, y que un traslado de distancia `0` tenga costo `0`.
  - El recargo operativo por refrigeración activa en las unidades habilitadas únicamente cuando trasladen al menos un contenedor que requiera frío (sin aplicarlo si solo transportan carga estándar).
  - El rechazo de distancias negativas como inválidas.

## Etapa 3: Mantenimiento y Desgaste de Unidades:

Las unidades terrestres sufren desgaste con los viajes realizados y pasan por distintos **estados operativos**:

1. **Operativo:** Es el estado inicial. Puede cargar contenedores y realizar viajes normalmente. Cada vez que realiza un viaje de más de `300 km`, suma un desgaste. Al acumular **3 viajes largos** (`> 300 km`), pasa automáticamente a estado **Requiere Revisión**.

2. **Requiere Revisión:** Puede seguir viajando, pero su capacidad máxima de carga se reduce al **70%** de su capacidad nominal (si actualmente tiene más peso que ese límite, no puede iniciar un viaje) y su costo de traslado tiene un recargo del **15%** por ineficiencia mecánica. Si realiza 2 viajes más en este estado, pasa a **Fuera de Servicio**.

3. **Fuera de Servicio:** La unidad no puede cargar contenedores ni realizar viajes (cualquier intento lanza una excepción).

Toda unidad puede ser enviada a **taller de mantenimiento**, lo que restablece su estado a **Operativo** y reinicia su contador de desgaste en cero.

### Requerimientos de la etapa 3

> **Restricción:** No está permitido modelar los estados utilizando enumerativos ni variables booleanas. Debe resolverse mediante composición y delegación polimórfica .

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
