import type { PlaceDetails, PlaceId } from "@/lib/api";

export function osmUrl({ type, id }: PlaceId): string {
  return `https://www.openstreetmap.org/${type}/${id}`;
}

export function historyUrl(place: PlaceId): string {
  return `${osmUrl(place)}/history`;
}

export function idEditorUrl({ type, id }: PlaceId): string {
  return `https://www.openstreetmap.org/edit?editor=id&${type}=${id}`;
}

/**
 * The place on Wheelmap, which edits the wheelchair tags; {@code null} for a relation, which its
 * addresses are not known to reach. Ways have a negative id there.
 */
export function wheelmapUrl({ type, id }: PlaceId): string | null {
  if (type === "relation") return null;
  return `https://wheelmap.org/nodes/${type === "way" ? -id : id}`;
}

/** JOSM's remote control, on the visitor's own computer: loads the surroundings and selects the object. */
export function josmUrl({ type, id, lat, lon }: PlaceDetails): string {
  const margin = 0.001;
  const box = new URLSearchParams({
    left: (lon - margin).toFixed(7),
    right: (lon + margin).toFixed(7),
    top: (lat + margin).toFixed(7),
    bottom: (lat - margin).toFixed(7),
    select: `${type}${id}`,
  });
  return `http://127.0.0.1:8111/load_and_zoom?${box}`;
}
