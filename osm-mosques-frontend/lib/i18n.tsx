"use client";

import { createContext, type ReactNode, useContext, useEffect, useState } from "react";
import de from "@/messages/de.json";
import en from "@/messages/en.json";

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
const LANGUAGES = {
  en: { messages: en, direction: "ltr" },
  de: { messages: withEnglish(en, de), direction: "ltr" },
} as const;

export type Locale = keyof typeof LANGUAGES;

const Context = createContext<{ locale: Locale; messages: Messages }>({ locale: "en", messages: en });

export function useMessages() {
  return useContext(Context);
}

/** The language named by "?lang=" until there is a language switcher; otherwise English. */
function chosenLocale(): Locale {
  const lang = new URLSearchParams(location.search).get("lang");
  return lang && Object.hasOwn(LANGUAGES, lang) ? (lang as Locale) : "en";
}

/** Renders nothing until the language is known, so that the map is created once, in it. */
export function MessagesProvider({ children }: { children: ReactNode }) {
  const [locale, setLocale] = useState<Locale | null>(null);

  useEffect(() => setLocale(chosenLocale()), []);
  useEffect(() => {
    if (!locale) return;
    const { direction } = LANGUAGES[locale];
    document.documentElement.lang = locale;
    document.documentElement.dir = direction;
  }, [locale]);

  const { messages } = LANGUAGES[locale ?? "en"];
  return (
    <Context value={{ locale: locale ?? "en", messages }}>
      {/* Here and not in the page's metadata, so that it follows the language. */}
      <title>{messages.title}</title>
      {locale && children}
    </Context>
  );
}
