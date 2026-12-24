"use client";

import { useEffect, useRef } from "react";
import * as maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { messages } from "@/lib/messages";

const STYLE_URL = "https://tiles.openfreemap.org/styles/liberty";

export default function MosqueMap() {
  const container = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const map = new maplibregl.Map({
      container: container.current!,
      style: STYLE_URL,
      center: [20, 25],
      zoom: 2,
    });
    map.addControl(new maplibregl.NavigationControl());
    return () => map.remove();
  }, []);

  return <div ref={container} className="map" aria-label={messages.mapLabel} />;
}
