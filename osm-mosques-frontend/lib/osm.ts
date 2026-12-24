export function osmUrl(type: "node" | "way" | "relation", id: number): string {
  return `https://www.openstreetmap.org/${type}/${id}`;
}
