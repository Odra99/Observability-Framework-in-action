#  Observability Starter (Java / Spring Boot)

Este elemento proporciona **auto-configuración de observabilidad** para microservicios Java con Spring Boot, integrando **trazas**, **métricas** y **logs estructurados** con configuración mínima.

## ¿Qué aporta?

- **Trazas**: Aspectos (AOP) alrededor de operaciones de servicios/repositorios; interceptores HTTP cliente/servidor; propagación de contexto.
- **Métricas**: Latencias, conteos y errores para HTTP entrante/saliente; derivación de métricas a partir de trazas (spanmetrics).
- **Logs**: Estructurados con enriquecimiento de MDC (por ejemplo, `trace_id`, `span_id`), formateados para envío a Loki.
- **Configuración**: Propiedades en `application.yml` para habilitar/deshabilitar módulos y apuntar al endpoint OTLP.


## Desarrollo

- Java 17+
- Spring Boot 3.5.x
- OpenTelemetry SDK


## Uso

### 1. Instalar observability-starter

Primero, se construye la libreria y se instala en el repositorio local de Maven:

```sh
./mvnw clean install
```

### 2. Agregar observability-starter como dependencia al microservicio

En el `pom.xml` del microservicio, agregar la siguiente dependencia:

```xml
<dependency>
    <groupId>com.observability</groupId>
    <artifactId>observability-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

> **Nota:** Reemplazar la `version` con la version definida en el `pom.xml` de la libreria.

### 3. Agregar opentelemetry-spring-boot-starter al microservicio

La libreria observability-starter trabaja juntamente con la dependencia opentelemetry-spring-boot-starter, para habilitarla agregar al `pom.xml` del microservicio lo siguiente:

**En la sección `<dependencyManagement>`:**
```xml
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-instrumentation-bom</artifactId>
    <version>2.18.1</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```

**En la sección `<dependencies>` :**
```xml
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-spring-boot-starter</artifactId>
</dependency>
```

### 4. Configuración de las propiedades

El comportamiento de la libreria observability-starter y opentelemetry-spring-boot-starter se puede personalizar configurando las propiedades en el archivo de configuración de la aplicación (`application.yml` o `application.properties`). A continuación, se explican las propiedades principales:


#### Propiedades de OpenTelemetry  (`otel`)

- **otel.service.name**  
Establece el nombre lógico del servicio para las trazas,las métricas y los _logs_.
_Ejemplo:_
  ```yml
  otel:
    service:
      name: my-microservice
  ```

- **otel.exporter.otlp.endpoint**  
Especifica el _endpoint_ donde se enviarán los datos de telemetría (trazas, métricas, _logs_).
_Ejemplo:_
  ```yml
  otel:
    exporter:
      otlp:
        endpoint: http://otel:4318 # si la app corre en Docker, mismo network que el Collector
   ```
    Si la app corre **fuera de Docker**, use el endpoint correspondiente.

- **otel.instrumentation.logback-appender.experimental.capture-mdc-attributes**  
  Captura todos los atributos MDC (Mapped Diagnostic Context) para los _logs_. 
  _Ejemplo:_  
  ```yml
  otel:
    instrumentation:
      logback-appender:
        experimental:
          capture-mdc-attributes: "*"
  ```

#### Propiedades de la libreria Observability Starter (`observability`)

- **observability.service.name**  
  Establece el nombre del servicio para las funciones de observabilidad

- **observability.metrics.enabled**  
 Habilita o deshabilita la recopilación de métricas.
  _Predeterminado:_ `true`

- **observability.tracing.enabled**  
  Habilita o deshabilita las trazas distribuidas.
  _Predeterminado:_ `true`

- **observability.logging.enabled**  
Habilita o deshabilita los _logs_ estructurados.
  _Predeterminado:_ `true`

_Ejemplo:_
```yml
observability:
  service:
    name: my-microservice
  metrics:
    enabled: true
  tracing:
    enabled: true
  logging:
    enabled: true
```
La libreria observability-starter configurará automáticamente las trazas, las métricas y los _logs_ en función de la configuración.




