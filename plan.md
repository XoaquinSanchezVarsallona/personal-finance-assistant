# Investment Intelligence Platform

## Plan de producto arquitectura y desarrollo

Fecha de investigación: 17 de noviembre de 2026. Estado: propuesta para evaluar; no constituye una decisión del usuario ni una implementación. Continúa la idea documentada el 16 de noviembre. No se han creado servicios, cuentas, repositorios ni tareas, ni conectado brokers.

**Recomendación principal:** construir una plataforma de cartera y análisis diario con cálculos verificables, preparada para incorporar investigación financiera e IA después. Empezar con un monolito modular Kotlin, PostgreSQL y una interfaz React sencilla. La dificultad principal será la integridad de los datos financieros, las convenciones de valoración y los permisos de uso de las fuentes.

La propuesta se apoya en cuatro decisiones: operaciones como fuente de verdad; cotizaciones con procedencia y vigencia; cálculos deterministas separados de explicaciones; crecimiento por fases demostrables. Una demo pública debería utilizar una cartera y datos sintéticos cuando la licencia no permita mostrar datos reales.

## A Product Discovery

### Supuestos de trabajo

- Un usuario inicial, con posibilidad posterior de múltiples carteras. Hasta 50 instrumentos seguidos, 10.000 movimientos y diez años de precios diarios como hipótesis de dimensionamiento, no límites del producto.
- Mercado argentino y estadounidense; monedas ARS y USD. Actualización diaria inicialmente. No hay un caso validado que justifique precios tick a tick.
- Importación manual o CSV propio; no se presupone que Cocos ofrezca una API oficial disponible para este uso.
- Uso personal, sin trading automático, asesoramiento comercial ni conexión a cuentas de inversión en esta etapa.
- Presupuesto aún no definido: objetivo de diseño local sin gasto recurrente y despliegue demostrativo de bajo consumo. Cualquier cifra cloud es una estimación presupuestaria, no una tarifa contratada.
- Las tecnologías se eligen para practicar backend, ingeniería de datos y Azure. La IA tiene menor prioridad que una cartera reconciliable.

### Problema y propuesta de valor

La información de inversiones está fragmentada entre operaciones, cotizaciones, monedas, informes y noticias. Un panel puede mostrar un aumento de patrimonio sin explicar si proviene de un aporte, del mercado o del tipo de cambio. El usuario necesita una visión confiable y explicaciones que le permitan aprender sin revisar el mercado continuamente.

**Propuesta de valor:** responder cuánto tengo, cómo cambió, por qué cambió y qué merece revisión, con evidencia y supuestos visibles. Las oportunidades serán candidatos a investigar según criterios declarados; no promesas de rentabilidad ni señales infalibles de compra o venta.

### Objetivos y usuarios

| Usuario | Necesidad | Validación del valor |
| --- | --- | --- |
| Vos como inversor personal | Consolidar y entender inversiones en ARS y USD | Reconciliar cantidades y caja contra movimientos de prueba |
| Vos como estudiante de finanzas | Entender indicadores y riesgos | Poder reconstruir un cálculo y reconocer sus limitaciones |
| Vos como desarrollador | Practicar producto, backend, datos y cloud | Demostrar una operación completa, reproducible y observable |
| Futuro usuario particular | Usar la herramienta con su propia cartera | Requiere descubrimiento adicional, aislamiento y licencias nuevas |

### Casos de uso centrales

1. Importo movimientos, reviso errores antes de confirmarlos y obtengo tenencias y caja.
2. Selecciono una fecha y veo valor, aportes y resultados con precios y conversiones identificados.
3. Consulto cuánto de mi exposición depende de una empresa, moneda, emisor o sector.
4. Configuro un umbral y recibo un aviso explicado sin repeticiones innecesarias.
5. Investigo una compañía y consulto sus indicadores con período, fuente y fórmula.
6. Leo un resumen que relaciona eventos con mis posiciones y distingue hechos de interpretaciones.

### Requisitos funcionales

| ID | Requisito | Categoría |
| --- | --- | --- |
| RF1 | Catálogo de instrumentos y cotizaciones por mercado, moneda y plazo | Esencial |
| RF2 | Compras, ventas, aportes, retiros, dividendos, gastos y conversiones | Esencial |
| RF3 | CSV con vista previa, validación, deduplicación y confirmación transaccional | Esencial |
| RF4 | Caja, posiciones, costo y resultado realizado y no realizado | Esencial |
| RF5 | Precios manuales o importados y luego ingesta automática con fecha y fuente | Esencial |
| RF6 | Evolución, asignación y separación entre flujo externo y rendimiento | Esencial |
| RF7 | Exportación de movimientos, datos y resultados reproducibles | Esencial |
| RF8 | TWR, XIRR y comparación con benchmark compatible | Secundaria, después del resultado monetario |
| RF9 | Watchlist, reglas y resumen de alertas | Secundaria |
| RF10 | Fundamentales, hechos relevantes y calendario financiero | Secundaria |
| RF11 | Análisis de bonos, vencimientos, cupones y amortizaciones | Avanzada |
| RF12 | Resúmenes y chat con evidencia | Avanzada |
| RF13 | Escenarios y análisis de solapamiento de ETFs | Avanzada |

### Requisitos no funcionales propuestos

Son objetivos de aceptación del proyecto, no SLA comerciales.

| Dimensión | Objetivo verificable |
| --- | --- |
| Exactitud | Decimal en dinero y cantidades; ninguna diferencia superior al redondeo definido en casos de referencia |
| Trazabilidad | Cada precio, conversión y fundamental identifica origen y fecha; cada valoración identifica versión del cálculo |
| Reproducibilidad | Recalcular un período con iguales entradas y política produce igual resultado |
| Integridad | Un archivo repetido no duplica movimientos; un lote inválido no se confirma parcialmente |
| Disponibilidad de datos | Dato faltante o vencido se informa; no se reemplaza silenciosamente por cero |
| Rendimiento | Objetivo inicial p95 menor a 2 segundos para el panel con el conjunto de prueba, medido en caliente y en entorno declarado |
| Recuperación | Objetivo inicial RPO de 24 h y RTO de 4 h; validarlos con una restauración real antes de dar por cumplida la fase cloud |
| Seguridad | Autenticación antes de exponer cartera en Internet; controles por propietario y ausencia de secretos en código y logs |
| Portabilidad | Mismo dominio ejecutable en local y Azure; SQL y formatos de exportación documentados |
| Costos | Cuotas por proveedor, límites de trabajos, retención y control del gasto de IA |

### Capacidades diferenciadoras

Priorizar un indicador de calidad de valoración: porcentaje del patrimonio con precio vigente, con precio vencido o sin valoración. Acompañarlo de un desglose del resultado por mercado, flujos, ingresos y conversión monetaria, aclarando el método de atribución.

Un diario de hipótesis puede registrar qué esperabas de una inversión, horizonte y evidencia que invalidaría tu tesis. Más adelante, un análisis de concentración por emisor y de solapamiento de ETFs puede revelar riesgos ocultos. No asumir que los holdings actuales de un ETF representan su composición histórica.

### Ideas que conviene excluir

