# World Clock

A simple world clock application that displays the current time in various cities around the world.
It uses open-meteo to find city coordinates and a bundled offline world map (rendered from Natural
Earth data) to display each city's location. It uses Kastro to calculate current day/night for
each city.

Built with Kotlin Multiplatform + Compose Multiplatform, targeting Android and iOS.
See [ARCHITECTURE.md](ARCHITECTURE.md) for the module layout.

## Building

Android:

```sh
./gradlew :app-android:assembleDebug
```

iOS (requires [XcodeGen](https://github.com/yonaskolb/XcodeGen)):

```sh
cd app-ios && xcodegen generate && open WorldClock.xcodeproj
```

Tests:

```sh
./gradlew :domain:jvmTest :data:jvmTest :ui:testAndroidHostTest
```

## Design

Shamelessly uses the awesome design by Omar Faizan, which can be found 
[here](https://www.behance.net/gallery/81438769/World-Clock-App) and
[here](https://dribbble.com/shots/6559878-World-Clock-App-Kit).

<img width="40%" src="https://github.com/user-attachments/assets/41ae2544-55d8-4ee0-a576-1ca5b27dfe1f" />
<img width="40%" src="https://github.com/user-attachments/assets/236056d8-4761-45f8-a03a-553ad6e2ea10" />


## APIs

### City Geocoding API here

https://geocoding-api.open-meteo.com/v1/search?name=Ber&count=5&language=en&format=json

This returns a JSON response with city information, including latitude, longitude, timezone,
and administrative divisions:

```json
{
  "results": [
    {
      "name": "Berlin",
      "country": "Germany",
      "latitude": 52.52,
      "longitude": 13.405,
      "timezone": "Europe/Berlin",
      "admin1": "State of Berlin",
      "admin2": "Berlin, Stadt",
      "admin3": "Berlin"
    }
  ]
}
```

### World map

The map thumbnail shown for each search result is rendered fully offline — no API, no access
token. `WorldMapThumbnail` (in the `ui` module) crops a bundled Web Mercator world image
around the city and draws a pin on it.

The bundled images (`world_map.png` and `world_map_timezones.png` in
`ui/src/commonMain/composeResources/drawable/`) are white-on-transparent masks — land polygons
and timezone boundary lines — generated from public-domain
[Natural Earth](https://www.naturalearthdata.com/) data. Colors are applied at draw time from
the app theme, so restyling never requires regenerating the images. If the world changes
(a new island, a redrawn coastline, a moved timezone boundary), regenerate them at release
time with:

```sh
pip install pillow   # one-time
python3 scripts/generate_world_map.py
```

Clock arithmetic itself never needs a regen — UTC offsets and DST rules come from the
platform's tzdata via kotlinx-datetime; the bundled lines are cosmetic.

### Sun position API

https://github.com/yoxjames/Kastro

## TODO

* Use GeoKJSON to calculate distance two points in the database
* Add more info to each city:
  * Day/Night timeline
  * 9am/5pm timeline
  * Info for contacts in each city

## Releases

See [RELEASES.md](RELEASES.md) for making a release.
