# BrangCol - Backend

API de BrangCol en Spring Boot 4 y Java 21.

La base de datos vive en su propio repositorio (`brangol_basedatos`) y su propio stack. Este proyecto solo se conecta con el usuario `brangcol_app` y no aplica migraciones.

## Desarrollo

```bash
cp .env.example .env          # DB_PASSWORD = DB_APP_PASSWORD de brangol_basedatos/.env
./mvnw spring-boot:run
```

- API: `http://localhost:8080`
- Salud y metricas (puerto interno): `http://localhost:8081/actuator/health` y `/actuator/prometheus`

Con Docker:

```bash
docker compose up -d --build                            # solo el backend
docker compose --profile observabilidad up -d --build   # backend con Prometheus, Grafana y Loki
```

Grafana queda en `http://localhost:3000` (usuario `admin`, clave `GRAFANA_PASSWORD`) con el tablero "BrangCol API".

## Pruebas

```bash
./mvnw test
```

Las pruebas levantan un PostgreSQL temporal con Testcontainers y le aplican las migraciones de `../brangol_basedatos/migraciones`. Otra ruta se indica con `-Dbrangcol.migraciones=/ruta/migraciones`.

## Sesion y multiempresa

- El token de sesion llega en la cookie `bc_sesion`.
- `SesionTransactionManager` llama a `plataforma.usar_sesion(token)` al iniciar cada transaccion. La base valida el token y fija la empresa y la persona; el backend nunca envia `empresa_id`.
- Toda consulta debe ir dentro de una transaccion (`@Transactional`); sin ella la base no devuelve datos de ninguna empresa.

## Errores

Todas las respuestas de error tienen la forma `{ "message": "..." }`. Los errores de negocio de la base (`SQLSTATE BCxxx`) se traducen a 401, 403, 404, 409, 422 o 429. Cada respuesta trae la cabecera `X-Trace-Id` para buscar la peticion en los logs.

## Variables

| Variable | Uso |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Conexion a la base |
| `SENTRY_DSN` | Errores en Sentry (vacio lo desactiva) |
| `ENTORNO` | Nombre del entorno en Sentry |
| `LOG_FORMATO` | `ecs` (JSON) por defecto |
| `GRAFANA_PASSWORD` | Clave del administrador de Grafana |
| `COOKIE_SEGURA` | `true` por defecto; la cookie solo viaja por HTTPS (localhost se acepta) |
| `FORWARD_HEADERS` | `none` por defecto; `native` detras de un proxy |
| `FRONT_URL` | Direccion del front, para los enlaces de los correos |
| `RESEND_API_KEY`, `CORREO_REMITENTE` | Envio de correos con Resend (vacio no envia) |

## Autenticacion (`/api/v1/auth`)

| Metodo | Ruta | Uso |
|---|---|---|
| POST | `/login` | `{correo, contrasena, empresa?}`. Responde `OK` (crea la cookie) o `ELEGIR_EMPRESA` |
| POST | `/empresas` | Empresas a las que puede entrar (exige la contrasena) |
| POST | `/salir` | Cierra la sesion y borra la cookie |
| GET | `/yo` | Persona, empresa, rol, plan, funcionalidades y permisos |
| GET | `/sesiones` | Mis sesiones abiertas |
| DELETE | `/sesiones/{codigo}` | Cierra una sesion |
| DELETE | `/sesiones` | Cierra todas las demas |
| PUT | `/contrasena` | `{actual, nueva}`. Cierra las otras sesiones |

Los intentos fallidos y el bloqueo (5 intentos por cuenta, 20 por IP en 10 minutos) los lleva la base. Detras de un proxy (Traefik, Nginx) se usa `FORWARD_HEADERS=native` para registrar la IP real.

## Empresa, usuarios y roles

| Metodo | Ruta | Uso |
|---|---|---|
| GET, PUT | `/api/v1/empresa` | Datos de la empresa (el NIT y el estado no se editan) |
| GET, PUT | `/api/v1/empresa/configuracion` | Decimales, inventario, aplicacion de pagos, sesiones |
| GET, POST, PUT | `/api/v1/empresa/sedes` | Sedes |
| GET | `/api/v1/parametros/municipios?buscar=` | Buscador de municipios |
| GET | `/api/v1/usuarios` | Usuarios de la empresa |
| PUT | `/api/v1/usuarios/{codigo}/rol`, `/estado` | Cambiar rol, activar o desactivar |
| GET | `/api/v1/roles` | Roles con sus permisos |
| GET, POST, DELETE | `/api/v1/usuarios/invitaciones` | Invitaciones pendientes, invitar y anular |
| POST | `/api/v1/invitaciones/consultar`, `/aceptar` | Publicas: pantalla "Aceptar invitacion" |

