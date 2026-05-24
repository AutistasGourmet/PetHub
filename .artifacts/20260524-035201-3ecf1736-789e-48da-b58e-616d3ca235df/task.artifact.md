# Tareas de Mejora de Chat y Matches

- [ ] Actualizar Modelos de Datos y Mappers
	- [ ] Modificar `Match.kt` y `MatchDto.kt` para incluir `ownerName` y `lastSenderId`
	- [ ] Actualizar mappers en `Mappers.kt`
- [ ] Actualizar Lógica de Negocio y Datos
	- [ ] Actualizar `ChatRepositoryImpl.sendMessage` para guardar `lastSenderId`
	- [ ] Actualizar `RespondToInterestUseCase` para guardar `ownerName`
- [ ] Refactorizar UI de `ChatScreen.kt`
	- [ ] Simplificar `TopAppBar` y `Scaffold`
	- [ ] Mover `ChatInput` al contenido y aplicar `imePadding` correctamente
- [ ] Mejorar Previsualización en `MatchesScreen.kt`
	- [ ] Actualizar `MatchesViewModel` para procesar nombres y remitentes
	- [ ] Actualizar `ConfirmedMatchItem` para mostrar prefijos ("Tú: ", etc.)
- [ ] Verificación y Pruebas
	- [ ] Verificar comportamiento del teclado en Chat
	- [ ] Verificar previsualización de mensajes en Matches
