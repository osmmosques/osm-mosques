import type { IControl, StyleSpecification } from "maplibre-gl";
import type { Locale } from "@/lib/i18n";
import { choosePreference, preference } from "@/lib/preference";

// The backgrounds, all styles of OpenFreeMap. Their names are proper names.
const BASEMAPS = { liberty: "Liberty", positron: "Positron", dark: "Dark", fiord: "Fiord" } as const;

export type Basemap = keyof typeof BASEMAPS;

function known(value: string): value is Basemap {
  return Object.hasOwn(BASEMAPS, value);
}

/** "?map=" of a link, else the choice made earlier, else the first. */
export function initialBasemap(): Basemap {
  return preference("map", known) ?? "liberty";
}

export function styleUrl(basemap: Basemap): string {
  return `https://tiles.openfreemap.org/styles/${basemap}`;
}

/** The selector on the map. A choice is kept and handed on to change the style. */
export function basemapControl(current: Basemap, label: string, onChoose: (basemap: Basemap) => void): IControl {
  const container = document.createElement("div");
  container.className = "maplibregl-ctrl maplibregl-ctrl-group basemap";
  const select = container.appendChild(document.createElement("select"));
  select.setAttribute("aria-label", label);
  for (const [value, name] of Object.entries(BASEMAPS)) select.add(new Option(name, value));
  select.value = current;
  select.addEventListener("change", () => {
    choosePreference("map", select.value);
    onChoose(select.value as Basemap);
  });
  return { onAdd: () => container, onRemove: () => container.remove() };
}

/**
 * The next style with its labels in the chosen language, and with what the
 * application drew on the previous one.
 */
export function restyle(
  previous: StyleSpecification | undefined,
  next: StyleSpecification,
  locale: Locale,
  source: string,
): StyleSpecification {
  const style = labelsIn(next, locale);
  const drawn = previous?.sources[source];
  if (!previous || !drawn) return style;
  return {
    ...style,
    sources: { ...style.sources, [source]: drawn },
    layers: [...style.layers, ...previous.layers.filter((layer) => "source" in layer && layer.source === source)],
  };
}

/**
 * The basemap's labels in the chosen language. The style asks for the English
 * and the Latin-script name; both give way to the name in that language. Where
 * a feature has none, it keeps its local name, as before.
 */
function labelsIn(style: StyleSpecification, locale: Locale): StyleSpecification {
  return {
    ...style,
    layers: style.layers.map((layer) => {
      if (layer.type !== "symbol" || !layer.layout?.["text-field"]) return layer;
      const text = translated(layer.layout["text-field"], locale) as typeof layer.layout["text-field"];
      return { ...layer, layout: { ...layer.layout, "text-field": text } };
    }),
  };
}

function translated(expression: unknown, locale: Locale): unknown {
  if (!Array.isArray(expression)) return expression;
  const [operator, property] = expression;
  if (operator === "get" && property === "name_en") return ["get", `name:${locale}`];
  if (operator === "get" && property === "name:latin") return ["coalesce", ["get", `name:${locale}`], expression];
  return expression.map((part) => translated(part, locale));
}