Las invitaciones se envian por correo con Resend si `RESEND_API_KEY` esta configurada; si no, la respuesta trae el enlace para compartirlo. El token va despues de `#` en el enlace para que nunca llegue al servidor ni a los logs.

## Clientes y proveedores (`/api/v1/terceros`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/terceros?texto=&rol=TODOS\|CLIENTES\|PROVEEDORES&soloDeben=&pagina=&tamano=` | Busqueda paginada, tolera errores de escritura y tildes |
| GET | `/terceros/documento?tipo=&numero=` | Si ya existe alguien con ese documento (204 si no) |
| GET, POST, PUT | `/terceros`, `/terceros/{codigo}` | Ver, crear y editar (un mismo NIT puede ser cliente y proveedor) |
| PUT | `/terceros/{codigo}/estado` | Activar o desactivar (no se borran) |
| GET | `/terceros/plantilla` | Plantilla de Excel para importar |
| POST | `/terceros/importar` | Importa un .xlsx (campo `archivo`); devuelve creados, actualizados y errores por fila |
| GET | `/parametros/tipos-documento`, `/parametros/bancos` | Catalogos |

## Productos (`/api/v1/productos`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/productos?texto=&tipo=&categoria=&soloComponentes=&soloBajoMinimo=&incluirInactivos=&pagina=&tamano=` | Lista unica de productos: precio con impuesto, lo que lleva o gasta (`componentes`) y cuanto hay (`existencia`, `minimo`) |
| GET, POST, PUT | `/productos`, `/productos/{codigo}` | Ver, crear y editar (SKU automatico P00001 si se deja vacio, codigos de barras, presentaciones, `manejaInventario`). Al crear, `inicial` {bodega, cantidad, presentacion, costo} registra el inventario inicial en la misma operacion |
| GET, PUT, DELETE | `/productos/{codigo}/proveedores`, `/productos/{codigo}/proveedores/{tercero}` | Proveedores del producto con su codigo y ultimo costo (el mas barato primero) |
| PUT | `/productos/{codigo}/estado` | Activar o desactivar (no se borran) |
| GET, PUT | `/productos/{codigo}/receta` | Lo que gasta un servicio, combo o fabricado; cada componente puede ir en una presentacion del insumo (`presentacion`: "RM" = resma). Si la version ya se uso se crea una nueva |
| GET, POST, PUT | `/productos/categorias`, `/productos/marcas` | Catalogos de la empresa |
| GET | `/parametros/unidades`, `/impuestos` | Unidades de medida e impuestos |

