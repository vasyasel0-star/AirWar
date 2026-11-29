# NOTICE - авторство / Authorship

AirWar - Copyright (C) 2026 stx-mods (Modrinth: stx-mods).
Основан на **Project AirSystem** - Copyright (C) RBXLU, GPL-3.0-or-later.
AirWar - глубокая переработка оригинала: новые дроны и модели, система сброса, FPV-режимы полёта, геймпад и клавиши, 
РЭБ/«Чуйка», AirLock, совместимость с SuperbWarfare и TACZ, порт на Forge 1.20.1 и многое другое.

Весь проект распространяется на условиях **GNU GPL v3.0 или более поздней** (см. `LICENSE`). 
Исходный код доступен вместе с каждым релизом. Mojang EULA действует поверх лицензии: мод нельзя продавать.

## Пакеты

- `com.rbxlu.airsystem` - файлы оригинала Project AirSystem (часть изменена stx-mods, см. заголовки).
- `com.stxmods.airwar` - новый код stx-mods (та же структура подпакетов: `client`, `content`, `util`, `network`, `worldgen`, `chuika` и т.д.).
- `com.airsbw` - AirLock (stx-mods).


## Системы и ресурсы stx-mods (по словам автора, подтверждено сравнением с оригиналом)

### Системы и код
| Система | Статус | Где в коде |
|---|---|---|
| Полёт FPV-дронов, акро мышью (`MouseAcro`, `AcroQuat`, `AcroNet`, `FlightMode`) | stx-mods | `client/`, `util/` в `com.stxmods.airwar` |
| Геймпад (`Pad*`), клавиши и их экран (`KeyBinds`, `KeyBindScreen`) | stx-mods | `client/` |
| Тема интерфейса (`Theme`, `ColorScreen`) | stx-mods | `client/` |
| «Чуйка» и РЭБ-глушилка | stx-mods | `chuika/` |
| AirLock (Alt + мышь) | stx-mods | пакет `com.airsbw` |
| Совместимость с SuperbWarfare (`SbwCompat`) | stx-mods | `util/` |
| TACZ: учёт попаданий пуль по БПЛА (`TaczCompat`, `DroneKill`) | оригинал RBXLU + переработка stx-mods | `util/` |
| Сбитие дронов (`DroneKill`) | частично оригинал, переработано stx-mods | `util/` |
| Система сброса груза (`CargoStore`), дроны со сбросом | stx-mods | `content/drone/` |
| Пусковая установка (`LauncherBlock`) | stx-mods | `content/drone/` |
| Верстак сборки (`content/assembly/*`) | stx-mods (по словам автора, частично на основе оригинала) | `content/assembly/` |
| Пульт управления (`RemoteControlItem`, экран, модель) | оригинал RBXLU, ~90% изменено stx-mods | `content/item/`, `client/screen/` |
| Полёт и физика (`DroneFlight`, `AutoPilot`, `Lift`) | оригинал RBXLU + изменения stx-mods | `content/drone/`, `util/` |
| FreeLook | оригинал RBXLU, ~70% заменено stx-mods | `client/` |
| Исправления багов (`*Fix`, `Tweaks` и др.) | stx-mods | по всему проекту |
| Порт на Forge 1.20.1 | stx-mods | папка `forge-1.20.1/` |
| Радар, сирены (звуки - stx-mods), карта, эффекты взрывов и попаданий | оригинал RBXLU | `content/radar/`, `content/alarm/`, `client/handler/` |

### Дроны
- Оригинал: 31 дрон. AirWar: 40.
- Новые дроны stx-mods: `BABA_YAGA`, `CARGO`, `GARPIYA_A1`, `GERAN_2`, `GERAN_3`, `GERBERA`, `PALIANYTSIA`, `QUEEN_HORNET`, `STRIZH`.
- Модели, текстуры и иконки всех дронов оригинала заменены stx-mods; остались только названия.

