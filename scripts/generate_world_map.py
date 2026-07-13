#!/usr/bin/env python3
"""Regenerates the bundled world-map assets used by WorldMapThumbnail.

Downloads Natural Earth data (public domain), projects it to Web Mercator,
and renders two white-on-transparent masks:

  world_map.png            land polygons
  world_map_timezones.png  timezone boundary lines

The app tints the masks with theme colors at draw time, so this script only
needs to be re-run when the world changes (new island, redrawn coastline,
changed timezone boundary), not for styling changes.

Usage:
    python3 scripts/generate_world_map.py

Requires: Pillow (pip install pillow)
"""

import io
import json
import math
import sys
import urllib.request
from pathlib import Path

from PIL import Image, ImageDraw

NATURAL_EARTH = "https://raw.githubusercontent.com/nvkelso/natural-earth-vector/master/geojson"
# 1:50m scale resolves islands that matter at the app's zoom level; 1:110m drops them.
LAND_URL = f"{NATURAL_EARTH}/ne_50m_land.geojson"
TIMEZONES_URL = f"{NATURAL_EARTH}/ne_10m_time_zones.geojson"

# WorldMapThumbnail (WorldMap.kt) renders these images as a 1024.dp square world
# (Web Mercator zoom 2), so 2048 makes each asset its @2x raster.
OUTPUT_SIZE = 2048
SUPERSAMPLE = 2  # render at 2x then downscale for antialiased edges
LINE_WIDTH = 3  # at supersampled resolution: ~1.5px in the final image

DRAWABLE_DIR = Path(__file__).resolve().parent.parent / "ui/src/commonMain/composeResources/drawable"

MAX_LATITUDE = 85.05112878  # Web Mercator clamp


def mercator(lon: float, lat: float, size: int) -> tuple[float, float]:
    """Project lon/lat degrees to pixel coordinates in a size x size world."""
    lat = max(-MAX_LATITUDE, min(MAX_LATITUDE, lat))
    x = (lon + 180.0) / 360.0 * size
    lat_rad = math.radians(lat)
    y = (1.0 - math.log(math.tan(lat_rad) + 1.0 / math.cos(lat_rad)) / math.pi) / 2.0 * size
    return x, y


def polygons_of(geojson: dict):
    """Yields every polygon (list of rings) across Polygon/MultiPolygon features."""
    for feature in geojson["features"]:
        geometry = feature["geometry"]
        if geometry["type"] == "Polygon":
            yield geometry["coordinates"]
        elif geometry["type"] == "MultiPolygon":
            yield from geometry["coordinates"]


def render_land(geojson: dict, size: int) -> Image.Image:
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    for rings in polygons_of(geojson):
        # First ring is the exterior; any others are holes (e.g. the Caspian Sea).
        for i, ring in enumerate(rings):
            points = [mercator(lon, lat, size) for lon, lat in ring]
            if len(points) >= 3:
                draw.polygon(points, fill=255 if i == 0 else 0)
    return mask


def render_timezone_lines(geojson: dict, size: int) -> Image.Image:
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    edge = size * 0.001  # tolerance for detecting the map's outer frame
    for rings in polygons_of(geojson):
        for ring in rings:
            points = [mercator(lon, lat, size) for lon, lat in ring]
            for a, b in zip(points, points[1:]):
                # Zone polygons are clipped to the world rectangle; skip segments that
                # run along its edges (the antimeridian and the polar cutoffs), which
                # would otherwise draw a frame around the whole map.
                on_x_edge = (a[0] < edge and b[0] < edge) or (a[0] > size - edge and b[0] > size - edge)
                on_y_edge = (a[1] < edge and b[1] < edge) or (a[1] > size - edge and b[1] > size - edge)
                if not (on_x_edge or on_y_edge):
                    draw.line([a, b], fill=255, width=LINE_WIDTH)
    return mask


def download(url: str) -> dict:
    print(f"Downloading {url} ...")
    with urllib.request.urlopen(url) as response:
        return json.load(io.TextIOWrapper(response, encoding="utf-8"))


def save(mask: Image.Image, name: str) -> None:
    mask = mask.resize((OUTPUT_SIZE, OUTPUT_SIZE), Image.LANCZOS)
    white = Image.new("LA", mask.size, (255, 0))
    white.putalpha(mask)
    path = DRAWABLE_DIR / name
    path.parent.mkdir(parents=True, exist_ok=True)
    white.save(path, optimize=True)
    print(f"Wrote {path} ({path.stat().st_size / 1024:.0f} KiB)")


def main() -> None:
    render_size = OUTPUT_SIZE * SUPERSAMPLE
    save(render_land(download(LAND_URL), render_size), "world_map.png")
    save(render_timezone_lines(download(TIMEZONES_URL), render_size), "world_map_timezones.png")


if __name__ == "__main__":
    sys.exit(main())