## Archivos

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/archivos/{codigo}` | Devuelve una imagen de la empresa de la sesion |
| POST | `/empresa/logo`, `/auth/foto` | Logo de la empresa y foto del usuario |

Los archivos se guardan en disco en `ARCHIVOS_DIR` (por defecto `./datos/archivos`).

## Inventario (`/api/v1/inventario`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET, POST, PUT | `/inventario/bodegas`, `/inventario/bodegas/{codigo}` | Bodegas (limite del plan; la principal no se desactiva) |
| GET | `/inventario/existencias?texto=&bodega=&soloBajoMinimo=&pagina=&tamano=` | Cuanto hay de cada producto (sin bodega suma todas), costo promedio y valor |
| GET | `/inventario/existencias/resumen` | Valor del inventario, productos y cuantos estan por acabarse |
| GET | `/inventario/existencias/{item}/bodegas` | Cuanto hay del producto en cada bodega |
| PUT | `/inventario/existencias/minimo` | Minimo de un producto en una bodega |
| GET | `/inventario/kardex/{item}?bodega=&desde=&hasta=` | Movimientos del producto con el saldo que quedo |
| GET, POST | `/inventario/ajustes`, `/inventario/ajustes/{codigo}` | Inventario inicial, entradas y salidas, consumo interno (se aplican al registrarse) |
| POST | `/inventario/ajustes/{codigo}/anular` | Anula y devuelve las cantidades (`{motivo}`) |
| GET, POST | `/inventario/traslados`, `/inventario/traslados/{codigo}` | Traslados entre bodegas (salen al registrarse) |
| POST | `/inventario/traslados/{codigo}/recibir`, `/anular` | Confirma lo que llego (sin lineas: todo) o anula si sigue en camino |
| POST | `/inventario/conteos` | Toma fisica: corrige las diferencias con un ajuste (`{ajuste}` o null si todo cuadra) |
| GET, POST | `/inventario/producciones`, `/inventario/producciones/{codigo}` | Produccion de fabricados: gasta lo que dice la receta y entra el producto terminado |
| POST | `/inventario/producciones/{codigo}/anular` | Devuelve lo gastado y saca el producto terminado |

Cada linea de ajuste, traslado y conteo, y la produccion, aceptan `presentacion` (ej. "RM" = resma): la base convierte a la unidad base con el factor del producto; el costo va por la unidad escrita. Las existencias solo cambian por movimientos del kardex.

## Cajas, bancos y turnos (`/api/v1/tesoreria`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET, POST, PUT | `/tesoreria/cajas`, `/tesoreria/cajas/{codigo}` | Cajas de punto de venta, caja general, caja menor (con monto del fondo) y cuentas bancarias (banco, numero y tipo); devuelve la lista con saldo y turno abierto |
| GET, POST, PUT | `/tesoreria/medios-pago`, `/tesoreria/medios-pago/{codigo}` | Medios de pago con su medio DIAN, la cuenta a la que llega el dinero y si pide referencia |
| GET, POST, PUT | `/tesoreria/conceptos`, `/tesoreria/conceptos/{codigo}` | Conceptos de ingreso y gasto (categorias y conceptos con cuenta contable obligatoria) |
| GET | `/tesoreria/turnos?pagina=&tamano=` | Historial de turnos con base, esperado, contado y diferencia |
| GET | `/tesoreria/turnos/cajas` | Cajas de venta con su turno abierto y si es del usuario |
| GET | `/tesoreria/turnos/{codigo}` | Turno con sus movimientos y el conteo del cierre (solo el cajero o quien consulta movimientos) |
| POST | `/tesoreria/turnos` | Abre turno (`{caja, base}`); el cajero es el usuario en sesion |
| POST | `/tesoreria/turnos/{codigo}/cerrar` | Cierre a ciegas (`{billetes: [{denominacion, cantidad}], observacion}`): la base calcula el esperado y la diferencia |
| GET | `/parametros/medios-pago` | Medios de pago DIAN |
| GET | `/contabilidad/cuentas?texto=` | Cuentas del plan que aceptan movimiento (maximo 30) |

Una caja con turno abierto no se desactiva; nada de tesoreria se borra, se desactiva.

## Compras y proveedores (`/api/v1/compras`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/compras?texto=&proveedor=&soloPendientes=&pagina=&tamano=` | Compras con su total, estado del pago y lo que se debe |
| POST | `/compras` | Registra y confirma la compra en una sola llamada: mercancia (`item`, `presentacion`, `cantidad`, `costo` sin IVA por la unidad escrita) y gastos (`concepto`, `descripcion`, `valor`, `impuesto`); de contado paga todo desde `cuenta` con `medio`, a credito acepta `abono`; `precios` actualiza el precio de venta |
| GET | `/compras/{codigo}` | Compra con sus lineas, pagos, devoluciones y cuentas contables (debe igual a haber) |
| POST | `/compras/{codigo}/anular` | Anula la compra y sus pagos (`{motivo}`): el dinero vuelve y la mercancia sale al mismo costo |
| POST | `/compras/{codigo}/devoluciones` | Devolucion al proveedor (`{motivo, lineas: [{orden, cantidad}]}`): baja la deuda y lo que sobre queda a favor |
| POST | `/compras/{codigo}/saldo-favor` | Usa el saldo a favor con el proveedor para bajar la deuda (`{valor}`) |
| GET | `/compras/costo?item=&proveedor=` | Ultimo costo de ese proveedor (o del proveedor general), ultimo costo, promedio y precio de venta |
| GET | `/compras/cuentas-por-pagar`, `/compras/cuentas-por-pagar/{proveedor}` | Deuda por proveedor (al dia y vencida, saldo a favor) y sus compras pendientes |
| GET, POST | `/compras/pagos` | Pagos a proveedores; el pago reparte entre `compras` o, sin ellas, a las mas antiguas; `anticipo` lo deja como saldo a favor |
| POST | `/compras/pagos/{codigo}/anular` | Anula el pago: las compras vuelven a deber y el dinero regresa |
| GET | `/productos/{codigo}/compras` | Ultimas compras del producto con proveedor, cantidad y costo |

