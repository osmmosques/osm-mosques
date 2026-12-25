"use client";

import { useEffect, useRef, useState } from "react";
import * as maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { fetchPlace, type PlaceId } from "@/lib/api";
import { messages } from "@/lib/messages";
import { placeInAddress, showPlaceInAddress } from "@/lib/placeAddress";
import { addPlaces } from "./placeLayers";
import PlacePanel, { type PanelState } from "./PlacePanel";

const STYLE_URL = "https://tiles.openfreemap.org/styles/liberty";

/** The zoom a shared place is shown at, if the address has no position of its own. */
const PLACE_ZOOM = 16;

// Copied there by scripts/copy-map-worker.mjs.
maplibregl.setWorkerUrl(`/maplibre/${maplibregl.getVersion()}/maplibre-gl-worker.mjs`);

/**
 * Moves the map so that the selected place can be seen: to a shared place, and
 * on a narrow screen to the part that the details sheet leaves free.
 */
function reveal(map: maplibregl.Map, center: [number, number], shared: boolean) {
  const narrow = window.matchMedia("(max-width: 600px)").matches;
  if (!shared && !narrow) return;
  map.easeTo({
    center,
    zoom: shared ? PLACE_ZOOM : map.getZoom(),
    offset: [0, narrow ? -map.getContainer().clientHeight / 4 : 0],
    duration: shared ? 0 : 300,
  });
}

export default function MosqueMap() {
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
      style: STYLE_URL,
      center: [20, 25],
      zoom: 2,
      // Position and zoom in the address, to reload or share a view.
      hash: true,
    });
    created.addControl(new maplibregl.NavigationControl());
    created.on("load", () =>
      addPlaces(created, (place) => {
        setSelected(place);
        showPlaceInAddress(place);
      }),
    );
    map.current = created;
    return () => created.remove();
  }, []);

  useEffect(() => {
    if (!selected) return;
    const request = new AbortController();
    let marker: maplibregl.Marker | undefined;
    setPanel({ status: "loading" });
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