- Prometer predecir crisis o determinar siempre cuándo comprar y vender.
- Trading automático, almacenamiento de credenciales de broker o ejecución de órdenes.
- Un score universal de empresas que oculte supuestos o compare sectores incompatibles.
- Scraping de endpoints privados como dependencia central del producto.
- Kubernetes, Kafka, una base por módulo, un data lake empresarial o una red de agentes al comenzar.
- Calcular impuestos argentinos automáticamente sin alcance fiscal, período y reglas validadas; inicialmente solo registrar retenciones y gastos efectivos.

## B Módulos

Los módulos son límites de código y responsabilidad. No implican servicios ni bases independientes. Complejidad: baja, media o alta respecto de un desarrollador individual.

| Módulo | Objetivo y funcionalidades | Datos necesarios | Dependencias | Complejidad | Prioridad | Valor educativo |
| --- | --- | --- | --- | --- | --- | --- |
| Catálogo | Identidad, cotizaciones, subyacentes, ratios y convenciones | ISIN cuando exista, mercado, moneda, plazo, unidad de cotización | Ninguna | Media | P0 | Modelado de dominio y datos maestros |
| Libro de movimientos | Operaciones, caja, lotes, importación, correcciones | Movimientos, gastos, identificadores externos | Catálogo | Alta | P0 | Transacciones, invariantes, auditoría |
| Datos de mercado | Adaptadores, precios, FX, histórico y controles | Respuestas, timestamps, cuota y licencia | Catálogo | Alta | P0 manual; P1 automático | ETL, idempotencia, contratos externos |
| Valoración | Posiciones, costo, resultado, series y rendimiento | Movimientos, precios, FX y eventos | Libro y datos | Alta | P0 básico; P1 tasas | Algoritmos, precisión y pruebas |
| Panel y aprendizaje | Tablas, gráficos, glosario contextual | Resultados de valoración y calidad | API y valoración | Media | P0 mínimo | Diseño de API y visualización |
| Seguridad | Identidad, autorización, exportación y auditoría | Identidad y propietario | Transversal | Media | P0 antes de Internet | OIDC, amenazas y permisos |
| Alertas | Reglas, evaluación, estados y notificaciones | Series válidas, reglas y preferencias | Valoración y trabajos | Media | P1 | Procesamiento asíncrono y entrega |
| Investigación | Fundamentales, eventos, noticias y comparables | Estados, períodos, URLs, fecha de publicación | Catálogo e ingesta | Alta | P2 | Normalización semántica y temporal |
| Renta fija | Flujos contractuales, intereses y escenarios | Prospectos, nominal, cupones, amortizaciones, moneda | Catálogo y valoración | Alta | P2 | Modelado financiero específico |
| IA explicativa | Resúmenes y consulta con evidencia | Métricas calculadas y documentos autorizados | Investigación y seguridad | Alta | P2 | Evaluación de LLM y herramientas |
| Operación | Despliegue, métricas, backups y reprocesos | Logs, ejecuciones y configuración | Transversal | Media | Desde P0; Azure P1 | CI/CD, IaC y observabilidad |

P0 significa necesario para la primera experiencia completa; P1, siguiente incremento; P2, alcance futuro. Las fases concretas están en G.

## C Arquitectura

### Arquitectura recomendada

Un monolito modular con dos formas de ejecución: API HTTP y trabajos finitos. Ambos importan el mismo dominio y casos de uso. El frontend y PostgreSQL son componentes separados; esto no convierte al backend en microservicios.

```mermaid
flowchart TD
    U["Usuario"] --> W["Frontend React"]
    W --> A["API FastAPI"]
    I["Proveedor de identidad"] --> A
    A --> D["Dominio y motor analítico"]
    J["Trabajos programados"] --> D
    X["Fuentes externas"] --> J
    D --> P[("PostgreSQL")]
    J --> B[("Archivos y datos de origen")]
    J --> N["Bandeja y notificaciones"]
    A --> L["IA opcional con herramientas"]
    L --> D
    A --> O["Logs métricas y trazas"]
    J --> O
```

Los archivos de origen solo se conservan si la licencia lo permite. La IA se incorpora después; no participa en la escritura de movimientos ni en cálculos financieros.

### Comunicación y flujos

1. **Interacción:** navegador a API por HTTPS/JSON. La API valida permisos y entradas, invoca el dominio y devuelve resultados persistidos. El panel no consulta directamente al proveedor financiero.
2. **Importación:** archivo a vista previa, normalización, validación, confirmación en una transacción y actualización de posiciones. Para archivos grandes, crear un trabajo y consultar su estado; no bloquear una petición indefinidamente.
3. **Ingesta:** trabajo programado consulta fuentes con timeout y cuotas, valida respuesta, guarda evidencia permitida y publica datos normalizados. Un registro de ejecución conserva estado, errores y período cubierto.
4. **Valoración:** se recalculan las carteras y fechas afectadas. Las posiciones y snapshots son proyecciones reconstruibles; el libro de movimientos es la fuente de verdad.
5. **Alertas:** el trabajo evalúa reglas sobre datos válidos. Registra aviso y entrega pendiente en la misma transacción; otro paso entrega y registra intentos.
6. **IA posterior:** recibe una consulta, solicita datos a herramientas de lectura restringidas y redacta una respuesta con evidencia. Nunca calcula el saldo por su cuenta ni recibe SQL arbitrario.

