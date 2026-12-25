"use client";

import { LANGUAGES, type Locale, useMessages } from "@/lib/i18n";

/** Chooses the language. Every language is listed under its own name. */
export default function LanguageSwitcher() {
  const { locale, messages, choose } = useMessages();
  return (
    <select
      className="language"
      aria-label={messages.language}
      value={locale}
      onChange={(event) => choose(event.target.value as Locale)}
    >
      {Object.entries(LANGUAGES).map(([code, { name }]) => (
        <option key={code} value={code} lang={code}>
          {name}
        </option>
      ))}
    </select>
  );
}
