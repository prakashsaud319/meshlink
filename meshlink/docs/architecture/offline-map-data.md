# Offline map source and status

Status: **MapLibre canvas integrated; no rendered geographic package or downloadable region exists yet.** The Map tab intentionally displays an empty background and a clear missing-data notice. Its camera is set to an approximate Bhimdattanagar/Mahendranagar development viewport. Camera placement is not a claim that roads, facilities, boundaries or current resource availability have been verified.

## Candidate source

The [Geofabrik Nepal extract](https://download.geofabrik.de/asia/nepal.html) is OpenStreetMap data under the [ODbL](https://www.openstreetmap.org/copyright). On 2026-12-12 the `nepal-latest.osm.pbf` source reported 415,478,193 bytes and last modification 2026-12-12 00:05:32 GMT. A resumable local BITS download named `MeshLink Nepal OSM source` has been started into ignored `.tools/map-data/`. This raw country extract is **not** a MapLibre tile package and is not installed in the app. Do not present its metadata as map freshness until a particular derived region package is generated and verified. Derivation must retain source attribution, source date, bounds, zoom range, generation time, package hash and ODbL notice.

The [OSM public raster tile service policy](https://operations.osmfoundation.org/policies/tiles/) prohibits offline prefetch/bulk downloads from `tile.openstreetmap.org`. MeshLink must generate a local vector package from the licensed extract or use a provider whose terms expressly permit offline downloads. Do not wire the OfflineManager to the public tile server.

## Required implementation before a map region can be offered

1. Verify the completed extract and crop a bounded Mahendranagar/Kanchanpur development area using a pinned extraction tool. Generate and validate a MapLibre-compatible vector tile package and a matching local style/fonts/sprites, keeping OSM attribution visible.
2. Define and test package metadata, content hash, installation, resume/pause/delete, storage budget, upgrade and data freshness. A map package is available only after checksum verification and complete installation.
3. Persist user-created landmarks locally with explicit selection and deletion. Keep precise location access and sharing off by default; an approximate choice or manual landmark must never silently attach coordinates to a message.
4. Store community resources only from identified sources with observation time, attribution and separate verified/unverified status. No official status is inferred from OSM points of interest. Integrate map selections with check-in/assistance only after those workflows have real persistence and consent handling.
5. Test rendering and navigation without internet on small/large/landscape devices. Record actual source date and physical-device results in PROJECT_STATUS.md.
