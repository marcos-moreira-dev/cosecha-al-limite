# Reglas del proyecto — Cosecha al Límite

Estas instrucciones aplican a cualquier persona o agente de IA que modifique este repositorio. Complementan las instrucciones globales del usuario; el propietario del producto es Marcos Moreira y este es un proyecto personal.

## Fuentes de verdad y permiso de cambio

1. **Dominio:** `docs/dominio/DOMINIO.md` versión **1.0.1** es la especificación vigente. Todo cambio de reglas, invariantes, estados, eventos o significado de un caso de uso requiere autorización explícita de Marcos y actualizar también su changelog.
2. **Arquitectura:** `docs/arquitectura/ARQUITECTURA.md` explica capas, patrones y estructuras. Si el código se separa de ella, corregir la implementación o actualizar el documento; nunca dejar ambos contradictorios.
3. **Onboarding:** `docs/operacion/ONBOARDING.md` describe entorno, comandos y verificación.
4. **PDF:** el PDF de dominio es derivado del Markdown; nunca editar el PDF como fuente.
5. No reescribir documentos canónicos, reglas de negocio ni contratos por iniciativa propia. Ante ambigüedad, señalar la contradicción y preguntar antes de convertir una preferencia en política.

## Arquitectura que debe respetarse

- `dominio` es Java puro: sin `javafx.*`, archivos, red, `Random`, `Preferences`, `System.nanoTime()` ni acceso a UI. El tiempo y los datos entran como parámetros.
- `aplicacion` orquesta casos de uso y estructuras de coordinación; no decide reglas de puntaje, victoria o derrota.
- `infraestructura` contiene adaptadores técnicos, entre ellos `RelojDePartida`, autoridad única del tiempo de juego y las pausas. Su uso se concentra en presentación y el punto de arranque; nunca dentro del dominio.
- `presentacion` traduce acciones y eventos; no calcula clima, puntos, condiciones de finalización ni tiempo de juego.
- Reutilizar los componentes existentes antes de crear otros. Una clase nueva debe resolver una necesidad real; no envolver lo que Java ya ofrece.
- No añadir dependencias, patrones o abstracciones sin explicar el problema concreto y obtener acuerdo si cambia el diseño.
- Los nombres en español son deliberados en dominio, aplicación y presentación. Se prefieren nombres explícitos y legibles; los comentarios explican intención, invariantes o decisiones no obvias y citan CU/INV/EVT cuando aporta trazabilidad.

## Reglas vigentes resumidas (manda DOMINIO.md)

- Verde +2, madura +10; maduración a los 2 s; caída a los 6 s; aparición cada 950 ms.
- Meta 500 puntos; derrota a la quinta caída o al agotarse 120 s. El límite de tiempo es inclusivo.
- Dificultad estática y solo dos tipos de manzana.
- Lluvia: 8 % de probabilidad de alternar clima por manzana generada; cada entrada en lluvia adelanta 600 ms la caída de cada manzana afectada, con suelo en su maduración. No cambia maduración ni puntaje.
- `Partida` es dueña del puntaje, caídas, estado, clima y motivo de fin. `Manzana` es dueña de su ciclo de vida y valor. La aplicación no muta contadores de dominio directamente.
- `Manzana.intentarCosechar()` informa solo los puntos propios de la manzana; `Partida.registrarCosecha` suma el total. `ResultadoCosecha` nunca transporta un puntaje acumulado.

## Interfaz y lenguaje

- Todo texto visible habla al jugador de acciones, estado o ayuda. No mostrar nombres de patrones, estructuras de datos, frameworks, capas ni explicaciones de cómo se programó.
- **Identidad personal:** no usar marcas ni referencias de la empresa en la interfaz, «Acerca de», README, logo, documentación de usuario ni metadatos del instalador. El autor visible es Marcos Moreira.
- La pantalla final muestra solo resultado, motivo en lenguaje natural y puntaje; no añadir historial, cuentas ni estadísticas persistentes sin aprobación.
- Modificar textos de UI es distinto de modificar reglas; aun así, mantener consistencia con el tono y la ayuda.

## Verificación mínima antes de dar un cambio por terminado

1. `./scripts/verificar.ps1` o `mvn test` en verde. Las pruebas de dominio/aplicación no deben requerir JavaFX ni esperas reales.
2. Añadir o actualizar pruebas para cada regla, límite o caso de borde modificado.
3. Si cambia la interfaz, ejecutar `mvn javafx:run` y revisar el flujo afectado.
4. Si cambia el dominio, actualizar DOMINIO.md, CHANGELOG-DOMINIO.md, código, pruebas y PDF derivado de forma coherente.
5. No afirmar que algo funciona sin haberlo comprobado; reportar lo no verificado.
6. Si cambia el empaquetado o la versión, ejecutar `./scripts/empaquetar-instalador.ps1` y comprobar el artefacto antes de publicar una release.

## Higiene

- UTF-8 sin BOM, sin dependencias nuevas innecesarias, sin secretos ni credenciales en el repositorio.
- `target/` es generado y no se versiona.
