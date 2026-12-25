import type { OsmType, PlaceId } from "@/lib/api";

// The selected place is a query parameter, `?place=node/123`; position and zoom stay in the fragment.

export function placeInAddress(): PlaceId | null {
  const match = /^(node|way|relation)\/(\d{1,15})$/.exec(new URLSearchParams(location.search).get("place") ?? "");
  return match ? { type: match[1] as OsmType, id: Number(match[2]) } : null;
}

export function showPlaceInAddress(place: PlaceId | null) {
  const url = new URL(location.href);
  // Other parameters, such as the language, stay. The slash is readable as it is.
  url.searchParams.delete("place");
  const others = url.searchParams.toString();
  const selected = place ? `place=${place.type}/${place.id}` : "";
  url.search = [others, selected].filter(Boolean).join("&");
  history.replaceState(history.state, "", url);
}
