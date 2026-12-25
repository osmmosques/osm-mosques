import type { StyleSpecification } from "maplibre-gl";
import type { Locale } from "@/lib/i18n";

/**
 * The basemap's labels in the chosen language. The style asks for the English
 * and the Latin-script name; both give way to the name in that language. Where
 * a feature has none, it keeps its local name, as before.
 */
export function labelsIn(style: StyleSpecification, locale: Locale): StyleSpecification {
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
