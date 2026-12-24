// The only place that knows the backend's URLs and response shapes.
export type Meta = { places: number; dataTimestamp: string | null };

export async function fetchMeta(): Promise<Meta> {
  const response = await fetch("/api/meta");
  if (!response.ok) throw new Error(`/api/meta: ${response.status}`);
  return response.json();
}

/** Vector tiles of the places, layer "places"; MapLibre needs an absolute URL. */
export function placeTiles(origin: string) {
  return { url: `${origin}/api/tiles/{z}/{x}/{y}.mvt`, layer: "places", maxZoom: 14 };
}

/** Properties of a feature in a tile: one place, or a cluster of several. */
export type PlaceFeature =
  | { type: "node" | "way" | "relation"; id: number; name?: string; count?: undefined }
  | { count: number };
