"use client";

import { useEffect, useRef } from "react";
import * as maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { messages } from "@/lib/messages";
import { addPlaces } from "./placeLayers";

const STYLE_URL = "https://tiles.openfreemap.org/styles/liberty";

// Copied there by scripts/copy-map-worker.mjs.
maplibregl.setWorkerUrl(`/maplibre/${maplibregl.getVersion()}/maplibre-gl-worker.mjs`);

export default function MosqueMap() {
  const container = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const map = new maplibregl.Map({
      container: container.current!,
      style: STYLE_URL,
      center: [20, 25],
      zoom: 2,
      // Position and zoom in the address, to reload or share a view.
      hash: true,
    });
    map.addControl(new maplibregl.NavigationControl());
    map.on("load", () => addPlaces(map));
    return () => map.remove();
  }, []);

  return <div ref={container} className="map" aria-label={messages.mapLabel} />;
}
