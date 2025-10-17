

# Observability Stack (Docker Compose)

Este stack levanta los **backends de observabilidad** y el **OpenTelemetry Collector** para recibir y visualizar telemetría.

## Servicios

- **otel**: OpenTelemetry Collector para insertar, procesar y exportar datos de telemetría.
- **prometheus**: Almacenamiento y consulta de métricas.
- **grafana**: Visualización y paneles de control.
- **grafana/loki**: Agregación de registros.
- **grafana/tempo**: Backend de trazas distribuidas.

## Uso

1. Asegurar de que Docker esté instalado y en ejecución.
2. Copiar o ajustar el archivo `.env` según sea necesario para la configuración específica del entorno.
3. Iniciar todos los servicios:

   ```sh
   docker compose up -d
   ```

4. Acceder a los servicios:
   - Grafana: [http://localhost:3000](http://localhost:3000)
   - Prometheus: [http://localhost:9090](http://localhost:9090)
   - Loki: [http://localhost:3100](http://localhost:3100)
   - Tempo: [http://localhost:3200](http://localhost:3200)

5. Verificación rápida

   - Abrir Grafana en `http://localhost:3000` (en este compose está habilitado el acceso anónimo como Admin).
   - En **Explore**, cambiar de fuente de datos entre **Loki** (logs), **Tempo** (traces) y **Prometheus** (metrics).


## Archivos de configuración

- `docker-compose.yml`: Definición de servicios.
- `otel-config.yml`: Configuración de OpenTelemetry Collector.
- `prometheus.yml`: Configuración de Prometheus.
- `grafana.yml`: Configuración de Grafana.
- `loki.yaml`: Configuración de Loki.
- `tempo.yaml`: Configuración de Tempo.
- `.env`: Variables de entorno para la retención y el _environment_.



## Notas

- Las credenciales y los puertos predeterminados están configurados para el desarrollo local.
- Los datos no se conservan tras reiniciar el contenedor, a menos que se configuren los volúmenes.
