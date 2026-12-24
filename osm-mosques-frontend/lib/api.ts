// The only place that knows the backend's URLs and response shapes.
export type Meta = { places: number; dataTimestamp: string | null };

export async function fetchMeta(): Promise<Meta> {
  const response = await fetch("/api/meta");
  if (!response.ok) throw new Error(`/api/meta: ${response.status}`);
  return response.json();
}
