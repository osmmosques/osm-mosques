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

export type OsmType = "node" | "way" | "relation";
export type PlaceId = { type: OsmType; id: number };

export type PlaceDetails = PlaceId & {
  kind: string;
  name?: string;
  /** Translated names by language code. */
  names?: Record<string, string>;
  lat: number;
  lon: number;
  address?: { street?: string; housenumber?: string; postcode?: string; city?: string; country?: string };
  denomination?: string;
  website?: string;
  phone?: string;
  openingHours?: string;
  wheelchair?: string;
  osmVersion: number;
  osmTimestamp: string;
};

/** The details of a place, or {@code null} if the map does not show it. */
export async function fetchPlace({ type, id }: PlaceId, signal: AbortSignal): Promise<PlaceDetails | null> {
  const response = await fetch(`/api/places/${type}/${id}`, { signal });
  if (response.status === 404) return null;
  if (!response.ok) throw new Error(`/api/places: ${response.status}`);
  return response.json();
}
