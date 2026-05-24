# Resumen de Cambios - Contadores Siempre Visibles en Matches

Se ha modificado la pantalla de `Matches` para que los contadores de las pestañas "Solicitudes" y "Matches" se muestren siempre, incluso cuando su valor es cero. Anteriormente, estos solo aparecían si había elementos en las listas correspondientes.

## Cambios Realizados

### UI Features - Matches

#### [MatchesScreen.kt](file:///C:/Users/sergc/AndroidStudioProjects/PetHub/app/src/main/java/com/autistasgourmet/pethub/ui/features/matches/MatchesScreen.kt)

Se eliminaron las validaciones `if (uiState.requests.isNotEmpty())` y `if (uiState.confirmedMatches.isNotEmpty())` dentro del `TabRow`.

```diff
-                        if (uiState.requests.isNotEmpty()) {
-                            Spacer(modifier = Modifier.width(4.dp))
-                            BadgeBox(count = uiState.requests.size)
-                        }
+                        Spacer(modifier = Modifier.width(4.dp))
+                        BadgeBox(count = uiState.requests.size)
...
-                        if (uiState.confirmedMatches.isNotEmpty()) {
-                            Spacer(modifier = Modifier.width(4.dp))
-                            BadgeBox(count = uiState.confirmedMatches.size)
-                        }
+                        Spacer(modifier = Modifier.width(4.dp))
+                        BadgeBox(count = uiState.confirmedMatches.size)
```

## Verificación Realizada

- **Análisis Estático**: Se verificó que el archivo `MatchesScreen.kt` no tiene errores de compilación tras los cambios.
- **Lógica de UI**: Se confirmó que el componente `BadgeBox` ahora recibe directamente el tamaño de las listas `requests` y `confirmedMatches` del `uiState`, asegurando que si la lista está vacía, se muestre un "0".
