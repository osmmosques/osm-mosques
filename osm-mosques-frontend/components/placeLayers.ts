import * as maplibregl from "maplibre-gl";
import { type PlaceFeature, placeTiles } from "@/lib/api";
import { messages } from "@/lib/messages";
import { osmUrl } from "@/lib/osm";

const SOURCE = "places";
const COLOR = "#0b6e4f";

/** Draws the places on a loaded map and makes them clickable. */
export function addPlaces(map: maplibregl.Map) {
  const tiles = placeTiles(window.location.origin);
  map.addSource(SOURCE, {
    type: "vector",
    tiles: [tiles.url],
    maxzoom: tiles.maxZoom,
    attribution: messages.dataAttribution,
  });
  const layer = { source: SOURCE, "source-layer": tiles.layer };
  map.addLayer({
    ...layer,
    id: "clusters",
    type: "circle",
    filter: ["has", "count"],
    // Clusters on both sides of a cell border can overlap: the larger one is on
    // top, and its number is the one that shows.
    layout: { "circle-sort-key": ["get", "count"] },
    paint: {
      "circle-color": COLOR,
      "circle-opacity": 0.85,
      "circle-radius": ["step", ["get", "count"], 13, 10, 16, 100, 20, 1000, 25, 10000, 31],
    },
  });
  map.addLayer({
    ...layer,
    id: "cluster-counts",
    type: "symbol",
    filter: ["has", "count"],
    layout: {
      "text-field": ["to-string", ["get", "count"]],
      // A font that the basemap style provides.
      "text-font": ["Noto Sans Regular"],
      "text-size": 12,
      "symbol-sort-key": ["-", ["get", "count"]],
    },
    paint: { "text-color": "#ffffff" },
  });
  map.addLayer({
    ...layer,
    id: "places",
    type: "circle",
    filter: ["!", ["has", "count"]],
    paint: {
      "circle-color": COLOR,
      "circle-radius": 7,
      "circle-stroke-color": "#ffffff",
      "circle-stroke-width": 2,
    },
  });

  map.on("click", "clusters", (event) => {
    const [feature] = event.features!;
    const center = position(feature);
    map.easeTo({ center, zoom: map.getZoom() + 2 });
  });
  map.on("click", "places", (event) => {
    const [feature] = event.features!;
    new maplibregl.Popup({ offset: 10 })
      .setLngLat(position(feature))
      .setDOMContent(popupContent(feature.properties as PlaceFeature))
      .addTo(map);
  });
  for (const id of ["clusters", "places"]) {
    map.on("mouseenter", id, () => (map.getCanvas().style.cursor = "pointer"));
    map.on("mouseleave", id, () => (map.getCanvas().style.cursor = ""));
  }
}

// Built from DOM nodes: names come from OpenStreetMap and are never read as HTML.
function popupContent(place: PlaceFeature): HTMLElement {
  const content = document.createElement("div");
  if (place.count !== undefined) return content;
  const name = content.appendChild(document.createElement("strong"));
  name.dir = "auto";
  name.textContent = place.name ?? messages.unnamed;
  const link = content.appendChild(document.createElement("a"));
  link.href = osmUrl(place.type, place.id);
  link.target = "_blank";
  link.rel = "noopener noreferrer";
  link.textContent = messages.viewOnOsm;
  content.className = "place-popup";
  return content;
}

function position(feature: maplibregl.MapGeoJSONFeature): [number, number] {
  if (feature.geometry.type !== "Point") throw new Error("places are points");
  return feature.geometry.coordinates as [number, number];
}