Sin proveedor, la compra de contado queda a nombre de "Proveedores varios" (se crea con cada empresa, no se edita y no se usa a credito).

### Orden de compra, compra y recepcion

| Metodo | Ruta | Uso |
|---|---|---|
| GET, POST | `/compras/ordenes` | Ordenes de compra al proveedor (`soloPendientes=true` para las que faltan por comprar); no mueven inventario ni dinero |
| GET, PUT | `/compras/ordenes/{codigo}` | Orden con lo pedido, lo comprado y sus compras; se corrige mientras no tenga compras |
| POST | `/compras/ordenes/{codigo}/anular` | Anula la orden (`{motivo}`) si no tiene compras |
| POST | `/compras` | Con `orden` y `ordenLinea` en cada linea compra lo pendiente de la orden; con `recibida: true` la mercancia entra al inventario en el mismo paso |
| POST | `/compras/{codigo}/recepciones` | Recibe la mercancia en la bodega (`{bodega, fecha, observacion, lineas: [{orden, cantidad}]}`; sin lineas, todo lo pendiente) |
| POST | `/compras/recepciones/{codigo}/anular` | Anula la recepcion: la mercancia sale de la bodega |

`GET /compras?porRecibir=true` lista las compras con mercancia por llegar. Al proveedor solo se le devuelve lo recibido.

## Ventas y cotizaciones (`/api/v1/ventas`, `/api/v1/cotizaciones`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/ventas?texto=&clase=&cliente=&soloPendientes=&pagina=&tamano=` | Facturas y ventas rapidas; quien no tiene `ventas:venta:ver_todas` solo ve las suyas |
| POST | `/ventas` | Registra, emite y cobra en una sola llamada: `clase` (`FACTURA` o `COMPROBANTE_POS`), `cliente` (vacio = consumidor final), `formaPago`, `bodega`, `vendedor`, `cotizacion`, `lineas` (`item` + `presentacion`, `cotizacionLinea` o servicio libre con `descripcion`; `precio` sin IVA y `descuento` en %) y `pagos` (`medio`, `valor`, `cuenta`, `referencia`). De contado los pagos suman el total; a credito son el abono. Sin cuenta, el efectivo entra a la caja del turno de quien vende |
| GET | `/ventas/{codigo}` | Venta con lineas y pagos por medio |
| POST | `/ventas/{codigo}/anular` | Anula la venta y sus pagos (`{motivo}`); los productos vuelven al inventario |
| GET | `/ventas/vendedores` | Vendedores que puede elegir quien registra |
| GET, POST | `/cotizaciones` | Cotizaciones (`estado=PENDIENTES` para las que faltan por facturar); al registrar lleva `vigencia`, `mostrarTotal`, `condiciones` y `lineas` |
| GET | `/cotizaciones/{codigo}` | Cotizacion con lineas, lo facturado, versiones anteriores y sus facturas |
| PUT | `/cotizaciones/{codigo}` | Corrige una cotizacion emitida mientras no se haya facturado; la version anterior queda guardada |
| POST | `/cotizaciones/{codigo}/anular` | Anula la cotizacion (`{motivo}`) |

Cada linea de producto acepta tambien `ancho` y `alto` en cm (productos por medida), `acabado` y `materiales` (`item`, `cantidad`, `en`: `CM`, `MM`, `M`, `G`, `KG`, `ML`, `L`, `CM2`, `M2`): el material usado sale del inventario al emitir, suma al costo y no sale impreso. Ventas y cotizaciones aceptan `autorizacion` cuando el precio la necesita.

### Productos por medida, acabados y multiplicadores

