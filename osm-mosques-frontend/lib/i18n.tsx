"use client";

import { createContext, Fragment, type ReactNode, useContext, useEffect, useState } from "react";
import de from "@/messages/de.json";
import en from "@/messages/en.json";
import { choosePreference, preference } from "./preference";

export type Messages = typeof en;

/** A translation with the English text wherever it lacks one. */
function withEnglish<T extends object>(source: T, translation: object): T {
  const merged: Record<string, unknown> = {};
  for (const [key, text] of Object.entries(source)) {
    const translated = (translation as Record<string, unknown>)[key];
    merged[key] = typeof text === "string" ? translated || text : withEnglish(text, (translated ?? {}) as object);
  }
  return merged as T;
}

// Every visible text comes from these files; a language adds a file and a line here.
export const LANGUAGES = {
  en: { name: "English", messages: en, direction: "ltr" },
  de: { name: "Deutsch", messages: withEnglish(en, de), direction: "ltr" },
} as const;

export type Locale = keyof typeof LANGUAGES;

const Context = createContext<{ locale: Locale; messages: Messages; choose: (locale: Locale) => void }>({
  locale: "en",
  messages: en,
  choose: () => {},
});

export function useMessages() {
  return useContext(Context);
}

function supported(code: string): code is Locale {
  return Object.hasOwn(LANGUAGES, code);
}

/** "?lang=" of a link, else the choice made earlier, else the browser's preference, else English. */
function initialLocale(): Locale {
  return (
    preference("lang", supported) ??
    navigator.languages.map((tag) => tag.split("-")[0].toLowerCase()).find(supported) ??
    "en"
  );
}

/** Renders nothing until the language is known, so that the map is created in it. */
export function MessagesProvider({ children }: { children: ReactNode }) {
  const [locale, setLocale] = useState<Locale | null>(null);

  useEffect(() => setLocale(initialLocale()), []);
  useEffect(() => {
    if (!locale) return;
    const { direction } = LANGUAGES[locale];
    document.documentElement.lang = locale;
    document.documentElement.dir = direction;
  }, [locale]);

  function choose(chosen: Locale) {
    choosePreference("lang", chosen);
    setLocale(chosen);
  }

  const { messages } = LANGUAGES[locale ?? "en"];
  return (
    <Context value={{ locale: locale ?? "en", messages, choose }}>
      {/* Here and not in the page's metadata, so that it follows the language. */}
      <title>{messages.title}</title>
      {/* Built anew in another language: the address holds the view and the selected place. */}
      {locale && <Fragment key={locale}>{children}</Fragment>}
    </Context>
  );
}