### Ресурсы (NeoForge 1.21.1, сравнение файлов с оригиналом)
| Тип | Новые | Изменённые | Без изменений |
|---|---|---|---|
| Текстуры дронов | 9 | 32 | 0 |
| Текстуры предметов | 16 | 43 | 0 |
| Текстуры блоков | 18 | 9 | 1 (`drone_net.png`) |
| Текстуры интерфейса | 4 | 0 | 0 |
| JSON-модели | 45 | 55 | 0 |
| Звуки | 28 | 8 | 10 (оригинал RBXLU) |

### Удалено из оригинала
Зенитные установки Gepard, Slinger, Terrahawk Paladin и MANTIS.

## Authorship summary (English)
Original: Project AirSystem by RBXLU (radar, sirens, map, impact effects, drone flight base). stx-mods: 9 new drones, all drone models/textures/icons, cargo-drop system, launcher, assembly bench, FPV flight modes and mouse acro, gamepad and key bindings, UI theme, jammer ("Chuika"), AirLock, SuperbWarfare compatibility, reworked drone-kill and TACZ hit handling, new sounds, bug fixes, and the Forge 1.20.1 port.

## Файлы NeoForge 1.21.1 (Forge 1.20.1 - тот же состав)
Оригинал без изменений: 10; оригинал + изменения: 85; новые: 120.

### Оригинал RBXLU (почти без изменений)

- `com/rbxlu/airsystem/client/ClientHooks.java`
- `com/rbxlu/airsystem/client/ClientTelemetry.java`
- `com/rbxlu/airsystem/client/handler/PendingFeed.java`
- `com/rbxlu/airsystem/client/handler/ScreenShakeHandler.java`
- `com/rbxlu/airsystem/client/handler/TracerRenderer.java`
- `com/rbxlu/airsystem/client/model/AerialBombModel.java`
- `com/rbxlu/airsystem/content/drone/DroneState.java`
- `com/rbxlu/airsystem/content/drone/HitZone.java`
- `com/rbxlu/airsystem/registry/ModBlockEntities.java`
- `com/rbxlu/airsystem/registry/ModDataComponents.java`

### Оригинал RBXLU + изменения stx-mods

