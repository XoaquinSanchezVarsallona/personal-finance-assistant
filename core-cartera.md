# Core de cartera en Kotlin

## Plan acordado

El primer corte reconstruye cuánto efectivo y cuántas unidades tenía una cartera en una fecha determinada. La cartera empieza vacía y el libro de movimientos es la fuente de los saldos. Este corte forma parte del [plan de producto](plan.md).

1. Separar el perfil de riesgo del usuario de los movimientos de cartera. Reemplazar `UserStock` y `Liquidity` por operaciones registradas y saldos calculados.
2. Registrar compras y ventas con comisión, aportes, retiros, dividendos netos y gastos. Usar `BigDecimal` para los importes y las cantidades, `LocalDate` para la fecha operativa y un `UUID` interno para cada instrumento negociable.
3. Reconstruir el historial por fecha y por orden de registro dentro de cada día. Validar duplicados, fondos y tenencias antes de aceptar una operación, incluida una carga retroactiva que afecte movimientos posteriores.
4. Verificar la conciliación de una compra y una venta parcial, los cortes históricos y la independencia de los saldos en ARS y USD.

## Implementación

| Tipo | Responsabilidad |
| --- | --- |
| `User` | Identidad (`UUID`) y perfil de riesgo (`Risk`). [Código](app/src/main/kotlin/personal/finance/assistant/core/User.kt) |
| `PortfolioMovement.Trade` | Compra o venta con instrumento, cantidad, precio unitario, moneda y comisión opcional, que por defecto es cero. [Código](app/src/main/kotlin/personal/finance/assistant/core/PortfolioMovement.kt) |
| `PortfolioMovement.Cash` | Aporte, retiro, dividendo neto o gasto en una moneda. [Código](app/src/main/kotlin/personal/finance/assistant/core/PortfolioMovement.kt) |
| `Portfolio` y `PortfolioSnapshot` | Libro en memoria asociado por `userId` y resultado calculado para un corte. [Código](app/src/main/kotlin/personal/finance/assistant/core/Portfolio.kt) |

- `record(movement)` ordena y reconstruye una copia del historial antes de publicarla. Una compra suma unidades y debita `cantidad × precio + comisión`. Una venta resta unidades y acredita `cantidad × precio − comisión`. Cada movimiento modifica la caja de su propia moneda.
- La cantidad, el precio y el importe de un movimiento de caja deben ser positivos. La comisión debe ser mayor o igual a cero. Las validaciones rechazan con `IllegalArgumentException` los datos inválidos, los IDs repetidos y los movimientos que dejarían caja o tenencias negativas. Un rechazo conserva el historial anterior.
- `movements()` devuelve los movimientos registrados en orden cronológico. `snapshot(asOf)` incluye el día del corte y devuelve `cashByCurrency` y `quantityByInstrument`. Conserva en caja las monedas con saldo cero y omite las posiciones cerradas.

## Verificación

Con JDK 17, `./gradlew :app:test :app:spotlessCheck` pasó con 9 pruebas. Ocho cubren la cartera, incluidas cantidades fraccionarias, movimientos de caja, duplicados, operaciones inválidas, registros retroactivos y el orden dentro del día. [Pruebas de cartera](app/src/test/kotlin/personal/finance/assistant/core/PortfolioTest.kt)

| Movimiento de referencia | Caja USD | Unidades |
| --- | ---: | ---: |
| Aporte de USD 1.000 | 1.000 | 0 |
| Compra de 5 a USD 100 con USD 2 de comisión | 498 | 5 |
| Venta de 2 a USD 120 con USD 1 de comisión | 737 | 3 |

El mismo caso carga ARS 5.000 y verifica que ese saldo se conserva durante las operaciones en USD.

## Límites y próximas etapas

- Cada escritura reconstruye todo el historial. Revisar ese costo al incorporar importaciones masivas. El historial vive en memoria y se pierde al cerrar el proceso.
- La persistencia, la conversión de monedas y la valoración corresponden a etapas posteriores. Para la valoración, definir cotizaciones con instrumento interno, moneda, fecha y fuente. Calcular el crecimiento a partir de esas observaciones.
- Los contratos de cotizaciones, informes e IA son borradores de integración. Los batch podrán alimentar datos normalizados con fecha, fuente y cobertura. La API y la IA podrán consumir resultados del core y señalar qué evidencia falta.
