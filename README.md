# SeriesTrack

SeriesTrack is an Android application built with Jetpack Compose and Material 3. It displays a paginated list of TV shows with search functionality and a detailed view for each show. All data is fetched on demand from the EpisoDate REST API with no local persistence.

## API Notes (Step 0)

Base URL: `https://www.episodate.com/api/`

All six test cases were queried once on 2026-12-21.

### 1. List endpoints (`most-popular?page=1` and `search?q=arrow&page=1`)

- HTTP status: `200`
- Root fields:
  - `total`: integer (observed `30441` on popular, `7` on search `"arrow"`)
  - `page`: integer (`1`)
  - `pages`: integer (`1523` on popular, `1` on search `"arrow"`)
  - `tv_shows`: JSON array of show objects (20 items per page on popular)
- Fields of each item in `tv_shows`:
  - `id`: integer
  - `name`: string
  - `permalink`: string
  - `start_date`: string (`YYYY-MM-DD`), nullable
  - `end_date`: string (`YYYY-MM-DD`) or `null` (observed `null` even on an ended show such as `the-flash`)
  - `country`: string, nullable
  - `network`: string, nullable
  - `status`: string (e.g. `"Running"`, `"Ended"`)
  - `image_thumbnail_path`: string (URL)

### 2. Empty search (`search?q=zzzzzzzzzz12345&page=1`)

- HTTP status: `200`
- Raw response: `{"total":0,"page":1,"pages":0,"tv_shows":[]}`
- Note: `pages` is `0` while `page` is `1`. Pagination must stop when `page >= pages` or `pages == 0`.

### 3. Show details (`show-details?q=arrow` and `show-details?q=rick-and-morty`)

- HTTP status: `200`
- Root object: `tvShow`
- Fields of `tvShow`:
  - `id`: integer
  - `name`: string
  - `permalink`: string
  - `url`: string
  - `description`: string (may contain HTML markup)
  - `description_source`: string, nullable
  - `start_date`: string (`YYYY-MM-DD`), nullable
  - `end_date`: string or `null`
  - `country`: string, nullable
  - `status`: string
  - `runtime`: integer (minutes), nullable
  - `network`: string, nullable
  - `youtube_link`: string or `null`
  - `image_path`: string (URL)
  - `image_thumbnail_path`: string (URL)
  - `rating`: **string** representing a decimal number (observed `"9.1052"` - numeric value received as text)
  - `rating_count`: integer (observed `656`)
  - `countdown`: object or `null` (observed `null` on both `arrow` and `rick-and-morty`; non-null structure not observed in this sample, expected fields for an upcoming episode: `season`, `episode`, `name`, `air_date`)
  - `genres`: array of strings (e.g. `["Drama", "Action", "Science-Fiction"]`)
  - `pictures`: array of image URL strings
  - `episodes`: array of objects with fields:
    - `season`: integer
    - `episode`: integer
    - `name`: string
    - `air_date`: string formatted as `YYYY-MM-DD HH:mm:ss` in GMT (e.g. `"2012-10-11 00:00:00"`)

### 4. Unknown show (`show-details?q=non-existent-show-xyz-999`)

- HTTP status: `200` (not `404`)
- Raw response: `{"tvShow":[]}`
- Note: `tvShow` is returned as an empty JSON array instead of an object or `null`. Gson will throw a `JsonSyntaxException` when deserializing `tvShow` as an object; the repository must treat this case as a failure.

### 5. Duplicates observed

- On `arrow`:
  - `pictures`: 7 items, 7 unique URLs (no duplicates observed).
  - `episodes`: 170 items, 170 unique `(season, episode)` pairs (no duplicates observed).
- Even though no duplicates appeared in this sample, Compose list keys should remain defensive against potential duplicates in other shows.

## Credits

TV show data and images are provided by [EpisoDate](https://www.episodate.com/).