- `com/rbxlu/airsystem/AirSystem.java`
- `com/rbxlu/airsystem/client/AirSystemClient.java`
- `com/rbxlu/airsystem/client/ClientDroneStore.java`
- `com/rbxlu/airsystem/client/ClientPayloadHandler.java`
- `com/rbxlu/airsystem/client/handler/AlarmHud.java`
- `com/rbxlu/airsystem/client/handler/BlastOverlay.java`
- `com/rbxlu/airsystem/client/handler/ImpactVisuals.java`
- `com/rbxlu/airsystem/client/model/DroneLayers.java`
- `com/rbxlu/airsystem/client/model/DroneModel.java`
- `com/rbxlu/airsystem/client/model/ModModelLayers.java`
- `com/rbxlu/airsystem/client/model/RadarLayers.java`
- `com/rbxlu/airsystem/client/renderer/DroneBlockRenderer.java`
- `com/rbxlu/airsystem/client/renderer/DroneFlightRenderer.java`
- `com/rbxlu/airsystem/client/renderer/RadarRenderer.java`
- `com/rbxlu/airsystem/client/screen/DroneFeedScreen.java`
- `com/rbxlu/airsystem/client/screen/RadarScreen.java`
- `com/rbxlu/airsystem/client/screen/RemoteControlScreen.java`
- `com/rbxlu/airsystem/client/screen/WorldMapScreen.java`
- `com/rbxlu/airsystem/client/sound/DroneEngineSound.java`
- `com/rbxlu/airsystem/command/AirSystemCommands.java`
- `com/rbxlu/airsystem/content/alarm/AirRaidSirenBlock.java`
- `com/rbxlu/airsystem/content/alarm/AirRaidSirenBlockEntity.java`
- `com/rbxlu/airsystem/content/alarm/AlarmButtonBlock.java`
- `com/rbxlu/airsystem/content/alarm/AlarmButtonBlockEntity.java`
- `com/rbxlu/airsystem/content/drone/DroneBlock.java`
- `com/rbxlu/airsystem/content/drone/DroneBlockEntity.java`
- `com/rbxlu/airsystem/content/drone/DroneFlight.java`
- `com/rbxlu/airsystem/content/drone/DroneFlightManager.java`
- `com/rbxlu/airsystem/content/drone/DroneKind.java`
- `com/rbxlu/airsystem/content/drone/Munition.java`
- `com/rbxlu/airsystem/content/item/DroneItem.java`
- `com/rbxlu/airsystem/content/item/LinkingCableItem.java`
- `com/rbxlu/airsystem/content/item/RemoteControlItem.java`
- `com/rbxlu/airsystem/content/item/WorldMapItem.java`
- `com/rbxlu/airsystem/content/net/DroneNetBlock.java`
- `com/rbxlu/airsystem/content/net/NetMountBlock.java`
- `com/rbxlu/airsystem/content/radar/RadarBlock.java`
- `com/rbxlu/airsystem/content/radar/RadarBlockEntity.java`
- `com/rbxlu/airsystem/content/radar/RadarContact.java`
- `com/rbxlu/airsystem/content/radar/RadarScreenBlock.java`
- `com/rbxlu/airsystem/content/radar/RadarScreenBlockEntity.java`
- `com/rbxlu/airsystem/network/ModNetwork.java`
- `com/rbxlu/airsystem/network/ServerPayloadHandler.java`
- `com/rbxlu/airsystem/network/payload/AlarmPayload.java`
- `com/rbxlu/airsystem/network/payload/DroneCommandPayload.java`
- `com/rbxlu/airsystem/network/payload/DroneFeedPayload.java`
- `com/rbxlu/airsystem/network/payload/DroneInputPayload.java`
- `com/rbxlu/airsystem/network/payload/DroneRemovePayload.java`
- `com/rbxlu/airsystem/network/payload/DroneSyncPayload.java`
- `com/rbxlu/airsystem/network/payload/DroneTelemetryPayload.java`
- `com/rbxlu/airsystem/network/payload/ImpactPayload.java`
- `com/rbxlu/airsystem/network/payload/RadarContactsPayload.java`
- `com/rbxlu/airsystem/network/payload/RadarQueryPayload.java`
- `com/rbxlu/airsystem/network/payload/RemoteActionPayload.java`
- `com/rbxlu/airsystem/network/payload/TracerPayload.java`
- `com/rbxlu/airsystem/registry/ModBlocks.java`
- `com/rbxlu/airsystem/registry/ModCreativeTabs.java`
- `com/rbxlu/airsystem/registry/ModEntities.java`
- `com/rbxlu/airsystem/registry/ModItems.java`
- `com/rbxlu/airsystem/registry/ModSounds.java`
- `com/rbxlu/airsystem/registry/ModTags.java`
- `com/rbxlu/airsystem/util/AirSystemConfig.java`
- `com/rbxlu/airsystem/util/ChunkForcing.java`
- `com/rbxlu/airsystem/util/DroneFeedSessions.java`
- `com/rbxlu/airsystem/util/ImpactEffects.java`
- `com/rbxlu/airsystem/util/TaczCompat.java`
- `com/stxmods/airwar/client/FreeLook.java`
- `com/stxmods/airwar/client/FreeLookAssist.java`
- `com/stxmods/airwar/client/FreeLookFix.java`
- `com/stxmods/airwar/client/FreeLookLead.java`
- `com/stxmods/airwar/client/FreeLookLog.java`
- `com/stxmods/airwar/content/assembly/AssemblyBenchBlock.java`
- `com/stxmods/airwar/content/assembly/AssemblyBenchBlockEntity.java`
- `com/stxmods/airwar/content/assembly/AssemblyMenu.java`
- `com/stxmods/airwar/content/assembly/AssemblyRecipes.java`
- `com/stxmods/airwar/content/assembly/DroneFuel.java`
- `com/stxmods/airwar/content/assembly/DroneParts.java`
- `com/stxmods/airwar/content/drone/CargoStore.java`
- `com/stxmods/airwar/util/AutoPilot.java`
- `com/stxmods/airwar/util/DroneKill.java`
- `com/stxmods/airwar/util/RadarStation.java`
- `com/stxmods/airwar/worldgen/RuinedWorld.java`
- `com/stxmods/airwar/worldgen/Settlement.java`
- `com/stxmods/airwar/worldgen/SettlementBuilder.java`
- `com/stxmods/airwar/worldgen/SettlementLife.java`

