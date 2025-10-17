# Observability Framework in Action

Este repositorio contiene un **ejemplo ejecutable** del Framework de Observabilidad, integrado en dos microservicios Spring Boot.


## Estructura del repositorio

```
observability-framework-in-action/
├─ book-store-demo/           # Servicio Spring Boot (Books + Orders). 
├─ library-demo/              # Servicio Spring Boot (Authors + Books).
├─ observability-starter/     # Librería de autoconfiguración (trazas, métricas, logs estructurados, interceptores).
└─ observability-stack/       # Docker Compose para el OTEL Collector + stack de observabilidad (Prometheus/Grafana/Loki/Tempo).
   └─ docker-compose.yml
├─ docker-compose.yml         # Docker Compose para ejecutar el ejemplo
```

### Funcionamiento

- **observability-starter**: Autoconfigura trazas (aspectos AOP), métricas de salida y logs estructurados. Empaquetado como `com.observability:observability-starter:1.0.0`.
- **observability-stack**:  Tempo (trazas), Loki (logs), Prometheus (métricas) y el OpenTelemetry Collector que recibe OTLP (`4317` gRPC / `4318` HTTP).
- **book-store-demo**: Aplicación de demostración que se compila mediante un Dockerfile, y luego exporta telemetría a `otel:4318`.
- **library-demo**: Aplicación de demostración que se compila mediante un Dockerfile, y luego exporta telemetría a `otel:4318`.

## Requisitos previos

- Docker + Docker Compose v2  
- (Opcional) JDK 17 y Maven (solo necesario si se desea ejecutar las apps fuera de Docker)


## Inicio rápido (recomendado: ejecutar todo con Docker)

> **Ejecutar desde el directorio `observability-framework-in-action`** (el que contiene `book-store-demo/`, `library-demo/`, `observability-framework/`, `observability-stack/` y `docker-compose.yml`).

### 1) Levantar todo el stack + apps con Compose (combinando archivos)

El `docker-compose.yml` de nivel superior une las apps y el stack de observabilidad en una **red compartida** para que los servicios puedan resolver por nombre `otel`, `prometheus`, `loki` y `tempo`.

Ejecutar (los dos archivos combinados mediante el comando `-f`):

```bash
docker compose -f observability-stack/docker-compose.yml -f docker-compose.yml up -d --build
```

Qué hace:

- Construye las imágenes para **book-store-demo** y **library-demo** (cada Dockerfile compila la app).
- Inicia **OpenTelemetry Collector**, **Prometheus**, **Loki**, **Tempo** y **Grafana**.
- Coloca todos los contenedores en la misma red (de modo que `http://otel:4318` funcione desde las apps).

> Si Docker solicita crear una red (p. ej., `obs-net`), se puede crear con:
>
> ```bash
> docker network create obs-net
> ```

<img src="resources/Docker compose up.png" alt=".http" width="700"/>

### 2) Verificar que los servicios estén arriba

- **Grafana**: http://localhost:3000  
- **Prometheus**: http://localhost:9090  
- **OpenTelemetry Collector**: escuchando en `4317` (gRPC) y `4318` (HTTP) dentro de la red de Docker  
- **Loki** (API): http://localhost:3100  
- **Tempo**: recibe trazas en `4317/4318` 

> El acceso por defecto a Grafana es `admin` / `admin` (o según la configuración); se debe de cambiar en el primer inicio de sesión.


<img src="resources/Docker containers.png" alt=".http" width="700"/>

### 3) Invocar las APIs de demo para generar telemetría

> Los puertos del host pueden variar. En el Compose incluido, **book-store-demo** expone `8080`. Si ambas apps mapean `8080`, ajustar una a `8081` en `docker-compose.yml` (p. ej., `8081:8080`).

Ejemplos:

```bash
# Book Store
curl http://localhost:8080/books

# Si Library app está mapeada a 8081
curl http://localhost:8081/books
curl http://localhost:8081/authors
```

Se incluye un archivo .http con solicitudes predefinidas para probar los endpoints de los microservicios y validar la generación de métricas, trazas y logs.

<img src="resources/.http.png" alt=".http" width="700"/>

Cada petición debe de producir:
- **Trazas** en Tempo 
- **Logs** en Loki (con IDs de trace/span adjuntos)  
- **Métricas** recolectadas por Prometheus 

### 4) Explorar en Grafana

- Ir a **Drilldown** → cambiar  entre **Logs** (loki), **Trazas** (Tempo) y **Métricas** (Prometheus).
   - Loki (logs):

      <img src="resources/Loki.png" alt="Loki" width="500"/>
   - Tempo (trazas):

      <img src="resources/Tempo-trace.png" alt="Loki" width="500"/>
   - Prometheus (métricas):

      <img src="resources/Prometheus.png" alt="Loki" width="500"/>




## Detener todo

```bash
docker compose -f observability-stack/docker-compose.yml -f docker-compose.yml down -v
```

## Limpiar y reconstruir imágenes

```bash
docker compose -f observability-stack/docker-compose.yml -f docker-compose.yml build --no-cache
```

