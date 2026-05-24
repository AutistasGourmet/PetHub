# Plan de Implementación - Mostrar Contadores Siempre en Matches

Este plan detalla los cambios necesarios para que la pantalla de `Matches` muestre siempre los contadores de "Solicitudes" y "Matches", independientemente de si el valor es cero o mayor.

## Cambios Propuestos

### UI Features - Matches

Se modificará el componente `MatchesScreenContent` para eliminar la validación condicional que oculta los contadores cuando las listas están vacías.

#### [MatchesScreen.kt](file:///C:/Users/sergc/AndroidStudioProjects/PetHub/app/src/main/java/com/autistasgourmet/pethub/ui/features/matches/MatchesScreen.kt)

- Eliminar las condiciones `if (uiState.requests.isNotEmpty())` y `if (uiState.confirmedMatches.isNotEmpty())` en las pestañas del `TabRow`.
- Asegurar que el `BadgeBox` reciba siempre el tamaño de la lista correspondiente.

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

## Plan de Verificación

### Verificación Manual
- Abrir la aplicación en la pantalla de Matches.
- Observar que ambas pestañas ("Solicitudes" y "Matches") muestran un contador (por ejemplo, "0").
- Realizar acciones que cambien estos contadores (si es posible en el entorno actual) para asegurar que se actualizan correctamente.
- Verificar visualmente que el espaciado y el estilo del contador "0" sean consistentes con el diseño.