### Новые файлы stx-mods

- `com/airsbw/AirLock.java`
- `com/airsbw/AirLockMod.java`
- `com/airsbw/AirLockPlace.java`
- `com/stxmods/airwar/Merged.java`
- `com/stxmods/airwar/chuika/ChuikaClient.java`
- `com/stxmods/airwar/chuika/ChuikaExitPayload.java`
- `com/stxmods/airwar/chuika/ChuikaItem.java`
- `com/stxmods/airwar/chuika/ChuikaMod.java`
- `com/stxmods/airwar/chuika/Collide.java`
- `com/stxmods/airwar/chuika/JamClient.java`
- `com/stxmods/airwar/chuika/JamData.java`
- `com/stxmods/airwar/chuika/JamFx.java`
- `com/stxmods/airwar/chuika/JamMod.java`
- `com/stxmods/airwar/chuika/JamOrigin.java`
- `com/stxmods/airwar/chuika/JamPanel.java`
- `com/stxmods/airwar/chuika/JamPayload.java`
- `com/stxmods/airwar/chuika/JamState.java`
- `com/stxmods/airwar/chuika/JammerBlock.java`
- `com/stxmods/airwar/chuika/Noise.java`
- `com/stxmods/airwar/chuika/SwitchPayload.java`
- `com/stxmods/airwar/chuika/ThermalLayer.java`
- `com/stxmods/airwar/chuika/ThermalLayers.java`
- `com/stxmods/airwar/client/AcroSettings.java`
- `com/stxmods/airwar/client/AirSystemClientConfig.java`
- `com/stxmods/airwar/client/AirWarHub.java`
- `com/stxmods/airwar/client/ArcadeBank.java`
- `com/stxmods/airwar/client/CamClear.java`
- `com/stxmods/airwar/client/ColorScreen.java`
- `com/stxmods/airwar/client/CompassHud.java`
- `com/stxmods/airwar/client/ConfigScreenHook.java`
- `com/stxmods/airwar/client/FeedCam.java`
- `com/stxmods/airwar/client/FeedCamExt.java`
- `com/stxmods/airwar/client/FeedCamFix.java`
- `com/stxmods/airwar/client/FeedUi.java`
- `com/stxmods/airwar/client/FeedZoom.java`
- `com/stxmods/airwar/client/FlightMode.java`
- `com/stxmods/airwar/client/HornetClient.java`
- `com/stxmods/airwar/client/KeyBindScreen.java`
- `com/stxmods/airwar/client/KeyBinds.java`
- `com/stxmods/airwar/client/KeyboardAcroClient.java`
- `com/stxmods/airwar/client/MapLink.java`
- `com/stxmods/airwar/client/MouseAcro.java`
- `com/stxmods/airwar/client/PadAxis.java`
- `com/stxmods/airwar/client/PadButton.java`
- `com/stxmods/airwar/client/PadInput.java`
- `com/stxmods/airwar/client/PadNames.java`
- `com/stxmods/airwar/client/PadPref.java`
- `com/stxmods/airwar/client/PadScreen.java`
- `com/stxmods/airwar/client/PadSlider.java`
- `com/stxmods/airwar/client/PadTuneScreen.java`
- `com/stxmods/airwar/client/PosSmooth.java`
- `com/stxmods/airwar/client/RemoteExt.java`
- `com/stxmods/airwar/client/SectionHeaders.java`
- `com/stxmods/airwar/client/Spin.java`
- `com/stxmods/airwar/client/Theme.java`
- `com/stxmods/airwar/client/handler/DebrisField.java`
- `com/stxmods/airwar/client/handler/Fireballs.java`
- `com/stxmods/airwar/client/handler/TracerFix.java`
- `com/stxmods/airwar/client/model/AxialSpin.java`
- `com/stxmods/airwar/client/model/BabaYagaModel.java`
- `com/stxmods/airwar/client/model/CargoModel.java`
- `com/stxmods/airwar/client/model/CustomUavModels.java`
- `com/stxmods/airwar/client/model/DebrisModel.java`
- `com/stxmods/airwar/client/model/FpvModels.java`
- `com/stxmods/airwar/client/model/FuseUV.java`
- `com/stxmods/airwar/client/model/GarpiyaModel.java`
- `com/stxmods/airwar/client/model/GeranData.java`
- `com/stxmods/airwar/client/model/GeranModels.java`
- `com/stxmods/airwar/client/model/HqModels.java`
- `com/stxmods/airwar/client/model/LiutyiMesh.java`
- `com/stxmods/airwar/client/model/MavicFix.java`
- `com/stxmods/airwar/client/model/MavicModel.java`
- `com/stxmods/airwar/client/model/NewUavModels.java`
- `com/stxmods/airwar/client/model/PalianytsiaModel.java`
- `com/stxmods/airwar/client/model/PlaneModels.java`
- `com/stxmods/airwar/client/model/QuadModels.java`
- `com/stxmods/airwar/client/model/QueenHornetModel.java`
- `com/stxmods/airwar/client/model/ScoutModel.java`
- `com/stxmods/airwar/client/model/Shahed238Model.java`
- `com/stxmods/airwar/client/model/ShahedScale.java`
- `com/stxmods/airwar/client/model/SmoothFin.java`
- `com/stxmods/airwar/client/model/StrizhModel.java`
- `com/stxmods/airwar/client/model/VampireModel.java`
- `com/stxmods/airwar/client/model/WheelSwap.java`
- `com/stxmods/airwar/client/renderer/OperatorRenderer.java`
- `com/stxmods/airwar/client/renderer/ParachuteRenderer.java`
- `com/stxmods/airwar/client/screen/AssemblyScreen.java`
- `com/stxmods/airwar/client/screen/DronePickScreen.java`
- `com/stxmods/airwar/client/screen/RemoteMapScreen.java`
- `com/stxmods/airwar/client/sound/DroneCamSound.java`
- `com/stxmods/airwar/client/sound/RangedSound.java`
- `com/stxmods/airwar/client/sound/ScaledSound.java`
- `com/stxmods/airwar/client/sound/SoundGroups.java`
- `com/stxmods/airwar/content/drone/DroneFit.java`
- `com/stxmods/airwar/content/drone/LauncherBlock.java`
- `com/stxmods/airwar/content/drone/OperatorEntity.java`
- `com/stxmods/airwar/content/drone/QuadSpec.java`
- `com/stxmods/airwar/content/net/DroneNetRoofBlock.java`
- `com/stxmods/airwar/network/SelectDrone.java`
- `com/stxmods/airwar/network/payload/DebrisPayload.java`
- `com/stxmods/airwar/registry/ModMenus.java`
- `com/stxmods/airwar/registry/NetRoofReg.java`
- `com/stxmods/airwar/registry/SectionMark.java`
- `com/stxmods/airwar/util/AcroNet.java`
- `com/stxmods/airwar/util/AcroQuat.java`
- `com/stxmods/airwar/util/AlarmHide.java`
- `com/stxmods/airwar/util/ArcadeFlight.java`
- `com/stxmods/airwar/util/FlightAssist.java`
- `com/stxmods/airwar/util/HornetGun.java`
- `com/stxmods/airwar/util/HornetImpacts.java`
- `com/stxmods/airwar/util/KeyboardAcro.java`
- `com/stxmods/airwar/util/Lift.java`
- `com/stxmods/airwar/util/NetPlace.java`
- `com/stxmods/airwar/util/NetZone.java`
- `com/stxmods/airwar/util/RC.java`
- `com/stxmods/airwar/util/Salvo.java`
- `com/stxmods/airwar/util/SbwCompat.java`
- `com/stxmods/airwar/util/ScreenAlarm.java`
- `com/stxmods/airwar/util/Tweaks.java`
- `com/stxmods/airwar/util/WAssist.java`

## Ресурсы
Текстуры, модели и звуки оригинала (также GPL-3.0) частично заменены; новые - stx-mods. 
Из оригинала удалены зенитные установки (Gepard, Slinger, Terrahawk, MANTIS).

