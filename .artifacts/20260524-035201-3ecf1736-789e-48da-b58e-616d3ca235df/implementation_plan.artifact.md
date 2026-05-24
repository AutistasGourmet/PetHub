# Plan de Implementación: Corrección Definitiva de Chat UI y Previsualización

Este plan corrige los problemas de la barra superior que se oculta y el comportamiento del teclado en el chat, integrándolo con la navegación global de la app.

## Cambios Propuestos

### Navegación Global y MainActivity

El problema principal es que `ChatScreen` tiene su propio `Scaffold` que choca con el de `MainActivity`. La solución es usar la `AppTopBar` global también para el chat.

#### [MainActivity.kt](file:///C:/Users/sergc/AndroidStudioProjects/PetHub/app/src/main/java/com/autistasgourmet/pethub/MainActivity.kt)
- Modificar la lógica de `currentTitle` para obtener el nombre del usuario y la mascota cuando se esté en la ruta `Chat`.
- Habilitar `showTopBar` para la ruta `Chat`.
- Personalizar la `AppTopBar` en el `Scaffold` global cuando el destino sea el chat, para mostrar la foto y el subtítulo de la mascota.

---

### Característica de Chat (UI)

#### [ChatScreen.kt](file:///C:/Users/sergc/AndroidStudioProjects/PetHub/app/src/main/java/com/autistasgourmet/pethub/ui/features/chat/ChatScreen.kt)
- **Eliminar Scaffold**: La pantalla ahora será un simple `Column` que recibe el padding del `Scaffold` global.
- **TopAppBar**: Se elimina de este archivo, ya que `MainActivity` la proveerá.
- **Manejo de Teclado**:
    - Se usará `Modifier.imePadding()` en el `Column` que contiene la lista y el input.
    - Se asegurará de que la `LazyColumn` ocupe el espacio restante (`weight(1f)`) para que el input "flote" sobre el teclado.

---

### Previsualización de Mensajes (Ya implementado, se mantiene)

Se mantiene la lógica de `lastSenderId` y nombres dinámicos en la lista de matches.

## Plan de Verificación

### Pruebas Manuales
1.  **Consistencia de Barra Superior**: Abrir el chat y verificar que la barra superior tenga el mismo estilo que el resto de la app (pero con la info del chat) y que **no se mueva** al abrir el teclado ni al hacer scroll.
2.  **Teclado**: Verificar que el campo de texto de mensajes suba pegado al teclado y que no haya espacios en blanco debajo.
3.  **Matches**: Verificar que aparezca "Tú: [mensaje]" o "[Nombre]: [mensaje]" correctamente.
