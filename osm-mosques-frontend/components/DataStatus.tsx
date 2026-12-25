"use client";

import { useEffect, useState } from "react";
import { fetchMeta, type Meta } from "@/lib/api";
import { useMessages } from "@/lib/i18n";

/** Title, number of places and age of the data, over the map. */
export default function DataStatus() {
  const { locale, messages } = useMessages();
  const [meta, setMeta] = useState<Meta | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    fetchMeta().then(setMeta, () => setFailed(true));
  }, []);

  return (
    <header className="status">
      <h1>{messages.title}</h1>
      {failed && <p>{messages.dataUnavailable}</p>}
      {meta && (
        <p>
          {messages.placeCount.replace("{count}", meta.places.toLocaleString(locale))}
          {meta.dataTimestamp &&
            ` · ${messages.dataDate.replace(
              "{date}",
              new Date(meta.dataTimestamp).toLocaleDateString(locale, { dateStyle: "medium" }),
            )}`}
        </p>
      )}
    </header>
  );
}
