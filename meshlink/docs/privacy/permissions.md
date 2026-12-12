# Permission matrix

| Permission | Versions | Reason | Denial behavior |
|---|---|---|---|
| Coarse / fine location | API 26–32 | Nearby discovery on older Android | No session; explain and retry |
| Bluetooth scan/connect/advertise | API 31+ | Discover and connect locally | No session |
| Nearby Wi-Fi devices | API 33+ | Wi-Fi transport/discovery | No session |
| Wi-Fi/network state and internet | Install-time | Nearby local transport support | No cloud upload code |

Request runtime access only after Start and an explanation. No contacts, camera, phone, storage or background location permission. Location services may need enabling on older Android, but coordinates are not read. Bluetooth/Wi-Fi availability and usable Play services are physical prerequisites. API 37 permission changes must be reviewed before target upgrade. No foreground service is used; session stops on backgrounding.