| Metodo | Ruta | Uso |
|---|---|---|
| GET, PUT | `/productos/{codigo}/medida` | Como se cobra: `formaCobro` (`UNIDAD`, `AREA` por cm² o `MEDIDA_FIJA`), `anchoRollo` en cm (inventario en metros; se cobra siempre el ancho completo del rollo), `valorCm2`, `usaMultiplicadores` y `medidasFijas` (`ancho`, `alto`, `precio`). Devuelve `costoUnidad` a quien puede ver costos |
| POST | `/productos/medida/calcular` | Calculadora: `item`, `ancho`, `alto`, `acabado`, `valorCm2` → medidas cobradas, base, precios con cada multiplicador, consumo y `costo` (solo a quien puede ver costos) |
| GET, PUT | `/productos/medida/multiplicadores` | Multiplicadores de la empresa (`{multiplicadores: [2, 3, 4]}`) |
| GET, POST | `/productos/acabados` | Acabados con su `valorCm2` y el `material` que gastan de la misma medida |
| PUT | `/productos/acabados/{codigo}` | Cambia un acabado |

### Cuentas abiertas (`/api/v1/ventas/cuentas`)

Una por cliente. Los trabajos viven en una factura en borrador y descuentan el material al agregarse; los pagos son recibos de anticipo; al facturar se emite esa misma factura con los pagos aplicados.

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/ventas/cuentas?estado=&texto=` | Cuentas (`ABIERTA`, `FACTURADA`, `ANULADA`) con total, pagado y lo que falta |
| POST | `/ventas/cuentas` | Abre la cuenta del cliente (`{cliente}`); si ya tiene una abierta devuelve esa |
| GET | `/ventas/cuentas/{codigo}` | Cuenta con sus trabajos (fecha y linea) y sus pagos, cada uno con el saldo antes y despues |
| POST | `/ventas/cuentas/{codigo}/trabajos` | Agrega trabajos (`{lineas, autorizacion}`) |
| DELETE | `/ventas/cuentas/{codigo}/trabajos/{orden}` | Quita un trabajo; el material vuelve |
| POST | `/ventas/cuentas/{codigo}/abonos` | Registra un pago (`{medios}`) |
| POST | `/ventas/cuentas/{codigo}/facturar` | Pasa a factura (`{vencimiento}` opcional) |
| POST | `/ventas/cuentas/{codigo}/anular` | Anula: el material vuelve y los pagos quedan a favor del cliente |

### Precios

El precio del producto es de referencia y se ajusta en cada linea. Venderlo por debajo del costo o con mas rebaja que `rebajaMaxima` (Empresa → Configuracion) exige `ventas:precio:autorizar`; el costo y la ganancia se ven con `ventas:costo:ver`.

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/ventas/reglas-precio` | Rebaja maxima y si quien vende ve costos o autoriza |
| POST | `/ventas/autorizaciones` | Quien puede autorizar escribe `correo` y `contrasena` en la pantalla de quien vende (se valida como un inicio de sesion, con bloqueo por intentos). Devuelve una `autorizacion` de un solo uso que vence en 15 minutos |

Numeraciones (`/api/v1/empresa/numeraciones`): `GET` lista prefijo, numero siguiente, digitos (minimo 4) y como saldra; `PUT /{codigo}` los cambia (con el mismo prefijo el numero solo avanza; las de resolucion DIAN no se cambian).

Documentos impresos (`/api/v1/empresa/documentos`): `GET` devuelve lo que necesita un documento (datos de la empresa, logo, membrete, diseno `CLASICO`, `FRANJA` o `LINEA`, mensaje al pie y tamano de impresion); `PUT` lo cambia; `POST` o `DELETE` en `/membrete/encabezado` y `/membrete/pie` suben o quitan las imagenes del membrete.

Notificaciones (`/api/v1/notificaciones`): `GET` trae las ultimas 20 y cuantas faltan por leer; `POST /leidas` las marca. Cada venta o cotizacion avisa a quienes ven las ventas de todos.

