# Енакиево: Зарядка — Android

Нативное Android-приложение на Kotlin + Jetpack Compose с картой точек, где можно зарядить телефон при отключении электроэнергии.

**Скачать APK:** https://github.com/HeartWolfRemain/enakievo-map/releases/latest

## Возможности

- 37 торговых точек из официального списка.
- Карта osmdroid: OSM, подробная HOT, рельеф OpenTopoMap, спутник Esri и гибрид с подписями.
- Кластеризация меток на малом зуме.
- Поиск по магазину, улице и посёлку.
- Фильтры по районам и «С фото».
- 20 фото-подтверждений внутри приложения (офлайн, в assets).
- Определение местоположения, расстояние до точек и сортировка «Ближе».
- Карточка точки, маршрут через Яндекс.Карты, Google Maps или geo-ссылку.
- Тёмная тема, адаптивная вёрстка, нижняя навигация: Карта / Точки / Фото / Инфо.

## Скриншоты

| Карта | Список | Фото |
|---|---|---|
| ![Карта](screenshots/map.jpg) | ![Список](screenshots/list.jpg) | ![Фото](screenshots/photos.jpg) |

## Сборка

Требования: JDK 17, Android SDK 35, Gradle 8.7 (wrapper в комплекте).

```powershell
cd android/EnakievoCharging
$env:GRADLE_USER_HOME="D:\Android\gradle-home"  # или свой путь
.\gradlew.bat :app:assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`.

Release подписан debug-ключом для установки вне Google Play. Для публикации в магазине замените `signingConfigs.release` на собственный keystore.

## Структура

```
app/src/main/java/com/heartwolfremain/enakievo/
  MainActivity.kt          — навигация, состояние, геолокация, маршруты
  data/Points.kt           — модель и загрузка GeoJSON из assets
  ui/MapScreen.kt          — карта, слои, маркеры, кластеры
  ui/ListScreen.kt         — список и фильтры
  ui/PhotosScreen.kt       — галерея фото
  ui/InfoScreen.kt         — информация и ссылки
  ui/Components.kt         — общие компоненты
  ui/Theme.kt              — тёмная тема
app/src/main/assets/       — points.geojson и 20 фото
```

## Данные

Координаты — геокодирование Яндекс.Карт с проверкой по OSM. Точность — дом/участок, проверяйте на месте. Список адресов — официальное сообщение городского округа Енакиево.
