"use client";

import type { PlaceDetails } from "@/lib/api";
import { type Locale, useMessages } from "@/lib/i18n";
import { historyUrl, idEditorUrl, josmUrl, osmUrl, wheelmapUrl } from "@/lib/osm";

export type PanelState = { status: "loading" | "missing" | "failed" } | { status: "found"; place: PlaceDetails };

/** The details of the selected place. Everything from OSM is inserted as text. */
export default function PlacePanel({ state, onClose }: { state: PanelState; onClose: () => void }) {
  const { messages } = useMessages();
  return (
    <aside className="place-panel" aria-live="polite">
      <button type="button" onClick={onClose} aria-label={messages.close}>
        ×
      </button>
      {state.status === "loading" && <p>{messages.loading}</p>}
      {state.status === "missing" && <p>{messages.placeMissing}</p>}
      {state.status === "failed" && <p>{messages.dataUnavailable}</p>}
      {state.status === "found" && <Details place={state.place} />}
    </aside>
  );
}

function Details({ place }: { place: PlaceDetails }) {
  const { locale, messages } = useMessages();
  const address = place.address;
  const street = [address?.street, address?.housenumber].filter(Boolean).join(" ");
  const town = [address?.postcode, address?.city].filter(Boolean).join(" ");
  const addressLines = [street, town, address?.country].filter(Boolean);
  /** Label, value and, for a label that is a link, where it leads. */
  const rows: [string, React.ReactNode, (string | null)?][] = [];
  if (addressLines.length > 0) {
    rows.push([messages.address, addressLines.map((line, i) => <div key={i} dir="auto">{line}</div>)]);
  }
  if (place.denomination) rows.push([messages.denomination, words(place.denomination)]);
  if (place.openingHours) rows.push([messages.openingHours, place.openingHours]);
  if (place.wheelchair) {
    const access = messages.wheelchairValues[place.wheelchair as keyof typeof messages.wheelchairValues];
    rows.push([messages.wheelchair, access ?? words(place.wheelchair), wheelmapUrl(place)]);
  }
  if (place.phone) rows.push([messages.phone, <bdi key="phone">{place.phone}</bdi>]);
  if (place.website) {
    rows.push([
      messages.website,
      <a key="website" href={place.website} target="_blank" rel="noopener noreferrer nofollow">
        {place.website.replace(/^https?:\/\//i, "").replace(/\/$/, "")} <OutgoingIcon />
      </a>,
    ]);
  }

  return (
    <>
      <h2 dir="auto">{place.name ?? messages.unnamed}</h2>
      <p className="kind">{messages.kinds[place.kind as keyof typeof messages.kinds] ?? words(place.kind)}</p>
      {place.names && (
        <ul className="names">
          {Object.entries(place.names)
            .filter(([, name]) => name !== place.name)
            .map(([language, name]) => (
              <li key={language}>
                <span>{languageName(language, locale)}</span> <bdi lang={language}>{name}</bdi>
              </li>
            ))}
        </ul>
      )}
      {rows.length > 0 && (
        <dl>
          {rows.map(([label, value, href]) => (
            <div key={label}>
              <dt>
                {href ? (
                  <a href={href} target="_blank" rel="noopener noreferrer" title={messages.openWheelmap}>
                    {label} <OutgoingIcon />
                  </a>
                ) : (
                  label
                )}
              </dt>
              <dd>{value}</dd>
            </div>
          ))}
        </dl>
      )}
      {rows.length === 0 && <p>{messages.littleRecorded}</p>}
      <nav>
        <ExternalLink href={idEditorUrl(place)}>{messages.editInId}</ExternalLink>
        <ExternalLink href={josmUrl(place)}>{messages.editInJosm}</ExternalLink>
        <ExternalLink href={osmUrl(place)}>{messages.viewOnOsm}</ExternalLink>
        <ExternalLink href={historyUrl(place)}>{messages.history}</ExternalLink>
      </nav>
      <p className="version">
        {messages.lastChanged.replace(
          "{date}",
          new Date(place.osmTimestamp).toLocaleDateString(locale, { dateStyle: "medium" }),
        )}
      </p>
    </>
  );
}

function ExternalLink({ href, children }: { href: string; children: React.ReactNode }) {
  return (
    <a href={href} target="_blank" rel="noopener noreferrer">
      {children}
    </a>
  );
}

/** Marks a link that leaves the site. */
function OutgoingIcon() {
  return (
    <svg className="outgoing" viewBox="0 0 16 16" aria-hidden="true">
      <path d="M9 2h5v5M14 2 7.5 8.5M12 9.5V13a1 1 0 0 1-1 1H3a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1h3.5" />
    </svg>
  );
}

/** A tag value as words: "imamiyyah_shia" reads better without the underscore. */
function words(value: string): string {
  return value.replaceAll("_", " ").replaceAll(";", ", ");
}

function languageName(code: string, locale: Locale): string {
  try {
    return new Intl.DisplayNames([locale], { type: "language" }).of(code) ?? code;
  } catch {
    return code;
  }
}
