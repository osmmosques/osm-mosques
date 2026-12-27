"use client";

import { useEffect, useRef, useState } from "react";
import * as maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { fetchPlace, type PlaceId } from "@/lib/api";
import { useMessages } from "@/lib/i18n";
import { placeInAddress, showPlaceInAddress } from "@/lib/placeAddress";
import { type Basemap, basemapControl, initialBasemap, restyle, styleUrl } from "./basemap";
import { addPlaces, PLACES_SOURCE } from "./placeLayers";
import PlacePanel, { type PanelState } from "./PlacePanel";

/** The zoom a shared place is shown at, if the address has no position of its own. */
const PLACE_ZOOM = 16;

// Copied there by scripts/copy-map-worker.mjs.
maplibregl.setWorkerUrl(`/maplibre/${maplibregl.getVersion()}/maplibre-gl-worker.mjs`);

/** How close "locate me" goes: the streets around, with the places nearby. */
const LOCATE_ZOOM = 14;

/** How long a narrow screen shows the whole attribution before it folds into its button. */
const ATTRIBUTION_MS = 5000;

/** What MapLibre itself does when the map is dragged; only a narrow map has the button. */
function foldAttribution(map: maplibregl.Map) {
  map.getContainer().querySelector(".maplibregl-ctrl-attrib.maplibregl-compact")?.classList.remove("maplibregl-compact-show");
}

/**
 * Moves the map to a shared place. On a narrow screen also to a clicked one:
 * the details sheet takes the lower part of the map, where the place may be.
 */
function reveal(map: maplibregl.Map, center: [number, number], shared: boolean) {
  const narrow = window.matchMedia("(max-width: 600px)").matches;
  if (!shared && !narrow) return;
  map.easeTo({ center, zoom: shared ? PLACE_ZOOM : map.getZoom(), duration: shared ? 0 : 300 });
}

export default function MosqueMap() {
  const { locale, messages } = useMessages();
  const container = useRef<HTMLDivElement>(null);
  const map = useRef<maplibregl.Map>(null);
  const flyToSelected = useRef(false);
  const [selected, setSelected] = useState<PlaceId | null>(null);
  const [panel, setPanel] = useState<PanelState>({ status: "loading" });

  useEffect(() => {
    const shared = placeInAddress();
    flyToSelected.current = shared !== null && location.hash === "";
    setSelected(shared);
    const created = new maplibregl.Map({
      container: container.current!,
      center: [20, 25],
      zoom: 2,
      // Position and zoom in the address, to reload or share a view.
      hash: true,
      // Added below, without the library's own credit, to keep it short.
      attributionControl: false,
      // The names of the controls.
      locale: messages.map,
    });
    // Set here and not above, to change the labels before they are first drawn.
    const show = (basemap: Basemap) =>
      created.setStyle(styleUrl(basemap), {
        transformStyle: (previous, next) => restyle(previous, next, locale, PLACES_SOURCE),
      });
    const basemap = initialBasemap();
    show(basemap);
    // Without "compact", the whole line shows where the map is wide enough.
    created.addControl(new maplibregl.AttributionControl({}));
    created.addControl(new maplibregl.NavigationControl());
    // "Locate me". The position is only used to move the map and draw the dot.
    created.addControl(
      new maplibregl.GeolocateControl({
        positionOptions: { enableHighAccuracy: true },
        fitBoundsOptions: { maxZoom: LOCATE_ZOOM },
      }),
    );
    // Not in a bottom corner: the unfolded attribution covers those on a phone.
    created.addControl(basemapControl(basemap, messages.basemap, show), "top-right");
    created.on("load", () =>
      addPlaces(created, messages.dataAttribution, (place) => {
        setSelected(place);
        showPlaceInAddress(place);
      }),
    );
    map.current = created;
    let folding: number | undefined;
    created.once("load", () => (folding = window.setTimeout(() => foldAttribution(created), ATTRIBUTION_MS)));
    return () => {
      window.clearTimeout(folding);
      // Removing a map also removes its position from the address, which the
      // map built in another language starts from.
      const view = location.hash;
      created.remove();
      history.replaceState(history.state, "", view || location.href);
    };
  }, [locale, messages]);

  useEffect(() => {
    if (!selected) return;
    const request = new AbortController();
    let marker: maplibregl.Marker | undefined;
    setPanel({ status: "loading" });
    foldAttribution(map.current!);
    fetchPlace(selected, request.signal).then(
      (place) => {
        if (!place) return setPanel({ status: "missing" });
        setPanel({ status: "found", place });
        marker = new maplibregl.Marker({ color: "#c2410c" }).setLngLat([place.lon, place.lat]).addTo(map.current!);
        reveal(map.current!, [place.lon, place.lat], flyToSelected.current);
        flyToSelected.current = false;
      },
      () => request.signal.aborted || setPanel({ status: "failed" }),
    );
    return () => {
      request.abort();
      marker?.remove();
    };
  }, [selected]);

  return (
    <>
      <div ref={container} className="map" aria-label={messages.mapLabel} />
      {selected && (
        <PlacePanel
          state={panel}
          onClose={() => {
            setSelected(null);
            showPlaceInAddress(null);
          }}
        />
      )}
    </>
  );
}