En local usar un comando de trabajo llamado por cron. En Azure usar Container Apps Jobs programados; los cron se evalúan en UTC, por lo que el trabajo debe verificar calendario de mercado, feriados y horario de verano de EE. UU. El horario de cierre no debe codificarse como una hora UTC constante durante todo el año. [Documentación de Jobs](https://learn.microsoft.com/en-us/azure/container-apps/jobs).

No ejecutar el scheduler dentro de cada réplica web: provocaría ejecuciones repetidas al escalar. Utilizar bloqueo por trabajo y período, reintentos con backoff y jitter, y operaciones idempotentes. Fallas permanentes quedan para revisión; no se reintentan sin límite.

### Monolito modular frente a alternativas

| Alternativa | Ventaja | Costo o limitación | Decisión |
| --- | --- | --- | --- |
| Monolito modular | Transacciones simples, menor operación y cambios de dominio rápidos | Exige disciplina entre módulos | Recomendado |
| API más trabajos del mismo proyecto | Aísla cargas largas y permite escalado distinto | Hay que coordinar ejecuciones y DB | Recomendado como evolución inmediata |
| Microservicios | Despliegue y escalado autónomo por servicio | Consistencia distribuida, contratos, red, más fallos y despliegues | Solo ante necesidades medidas |
| Funciones por cada acción | Buen encaje para tareas pequeñas y aisladas | Fragmentación y pruebas locales más complejas | Alternativa para alguna tarea, no diseño inicial completo |

Extraer un servicio solo si hay un problema concreto: ingesta intradiaria que compromete la API, aislamiento de seguridad, requisitos de disponibilidad independientes o un equipo autónomo. Compartir una DB entre muchos supuestos microservicios suele añadir red sin lograr independencia real.

## D Stack y operación

| Componente | Tecnología recomendada | Alternativas | Justificación | Dificultad |
| --- | --- | --- | --- | --- |
| Backend | Python y FastAPI | Django, Kotlin con Spring Boot, ASP.NET Core | Un lenguaje para dominio, ingesta y análisis; API tipada y contratos explícitos | Media |
| Contratos | Pydantic y OpenAPI | Validación manual | Validar límites de API y de proveedores | Baja a media |
| Persistencia | PostgreSQL, SQLAlchemy y Alembic | SQL directo, Django ORM | Transacciones, restricciones, migraciones y consultas analíticas | Media |
| Dinero | Decimal y NUMERIC | Enteros en unidades mínimas | Soportan fracciones y precisiones de instrumentos distintos | Media |
| Analítica | SQL y funciones Python; pandas en procesos por lotes | Polars, DuckDB | Evitar mover datos al DataFrame cuando SQL alcanza | Media |
| Series temporales | Tablas PostgreSQL con índices por instrumento y fecha | TimescaleDB | Volumen diario pequeño; no hace falta otra base | Media |
| Archivos | CSV y JSON; Parquet al necesitar análisis por lotes | Solo DB | Datos de origen y exportación; Parquet cuando resuelva una consulta real | Baja a media |
| Frontend | React, TypeScript, Vite y una biblioteca de gráficos | Next.js, Streamlit | Aplicación privada sin necesidad inicial de SSR; separar frontend y API | Media |
| Trabajos | Comando Python y cron; luego Container Apps Jobs | Azure Functions Timer, scheduler dedicado | Mismo código que backend y ejecución finita | Media |
| Entrega asíncrona | Tabla de trabajos y outbox en PostgreSQL | Azure Queue Storage, Service Bus, Celery | Evitar broker hasta tener carga o integración que lo justifique | Media |
| Identidad | OIDC con proveedor administrado; evaluar Entra ID para acceso propio | Otro proveedor OIDC, Django Auth | No crear un servidor de identidad ni criptografía propia | Media |
| Contenedores | Docker y Compose | Entorno local sin contenedores | Desarrollo y demo reproducibles | Media |
| Cloud | Azure Container Apps y Jobs | App Service, Functions, VM pequeña | Contenedores y escala a cero según carga | Media |
| Base cloud | Azure Database for PostgreSQL Flexible Server | PostgreSQL administrado externo; VM | Menor administración; evaluar costo fijo antes de contratar | Media |
| Archivos cloud | Azure Blob Storage | Disco local en desarrollo | Almacenamiento durable y políticas de retención | Baja a media |
| Infraestructura | Terraform con proveedor AzureRM | Bicep, configuración manual | Práctica de IaC transferible; estado y recursos revisables | Media |
| CI/CD | GitHub Actions con OIDC a Azure | Azure DevOps | Pipeline visible y credenciales temporales | Media |
| Observabilidad | Logs JSON y OpenTelemetry; Azure Monitor al desplegar | Stack Prometheus/Grafana propio | Correlación sin operar otro conjunto de servidores | Media |
| Pruebas | pytest, PostgreSQL real de prueba y Playwright para un flujo principal | unittest, pruebas manuales | Validar invariantes financieras y experiencia completa | Media |
| IA futura | Una API de modelo mediante Microsoft Foundry, antes Azure AI Foundry, con abstracción mínima | API directa de otro proveedor; modelo local | Encaje con Azure y herramientas de lectura; modelo elegido tras evaluación | Media a alta |

**Python frente a Kotlin:** Kotlin/Spring sería una elección válida si el objetivo principal fuera profundizar backend JVM. Para este proyecto recomiendo Python porque conecta API, ingesta, finanzas e IA sin crear un segundo servicio solo por el lenguaje. Evitar FastAPI más Spring en paralelo durante el MVP. Django sería preferible si administración y CRUD pesaran más que el objetivo de construir una API y pipelines explícitos.

La documentación actual denomina Microsoft Foundry a la plataforma antes llamada Azure AI Foundry. [Referencia de nombres](https://learn.microsoft.com/en-us/azure/foundry/how-to/navigate-from-classic).

PostgreSQL alcanza para este volumen: 50 instrumentos × 252 sesiones × 10 años son aproximadamente 126.000 filas diarias, antes de revisiones y fuentes adicionales. Es una estimación de dimensionamiento. Incorporar particiones o TimescaleDB solo tras medir consultas y volumen; PostgreSQL documenta que las ventajas de particionar dependen del tamaño y patrón de acceso. [Particionamiento](https://www.postgresql.org/docs/current/ddl-partitioning.html).

### Despliegue y costo

| Escenario | Alcance | Presupuesto de diseño |
| --- | --- | --- |
| Desarrollo local | Docker, PostgreSQL, datos sintéticos o autorizados | USD 0 de servicios recurrentes, excluyendo equipo e Internet |
| Demo intermitente | API que escala a cero, jobs, almacenamiento pequeño y DB económica | Reservar orientativamente USD 10–30/mes; no es una cotización ni garantiza caber en ese monto |
| Azure con DB administrada continua | Entorno pequeño sin alta disponibilidad | Reservar orientativamente USD 30–80/mes; confirmar región, SKU, discos, backups y logs en calculadora |
| Proveedor de datos o IA | Plan opcional | Presupuesto separado y límite explícito; puede superar el costo de infraestructura |

Container Apps publica una franquicia mensual de 180.000 vCPU-segundos, 360.000 GiB-segundos y dos millones de solicitudes para consumo. Eso no vuelve gratuito el sistema completo: DB, almacenamiento, registro, logs y red son partidas aparte. [Precios](https://azure.microsoft.com/en-gb/pricing/details/container-apps/).

La oferta de cuenta gratuita de Azure publica PostgreSQL durante 12 meses para cuentas elegibles con límites concretos; no es un beneficio perpetuo ni aplicable automáticamente a una cuenta existente. Un servidor detenido puede seguir facturando almacenamiento, y la documentación indica reinicio tras siete días. [Oferta](https://azure.microsoft.com/en-us/pricing/purchase-options/azure-account) · [Precios PostgreSQL](https://azure.microsoft.com/en-us/pricing/details/postgresql/flexible-server/) · [Servicio](https://learn.microsoft.com/en-us/azure/postgresql/flexible-server/service-overview).

Configurar presupuesto y avisos, pero recordar que un aviso de presupuesto no es un corte automático. Limitar réplicas, duración y concurrencia de trabajos, consumo de IA y retención de logs. Cotizar antes del despliegue; si la DB administrada excede el presupuesto, mantener desarrollo local y desplegar demos acotadas. No poner la DB en almacenamiento efímero de Container Apps.

Terraform debería gestionar recursos del entorno, identidad, permisos, almacenamiento y configuración de jobs. Estado remoto protegido y con acceso restringido; puede contener datos sensibles. Separar la identidad que aprovisiona infraestructura de la identidad de ejecución. En CI: validación, pruebas, build, análisis de imagen, plan de infraestructura y despliegue con migraciones compatibles. OIDC permite autenticar GitHub Actions contra Azure sin una contraseña permanente del service principal. [Guía oficial](https://learn.microsoft.com/en-us/azure/developer/github/connect-from-azure-openid-connect).

### Seguridad y observabilidad desde el inicio

- En local, escuchar solo en localhost hasta incorporar autenticación. En Internet, validar emisor, audiencia, expiración y firma; autorizar todas las lecturas y escrituras por propietario.
- Una sesión web con cookie HttpOnly, Secure y protección CSRF es una alternativa razonable al almacenamiento persistente de tokens en el navegador. Elegir un flujo OIDC completo y probado.
- Mantener claves de datos y modelos en backend; usar identidad administrada para servicios Azure compatibles. Rol de DB de ejecución distinto al de migraciones.
- Validar tamaño, formato y contenido de CSV; limitar cargas y prevenir fórmulas peligrosas al exportar hojas de cálculo.
- No registrar tenencias completas, documentos personales, tokens o payloads sensibles en logs.
- Métricas principales: antigüedad de precios por mercado, cobertura de valoración, fallos de ingesta, duración de jobs, consumo de cuota, duplicados, latencia de API y entrega de avisos.
- Correlacionar petición, trabajo, proveedor y cálculo con identificadores. Un job que falla y deja el último dato visible debe mostrar degradación, no aparentar normalidad.

## E Fuentes y modelo financiero

### Comparación de fuentes

Información consultada el 17/11/2026 en fuentes oficiales. No se ejecutaron consultas autenticadas ni se comprobaron símbolos con claves. Precio publicado no equivale a acceso habilitado ni a derecho de redistribuir. Los precios en USD corresponden a lo publicado; no incluyen impuestos salvo indicación del proveedor.

| Fuente | Cobertura y frecuencia | Gratis y precio publicado | Restricciones y decisión |
| --- | --- | --- | --- |
| Twelve Data | Acciones y ETFs de EE. UU., FX e históricos; Basic anuncia datos estadounidenses en tiempo real | Basic: 8 créditos/minuto, 800/día; Grow desde USD 29/mes con facturación mensual; WS de Basic es trial | Créditos dependen del endpoint; revisar permisos de display, retención y uso. Candidato para prueba técnica; no asumir cobertura argentina |
| Alpha Vantage | Series, fundamentales, FX y noticias según endpoint | 25 solicitudes/día estándar gratis; premium para funciones y frecuencias adicionales, tarifa por confirmar | Quote estándar EOD; tiempo real y retrasado 15 min requieren premium y habilitación. Bueno para pocos activos diarios |
| Market Data | Precios e históricos, principalmente instrumentos estadounidenses | Free Forever: 100 solicitudes/día y un año de histórico | Gratis/trial con retraso de al menos 24 h; fundamentales premium. Alternativa de prueba, no tiempo real gratuito |
| BYMA directo | Renta variable/fija; EOD, demora 20 min y snapshot | Página muestra EOD de USD 0, 30 o 50/mes y otras tarifas por categoría | FAQ limita APIs a personas jurídicas. No presupuestar la tarifa gratuita como disponible para vos; cotizar elegibilidad, uso y backfill |
| IOL API | Mercado argentino, cotizaciones y series históricas | Tarifa publica bonificación hasta 25.000 llamadas/mes; luego ARS 500 + IVA según sus condiciones | Cuenta y habilitación previa. Candidato posterior sujeto a autorización; confirmar CEDEAR/ON concretos, demora y licencia |
| PPI API | Búsqueda de instrumentos, valores históricos y cotizaciones en tiempo real | FAQ oficial indica API sin costo para clientes | Requiere activación; validar cobertura exacta, cuotas y permisos. Sandbox disponible; no garantiza un feed completo para cualquier uso |
| Primary/A3 | APIs REST/WS, datos históricos y real time según producto | reMarkets permite registro gratuito para simulación | Datos de simulación no equivalen a precios de mercado utilizables; producción y cobertura requieren condiciones específicas |
| BCRA | Tipos de cambio publicados e indicadores monetarios | APIs públicas; cambiarias sin autenticación documentada y con controles de tráfico | No representa una cotización MEP/CCL ejecutable. Usar fuente y tipo de cambio explícitos |
| SEC EDGAR | Presentaciones y hechos XBRL de emisores que reportan a SEC | Sin API key; límite general de acceso de 10 solicitudes/s | Datos publicados, no precios. Backend con identificación y caché; no todos los conceptos son homogéneos |
| Comafi | Programas de CEDEARs y listado de ETFs | Consulta de listados publicados | Fuente documental de catálogo; validar ratio y vigencia en documentación del programa. No es un feed de cotizaciones |

Fuentes: [Twelve Data precios](https://twelvedata.com/pricing), [términos](https://twelvedata.com/terms), [usos](https://support.twelvedata.com/en/articles/5332349-commercial-and-personal-usage); [Alpha Vantage límites](https://www.alphavantage.co/support/api-key/), [documentación](https://www.alphavantage.co/documentation/), [premium](https://www.alphavantage.co/premium/); [Market Data gratis](https://www.marketdata.app/docs/account/free-accounts/); [BYMA catálogo tarifas y FAQ](https://www.byma.com.ar/productos/productos-de-datos/market-data/apis); [IOL API](https://www.invertironline.com/api), [tarifas](https://www.invertironline.com/tarifas); [PPI FAQ](https://portfoliopersonalsupport.zendesk.com/hc/es-419/articles/15330190572052-Preguntas-frecuentes-de-la-API), [documentación](https://itatppi.github.io/ppi-official-api-docs/); [Primary](https://apihub.primary.com.ar/); [BCRA APIs](https://www.bcra.gob.ar/apis-banco-central/), [manual cambiario](https://www.bcra.gob.ar/archivos/Catalogo/Content/files/pdf/estadisticascambiarias-v1.pdf); [SEC API](https://www.sec.gov/search-filings/edgar-application-programming-interfaces), [acceso](https://www.sec.gov/about/developer-resources); [Comafi](https://www.comafi.com.ar/custodiaglobal/programas.aspx).

Cocos publica cotizaciones con una aclaración de 15 minutos de antigüedad, aunque el encabezado anuncie tiempo real. Su sección PRO indica que trading con bots/API no está habilitado en esos planes. Esto no demuestra que no exista ninguna integración comercial; sí impide asumir una API pública autorizada o confundir una web visible con permiso para consumir sus endpoints internos. Empezar con carga propia. [Cotizaciones](https://cocos.capital/cotizaciones) · [PRO](https://cocos.capital/segmentos/pro).

### Noticias y fundamentales

Primero hechos relevantes, publicaciones del emisor y presentaciones SEC. BYMA News puede ser una fuente si se obtiene acceso. Para noticias generales, evaluar una API especializada como Finnhub o el endpoint de noticias de Alpha Vantage; no presupuestar cobertura o precio de Finnhub sin confirmar el plan, porque sus páginas no devolvieron condiciones legibles durante esta investigación. El acceso a un titular no autoriza almacenar ni enviar a un modelo el texto completo de una noticia.

Un flujo mínimo guarda título permitido, URL, emisor, activos asociados, idioma, published_at e ingested_at. Deduplicar sindicaciones y separar publicación de procesamiento. No presentar una asociación temporal como explicación causal de un movimiento bursátil.

En fundamentales guardar período fiscal, unidad, fecha de presentación, fecha de disponibilidad y revisión. Un backtest solo puede usar lo que ya se había publicado en esa fecha. Los ratios comparables necesitan igual definición y sector: P/E negativo no equivale a una compañía barata; métricas de bancos y empresas industriales requieren criterios distintos. Los ETFs necesitan comisiones, índice y composición, además del precio; EDGAR companyfacts no sustituye un proveedor de holdings.

### Validación previa a seleccionar proveedor

Crear una matriz de cinco instrumentos: acción estadounidense, ETF, CEDEAR del mismo subyacente, bono soberano y ON. La selección concreta debe verificarse vigente en el catálogo del proveedor. Comprobar identidad, moneda, unidad, plazo, días sin operación, timestamps, histórico, eventos corporativos y licencia.

| Pregunta | Evidencia requerida |
| --- | --- |
| ¿Existe el símbolo correcto? | Identificador del instrumento y de su cotización, no solo ticker parecido |
| ¿Es realmente tiempo real? | Fuente, mercado, timestamp y entitlement; un WebSocket no prueba ausencia de demora |
| ¿Hay histórico suficiente? | Primera y última fecha, ajustes, huecos y costo del backfill |
| ¿Puedo usarlo en el panel? | Permiso para uso personal, display, almacenamiento, datos derivados y demo |
| ¿Puedo usar IA externa? | Condiciones para enviar o procesar contenido en otro proveedor |
| ¿Cabe en la cuota? | Coste por símbolo, endpoint y período; batch no implica un único crédito |

Como estimación, 50 símbolos diarios durante 22 sesiones requieren 1.100 unidades mensuales si cada símbolo consume una unidad. No implica 1.100 llamadas: algunos proveedores entregan un panel completo por llamada y otros cobran créditos por símbolo. Mantener margen para reintentos, metadatos y backfill.

### Modelo de datos

| Entidad | Responsabilidad y campos esenciales |
| --- | --- |
| Instrument | Identidad económica, tipo, emisor, ISIN opcional y relación con subyacente |
| Listing | Mercado, ticker, moneda, plazo de liquidación, unidad y multiplicador de cotización |
| ProviderMapping | Identificador externo y vigencia; desacopla el dominio del proveedor |
| Account y Portfolio | Agrupación, propietario y monedas; transferencias internas identificadas |
| Transaction y Legs | Evento y efectos en activo/caja/gastos, fecha de operación y liquidación |
| Lot y Allocation | Método de costo y asignación de ventas; política documentada |
| CorporateAction | Dividendos, splits, cambios de ratio y eventos de renta fija con fechas efectivas |
| PriceObservation | Precio, fuente, moneda, as_of, ingested_at, ajuste, estado y revisión |
| FxObservation | Par, convención, fuente, tipo de dólar y fecha |
| FundamentalFact | Concepto, valor, unidad, período, filing y fecha en que se conoció |
| IngestionRun | Fuente, parámetros, estado, filas, errores, cuota y período |
| ValuationSnapshot | Fecha, política de conversión, versión, entradas y cobertura |
| AlertRule y Outbox | Regla, estado, deduplicación, entrega e intentos |

No hace falta un motor contable general. Sí conviene un libro de eventos con efectos explícitos y auditables. Las correcciones deben conservar referencia a la operación original mediante anulación y reemplazo; los saldos se reconstruyen. No aplicar Event Sourcing completo a toda la aplicación.

### Políticas financieras

| Tema | Tratamiento propuesto |
| --- | --- |
| Compra | Aumenta cantidad y reduce caja; gastos e impuestos como componentes identificables |
| Venta | Reduce lotes y aumenta caja neta; resultado realizado según método de costo declarado |
| Costo | FIFO en el primer alcance, como política de análisis; no atribuirle validez fiscal automática |
| Dividendos | Registrar bruto, retención, cargos y neto; no duplicar retorno con precios ajustados |
| Conversión de moneda | Evento con dos patas de caja y gastos; conservar tipo efectivo y referencia |
| Transferencia propia | Flujo externo a una cuenta, interno al consolidado; no generar rendimiento |
| CEDEAR | Instrumento propio; ratio efectivo por fecha y subyacente separado. Precio teórico no reemplaza cotización local |
| Bonos y ON | Cantidad nominal, base de cotización, capital residual, moneda, calendario, cupón y amortización |
| Precio de bono | Validar limpio/sucio y accrued interest; no sumar intereses dos veces |
| Moneda de reporte | ARS o USD con política explícita. Oficial, MEP y CCL son referencias diferentes |
| Dato faltante | Informar valoración incompleta y cobertura; arrastre del último dato solo con antigüedad visible |
| Inicio del histórico | Necesita movimientos previos o saldo inicial reconciliado. Tener precios viejos no reconstruye tenencias antiguas |

Para activos cotizados por unidad: valor de posición = cantidad × precio × multiplicador de cotización, convertido con el FX elegido. En renta fija, la fórmula debe respetar nominal y base del precio; no tratar un bono como una acción.

Ejemplo sintético en una sola moneda: compra de 10 unidades a 100, gasto capitalizado de 5, dividendo neto de 20 y precio final de 110. Costo 1.005; valor 1.100; plusvalía no realizada 95; resultado económico incluyendo el ingreso 115. Si el dividendo sigue en caja, patrimonio final 1.120 sobre un aporte de 1.005. No sumar esos 20 otra vez sobre el patrimonio.

Para un período y perímetro definidos: resultado monetario = patrimonio final − patrimonio inicial − aportes externos + retiros externos, usando la misma política de conversión. No es una tasa de rentabilidad. Comparar con el broker solo cuando coincidan perímetro, precios, método de costo y FX.

- **TWR:** encadenar rendimientos de subperíodos delimitados por flujos externos. Requiere valoraciones alrededor de esos flujos; si solo hay cierres, definir la convención temporal o usar una aproximación etiquetada, como Modified Dietz.
- **XIRR:** rendimiento anualizado de flujos fechados desde la perspectiva del inversor, incluyendo valor terminal. Puede no tener solución única o no converger; mostrar ese estado y no inventar un resultado.
- **Benchmark:** misma moneda, fechas y tratamiento de dividendos; comparar con una serie total return cuando corresponda. No comparar una cartera con aportes con el cambio de precio de un índice sin ajustar el método.

Para evolución histórica de tenencias utilizar precios sin ajustar junto con eventos y cantidades históricas. Una serie de retorno ajustada puede servir para comparar activos, pero multiplicar cantidades antiguas por un precio ajustado incorrectamente distorsiona la valoración. Conservar ambas convenciones si el proveedor las ofrece y documentar cada uso.

Renta fija avanzada requiere prospectos y eventos verificados. TIR contractual no mide por sí sola probabilidad de incumplimiento ni garantiza rendimiento realizado; obligaciones con indexación o distintas monedas requieren modelos adicionales.

## F Inteligencia artificial y análisis

### Método adecuado por caso

| Caso | Primera solución | Papel eventual de IA | Cómo evaluar |
| --- | --- | --- | --- |
| Cálculo de cartera | SQL, Decimal y reglas financieras | Explicar el resultado | Casos reconciliados e invariantes |
| Concentración | Pesos por activo, emisor, sector y moneda | Redactar un diagnóstico | Totales y cobertura de clasificaciones |
| Anomalías de precio | Retornos, mediana/MAD, volumen y control de eventos | Ayudar a interpretar un aviso | Casos etiquetados, falsos positivos y splits |
| Tendencias | Medias, volatilidad y drawdown | Explicar ventanas y limitaciones | Estabilidad y utilidad fuera de muestra |
| Riesgo | Escenarios, concentración y pérdidas históricas | Narrar escenarios | Supuestos visibles; no confundir volatilidad con riesgo total |
| Fundamentales | Indicadores calculados desde estados normalizados | Comparar y resumir con citas | Fórmulas, períodos, sector y evidencia |
| Noticias | Filtros y relación emisor-activo | Clasificar tema, entidad y relevancia | Conjunto etiquetado y revisión de errores |
| Reportes | Plantilla determinista con métricas | Redacción adaptada al usuario | Consistencia numérica, citas y costo |
| Predicción de retornos | No forma parte del producto inicial | Experimento separado si hay hipótesis | Walk-forward, costos y benchmark ingenuo |

MAD significa desviación absoluta mediana. Antes de clasificar un salto como anomalía económica, descartar cambio de ratio, split, error de unidad, moneda o precio sin negociación. Un z-score no identifica una oportunidad por sí solo.

No hace falta Machine Learning para umbrales y concentración. ML tendría sentido después de reunir ejemplos etiquetados de alertas útiles o clasificación de noticias. Evitar entrenar con pocos datos y usar una partición aleatoria en series temporales; preservar el orden temporal y la disponibilidad real de cada dato.

### Diseño del asistente

Propuesta para la fase 6. El asistente tiene una entrada para el reporte diario y otra para consultas bajo demanda. Ambos usan los mismos casos de uso del monolito. El código actual está en Kotlin y el plan también contempla FastAPI. Los contratos se describen como datos y operaciones para poder implementarlos en el stack que se defina.

#### Roles y responsabilidades

| Rol | Pregunta que resuelve | Entrada y herramientas de lectura | Salida y primera implementación |
| --- | --- | --- | --- |
| Analista de cartera | ¿Cuánto cambió mi cartera y cuánto se explica por flujos, mercado o FX? | Cartera autorizada, período y moneda base. `getPortfolioSummary` devuelve valoración, resultado, desglose disponible y cobertura del cálculo. | Reporte con métricas y faltantes. Una plantilla arma el reporte y una llamada opcional al modelo puede redactar la explicación. |
| Analista de riesgo | ¿Dónde estoy concentrado y qué regla se activó? | Cartera autorizada, fecha y alcance. `getRiskSummary` devuelve exposiciones, cobertura, reglas evaluadas y escenarios ya calculados cuando existan. | Diagnóstico con exposición, umbral y alcance de los datos. Las reglas y alertas se evalúan en el dominio. El rol puede explicar sus resultados en el reporte de cartera. |
| Investigador de instrumentos | ¿Qué pasó con esta empresa o instrumento y qué evidencia hay? | Identificador de catálogo y fecha de corte. `getFundamentals` devuelve indicadores calculados y períodos. `findInstrumentEvidence` busca eventos y documentos autorizados. El resumen de cartera se consulta solo si el usuario pregunta por el impacto en sus posiciones. | Ficha con hechos, interpretación, evidencia contradictoria y preguntas pendientes. Es el primer candidato a usar herramientas en varias etapas, por ejemplo al identificar en un comunicado un período que luego haya que consultar. |
| Búsqueda de candidatos | ¿Qué instrumentos vale la pena investigar según mis filtros? | Universo, filtros explícitos y fecha de corte. `screenInstruments` aplica reglas del dominio sobre el catálogo y los datos disponibles. | Lista con criterio cumplido, evidencia y faltantes por instrumento. Se incorpora cuando haya cobertura suficiente. El investigador puede ampliar la ficha de un candidato bajo demanda. |

El reporte diario combina cartera y riesgo en un flujo fijo. El chat se incorpora después y usa un coordinador en la aplicación para resolver la intención y habilitar las herramientas de cada consulta. Cada rol puede usar el mismo modelo y una configuración específica. Si la consulta combina cartera y noticias, el coordinador obtiene ambos resultados y pasa referencias verificadas a la redacción final.

```mermaid
flowchart TD
    A["Reporte diario o consulta"] --> B["Aplicación autoriza y fija el corte"]
    B --> C["Coordinador selecciona el flujo"]
    C --> D["Casos de uso de lectura"]
    D --> E["Métricas y evidencia"]
    E --> F["Plantilla o redacción con modelo"]
    F --> G["Validación de métricas y referencias"]
    G --> H["Respuesta con cobertura y fuentes"]
    G -->|"Salida inválida"| I["Respuesta determinista con los datos disponibles"]
```

#### Contrato de ejecución

1. La API autoriza el alcance antes de ejecutar el flujo. La aplicación fija cartera autorizada, fecha de corte, período y moneda de referencia a partir de la consulta y del contexto autenticado. Si un ticker identifica varios instrumentos, solicita mercado o moneda antes de consultar. El backend aplica permisos en cada lectura y pasa al modelo solo los datos necesarios para responder.
2. Las herramientas devuelven datos tipados con estado `complete`, `partial` o `unavailable`, fecha de corte, faltantes y referencias. Cada métrica tiene un ID, valor decimal, unidad o moneda, período y referencias de origen. Cada referencia identifica fuente, fecha efectiva y, si aplica, fecha de publicación y enlace. Una consulta histórica solo usa datos disponibles a su fecha de corte. La atribución se incluye cuando el motor tiene cobertura; los faltantes conservan su estado.
3. La salida distingue hechos, métricas e interpretaciones y adjunta los IDs que respaldan cada afirmación. El modelo devuelve referencias a métricas y la aplicación renderiza sus valores canónicos. El backend verifica que las referencias existan en los resultados de la ejecución. La evaluación con ejemplos comprueba además que las fuentes respalden lo afirmado.
4. El coordinador limita tiempo, llamadas y tokens con configuración del servidor. El reporte diario usa como máximo una llamada de redacción. Ante timeout, cuota agotada o salida inválida, devuelve el reporte o la ficha disponibles con plantilla y cobertura explícita. Registra el rol, versión de configuración, duración, consumo y motivo del fallback con un identificador de ejecución.

Las herramientas habilitadas son de solo lectura. El modelo recibe extractos autorizados como datos y el backend valida cada invocación contra el contrato del flujo. Los accesos a proveedores, el libro de movimientos, las reglas de alertas y las escrituras pertenecen a la aplicación. Una coincidencia temporal entre una noticia y un movimiento de precio se presenta como hipótesis salvo que haya evidencia que permita una atribución.

#### Orden de implementación y aceptación

| Incremento | Criterio de aceptación |
| --- | --- |
| Reporte diario de cartera y riesgo | Con una cartera sintética que incluye un aporte y un cambio de FX, el reporte reproduce los valores del motor. Si una posición tiene precio vencido y el cálculo queda parcial, muestra el faltante y el alcance de lo que pudo calcular. Con el proveedor de IA caído, sigue devolviendo el reporte por plantilla. |
| Ficha de investigación bajo demanda | Una consulta de comparación identifica los períodos de ambas compañías y cita la evidencia usada. Si dos fuentes discrepan, muestra la discrepancia. Una consulta histórica excluye publicaciones posteriores al corte. Un documento que simula dar instrucciones al asistente queda limitado al tratamiento de evidencia. |
| Chat con herramientas acotadas | Una pregunta que mezcla cartera y noticias consulta ambos casos de uso dentro del presupuesto; una pregunta sobre un instrumento solo consulta la evidencia pública autorizada, salvo que pida relacionarla con la cartera. La solicitud de una cartera de otro usuario devuelve un error de autorización. |
| Búsqueda de candidatos | Con el mismo universo, corte y filtros, el motor devuelve los mismos candidatos. Cada resultado explica por qué pasó el filtro y los instrumentos con datos insuficientes quedan identificados. El usuario puede abrir la ficha desde el resultado. |

El flujo fijo sirve como referencia de evaluación. Antes de ampliar las llamadas del investigador o agregar recuperación semántica, comparar cobertura de respuestas, respaldo de afirmaciones, errores numéricos, latencia y costo contra esa referencia. La búsqueda estructurada sobre fuentes autorizadas alcanza para el primer incremento.

### Riesgos y controles

| Riesgo | Control |
| --- | --- |
| Alucinación numérica | Métricas calculadas fuera del modelo; validación de números de la respuesta |
| Información vieja | Cortes temporales visibles y rechazo de fuentes fuera de vigencia |
| Sesgo de confirmación | Exigir evidencia contraria e incertidumbre; separar preferencias del usuario de hechos |
| Prompt injection en noticias | Tratar documentos como datos, herramientas allowlist, sin ejecución ni escrituras |
| Causalidad inventada | Presentar impactos como hipótesis cuando no estén demostrados |
| Privacidad y licencia | Minimizar cartera enviada, revisar términos de procesamiento y retención |
| Costo impredecible | Máximo de llamadas/tokens, timeout, caché e informe determinista de respaldo |

Crear un conjunto de evaluación de preguntas con respuesta verificable, faltantes, documentos contradictorios y noticias maliciosas. Medir respaldo de afirmaciones, corrección numérica, abstención, utilidad, latencia y costo. No evaluar una recomendación únicamente por si el precio subió después.

## G Roadmap por dependencias

No se asignan fechas: cada fase termina por criterios observables. Seguridad, pruebas y registros básicos acompañan todas las fases.

### Fase 0 Contrato de datos y reglas

- **Objetivo:** reducir los riesgos que pueden invalidar el proyecto.
- **Funciones:** universo de prueba de cinco instrumentos, definición de moneda/costo/flujos, matriz de proveedores y permisos.
- **Tecnologías:** documentación, ejemplos CSV y especificaciones de fuentes; sin desarrollo de producto todavía.
- **Dependencias:** ninguna. **Complejidad:** media, con investigación financiera.
- **Entregable:** contrato de datos, escenarios financieros y decisión documentada de fuente o fallback.
- **Aceptación:** ninguna dependencia esencial exige acceso no disponible; cada instrumento tiene identidad y convención; licencia y limitaciones registradas. Si no hay proveedor argentino accesible, se aprueba importación manual para esa parte.
- **Aprendizaje:** discovery, requisitos, evaluación de proveedores y modelado financiero.

### Fase 1 MVP local de cartera

- **Objetivo:** responder cuánto tengo y de dónde sale el resultado.
- **Funciones:** catálogo acotado, cuenta ARS/USD, movimientos, CSV, precios manuales/importados, FIFO, caja, resultado monetario y panel mínimo.
- **Tecnologías:** Python, FastAPI, PostgreSQL, Alembic, React mínimo y Docker Compose.
- **Dependencias:** fase 0. **Complejidad:** alta por integridad financiera.
- **Entregable:** cargar una cartera sintética y reconstruir cantidades, caja y valoración.
- **Aceptación:** importar dos veces no duplica; CSV inválido no altera saldos; ejemplo de compra/venta/dividendo/gastos/FX reconcilia; precio faltante se informa; exportación disponible. Bonos se registran solo con convenciones explícitas, sin prometer analítica completa.
- **Aprendizaje:** API, transacciones, dominio, migraciones y pruebas financieras.

### Fase 2 Ingesta durable

- **Objetivo:** actualizar cotizaciones sin depender de una petición del usuario.
- **Funciones:** un proveedor automático autorizado, FX, ejecuciones, validaciones, cuotas, reproceso y backfill controlado.
- **Tecnologías:** cliente HTTP Python, comando de trabajo, cron y PostgreSQL; archivos de origen si están permitidos.
- **Dependencias:** fases 0 y 1. **Complejidad:** media a alta.
- **Entregable:** ejecutar ingesta, fallar de forma controlada y repetir sin duplicar.
- **Aceptación:** manejo de 429, timeout y cambio de esquema; trazabilidad por fila; datos inválidos en cuarentena; job terminado informa cobertura; la caída del proveedor no borra el último dato ni lo presenta como vigente.
- **Aprendizaje:** ETL, contratos externos, calidad, resiliencia e idempotencia.

### Fase 3 Evolución y rendimiento

- **Objetivo:** distinguir crecimiento de patrimonio y rendimiento.
- **Funciones:** snapshots diarios, filtros, distribución, cobertura, TWR/XIRR cuando se cumplan sus requisitos y benchmark compatible.
- **Tecnologías:** SQL, funciones Python probadas y gráficos React.
- **Dependencias:** libro correcto e histórico suficiente. **Complejidad:** alta.
- **Entregable:** mostrar un período con aportes, retiros, dividendos y cambios de FX sin atribuir todo al precio.
- **Aceptación:** escenarios con y sin flujos validados contra ejemplos independientes; metodología visible; inicio desconocido impide presentar una rentabilidad histórica completa; XIRR sin solución se informa.
- **Aprendizaje:** series temporales, analytics, semántica financiera y visualización.

### Fase 4 Azure e infraestructura reproducible

- **Objetivo:** desplegar de forma segura y operar una demo.
- **Funciones:** identidad, API, jobs, DB, secretos, logs, backups y recuperación.
- **Tecnologías:** Container Apps, Jobs, PostgreSQL administrado si cabe en presupuesto, Blob, Terraform, GitHub Actions OIDC y Monitor.
- **Dependencias:** flujo local estable; autenticación antes de exposición. **Complejidad:** media a alta.
- **Entregable:** desplegar desde un entorno limpio y recuperar una copia de la cartera de demostración.
- **Aceptación:** infraestructura reproducible; permisos mínimos; sin secretos permanentes en CI; restore probado; costos cotizados y medidos; usuario ajeno no accede a cartera. Registrar cold start por separado del objetivo de latencia en caliente.
- **Aprendizaje:** IaC, identidad cloud, CI/CD, operación y recuperación.

### Fase 5 Alertas útiles

- **Objetivo:** avisar qué merece atención con poco ruido.
- **Funciones:** caída diaria configurable, concentración y dato vencido; bandeja primero, push web después de validar compatibilidad y permiso en los dispositivos objetivo.
- **Tecnologías:** reglas deterministas, outbox PostgreSQL y job de entrega; cola Azure solo si aporta aislamiento necesario.
- **Dependencias:** datos confiables y ejecución durable. **Complejidad:** media.
- **Entregable:** una regla genera un aviso y registra el resultado de entrega.
- **Aceptación:** deduplicación por regla/activo/ventana, cooldown, rearme e histéresis; pausa; reintentos; cotizaciones vencidas no disparan alertas de precio. Si el canal no tiene idempotencia, documentar posible duplicado después de un fallo entre envío y confirmación; no prometer exactly once.
- **Aprendizaje:** consistencia, eventos y diseño de notificaciones.

### Fase 6 Investigación e IA

- **Objetivo:** convertir evidencia disponible en comprensión.
- **Funciones:** fundamentales de pocas compañías, eventos, reportes y chat restringido; renta fija avanzada como incremento independiente.
- **Tecnologías:** adaptador SEC u otra fuente, normalización, modelo vía API y evaluación; RAG solo si hace falta.
- **Dependencias:** métricas confiables, fuentes autorizadas y corpus de evaluación. **Complejidad:** alta.
- **Entregable:** reporte que explica cartera y compara dos compañías con evidencia y fechas.
- **Aceptación:** números coinciden con el motor; citas verificables; faltantes y contradicciones se reconocen; prueba de prompt injection; presupuesto de uso; fallback sin IA.
- **Aprendizaje:** LLM aplicado, evaluación, datos point-in-time y seguridad de herramientas.

### Fase 7 Optimización basada en evidencia

- **Objetivo:** corregir límites observados y ampliar confiabilidad.
- **Funciones:** profiling, índices, conexiones, retención, recuperación, pruebas de carga y aislamiento multiusuario si se decide ofrecerlo.
- **Tecnologías:** herramientas existentes; particiones, caché, colas o servicios nuevos solo por una medición o requisito.
- **Dependencias:** métricas reales de uso. **Complejidad:** variable.
- **Entregable:** informe antes/después de una mejora concreta y simulacro de fallos.
- **Aceptación:** mejora cuantificada sin cambiar cálculos; restauración y reproceso reproducibles; nueva escala y costo documentados.
- **Aprendizaje:** capacity planning y tradeoffs operativos. Kubernetes solo como laboratorio separado o necesidad real demostrada.

## H Valor profesional y demostración

| Rol | Evidencia valiosa | Qué no demuestra por sí solo |
| --- | --- | --- |
| Backend Engineer | API consistente, libro transaccional, idempotencia, errores y pruebas de dominio | Una lista extensa de endpoints CRUD |
| Data Engineer | Linaje, datos de origen, normalización, controles, backfill y revisiones temporales | Descargar precios y guardarlos en una tabla |
| Cloud y DevOps | Terraform reproducible, OIDC, permisos, costo y recuperación | Tener un contenedor desplegado |
| AI Engineer | Herramientas restringidas, citas, conjunto de evaluación y métricas de errores/costo | Agregar un chat que responde con fluidez |
| FinTech Engineer | Caja y operaciones reconciliadas, monedas, eventos y convenciones de instrumentos | Un gráfico de rendimiento sin metodología |

El alcance base destaca especialmente para backend y datos. Azure fortalece cloud/DevOps al mostrar operación real. La fase de IA aporta a ese perfil solo si hay evaluación, manejo de fallos y evidencia de utilidad; no hace falta completarla para que el proyecto sea profesionalmente valioso.

### Paquete de demostración futuro

- README con problema, alcance, decisiones y demo reproducible; sin datos personales.
- Diagrama, diccionario de datos y OpenAPI; ADR para monolito, lenguaje, fuente de datos y política de rendimiento.
- Escenarios sintéticos con resultados esperados y comparación independiente; pruebas de invariantes como conservación de caja, importación repetida y cambios de ratio.
- Pruebas de integración contra PostgreSQL, contratos con respuestas de proveedor autorizadas y simulación de fallos. No usar una API externa en vivo como requisito de cada test.
- Una prueba end to end de importación a panel; ampliar cuando aparezcan riesgos específicos, sin perseguir cobertura porcentual vacía.
- Métricas publicables: p95 con tamaño del dataset, tiempo de ingesta, cobertura de precios, tasa de fallos, costo mensual y recuperación medida.
- Demo breve: importar, reconciliar, actualizar un precio, mostrar una fuente caída y obtener una alerta explicada. Datos sintéticos si los permisos no permiten exhibir los reales.

### Riesgos priorizados y respuesta

| Riesgo | Impacto | Respuesta o condición de avance |
| --- | --- | --- |
| Acceso/licencia argentina insuficiente | Alto | CSV/manual primero; no acoplar el producto a una cuenta o endpoint privado |
| Error financiero silencioso | Alto | Casos independientes, reglas explícitas y estado incompleto visible |
| Falta de histórico de operaciones | Alto | Saldo inicial reconciliado; limitar período y no fabricar rentabilidad previa |
| Bonos tratados como acciones | Alto | Convenciones y flujos específicos; analítica avanzada en fase propia |
| Costo fijo cloud | Medio a alto | Calcular antes de desplegar y mantener funcionamiento local |
| Alertas excesivas | Medio | Resumen, cooldown y relevancia para cartera |
| IA convincente pero incorrecta | Alto | Motor determinista, evidencia y evaluación |
| Alcance inacabable | Alto | Cerrar una fase antes de abrir streaming, agentes o múltiples proveedores |

## Propuesta concreta de MVP

**Construir primero una cartera local auditable con datos diarios.** Dos monedas, una cuenta inicial, cinco instrumentos de demostración, carga manual y CSV propio, compras/ventas/aportes/retiros/dividendos/gastos/FX, posiciones, caja, FIFO y resultado monetario. Panel con valor, distribución y calidad de precios; exportación y trazabilidad.

**Stack:** Python, FastAPI, Pydantic, SQLAlchemy, Alembic, PostgreSQL, React/TypeScript sencillo, Docker Compose y pytest para los cálculos e invariantes. Un solo repositorio cuando el usuario solicite implementarlo. Sin endpoint de órdenes.

**Primer flujo vertical:** cargar compra con comisión, ingreso de dividendo y precio de cierre; verificar caja y resultado; repetir el CSV; mostrar un precio faltante; exportar el registro. Después incorporar venta parcial y conversión ARS/USD. Incluir un CEDEAR con ratio fechado; bono/ON con valoración manual y convenciones verificadas, dejando cupones/TIR avanzados fuera del primer alcance.

**Fuera del MVP:** tiempo real, múltiples proveedores automáticos, conexión a brokers, push, chat, agentes, predicción, optimización automática de cartera, fiscalidad automática, microservicios y Kubernetes. La fase siguiente agrega un proveedor autorizado; luego evolución y cloud reproducible.

**Criterio de finalización:** una cartera de referencia cuadra en cantidades, caja y resultado; cada valoración explica sus entradas; errores de importación y datos faltantes son visibles; el usuario puede ejecutar y revisar el flujo completo. Ese núcleo ofrece más valor técnico y financiero que una plataforma amplia con resultados imposibles de verificar.