## Cartera (`/api/v1/cartera`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/cartera/edades?texto=` | Lo que debe cada cliente por antiguedad (al dia, 1-30, 31-60, 61-90, mas de 90) con totales y saldo a favor |
| GET | `/cartera/clientes/{codigo}` | Estado de cuenta: cliente, facturado, pagado, debe, vencido, saldo a favor, facturas y recibos |
| POST | `/cartera/clientes/{codigo}/saldo-favor/usar` | Usa el saldo a favor en una factura (`{factura, valor}`) |
| POST | `/cartera/clientes/{codigo}/saldo-favor/devolver` | Devuelve el saldo a favor por un comprobante de egreso (`{valor, cuenta, medio}`) |
| GET, POST | `/cartera/recibos` | Recibos de caja y anticipos. Al registrar: `cliente`, `anticipo`, `medios` (`medio`, `valor`, `cuenta`, `referencia`) y `facturas` (`factura`, `valor`); sin facturas se aplica a las mas antiguas y lo que sobre queda a favor |
| GET | `/cartera/recibos/{codigo}` | Recibo con sus medios y las facturas que pago; cada factura (y el pago de una cuenta abierta) trae `saldoAntes` y `saldoDespues` guardados al registrarlo: con saldo fue un abono, en cero fue el pago total |
| POST | `/cartera/recibos/{codigo}/anular` | Anula el recibo: las facturas vuelven a deber y el dinero sale de la caja o banco |
| POST | `/ventas/{codigo}/notas` | Nota credito o debito (`tipo`, `concepto`, `motivo`, `devuelveInventario`, `lineas` de la factura o con valor libre) |

Al consultar las notificaciones se revisan las facturas que llevan mas de 30 dias sin pagos y se avisa una vez cada 30 dias a quienes ven las ventas de todos.

## Gastos, otros ingresos, traslados y flujo de caja (`/api/v1/tesoreria`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/tesoreria/movimientos?tipo=&texto=&desde=&hasta=&pagina=` | Gastos, otros ingresos y traslados (`tipo`: `GASTO`, `INGRESO` o `TRASLADO`) |
| POST | `/tesoreria/gastos` | Gasto con su concepto (`concepto`, `valor`, `cuenta`, `medio`, `proveedor` opcional, `descripcion`, `fecha`, `referencia`) |
| POST | `/tesoreria/ingresos` | Otro ingreso (no ventas ni abonos): `concepto`, `valor`, `cuenta`, `medio`, `tercero`, `descripcion`, `fecha` |
| POST | `/tesoreria/traslados` | Traslado entre cajas y bancos (`origen`, `destino`, `valor`, `medio`); no es ingreso ni gasto |
| POST | `/tesoreria/movimientos/{tipo}/{codigo}/anular` | Anula el movimiento (`{motivo}`) y reversa el dinero |

Desperdicio (`/api/v1/inventario/desperdicios`): `GET ?desde=&hasta=` lista; `POST` registra (`item`, `cantidad`, `en`, `fecha` opcional, `motivo`) y sale del inventario a su costo como perdida por desperdicio, sin trabajo ni cliente; `POST /{codigo}/anular` devuelve el material.
| GET | `/tesoreria/flujo?desde=&hasta=` | Saldo al empezar y al terminar, entradas y salidas por concepto sin traslados, y facturado, cobrado y por cobrar del periodo |

## Reportes y tablero (`/api/v1/reportes`)

| Metodo | Ruta | Uso |
|---|---|---|
| GET | `/reportes/tablero` | Tablero de inicio: vendido hoy, facturado, cobrado, gastos y perdida por desperdicio del mes, estado de hoy (dinero, nos deben, debemos, inventario), ventas por semana, ventas frente a compras y gastos por mes, gastos por categoria y mas vendidos |
| GET | `/reportes` | Informes disponibles |
| GET | `/reportes/{nombre}?desde=&hasta=` | Informe con columnas, filas y totales: `finanzas`, `flujo-caja`, `gastos-por-concepto`, `ventas`, `ventas-por-vendedor`, `productos-mas-vendidos` (piezas y material gastado en productos por medida; servicios libres con el costo de su material), `cartera`, `trabajos-por-facturar`, `compras-por-proveedor`, `inventario`, `desperdicio`; `finanzas` incluye la perdida por desperdicio del periodo |
| GET | `/reportes/{nombre}/excel?desde=&hasta=` | El mismo informe en Excel (.xlsx) |

Sin fechas, los informes toman el mes actual; el periodo maximo es un año. El PDF se genera desde el navegador con la pagina de impresion del front.
