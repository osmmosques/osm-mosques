"use client";

import { createContext, Fragment, type ReactNode, useContext, useEffect, useState } from "react";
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

/** Where the browser keeps the language chosen on the page. */
const STORED = "lang";

function supported(code: string | null | undefined): code is Locale {
  return !!code && Object.hasOwn(LANGUAGES, code);
}

function storedLocale(): string | null {
  try {
    return localStorage.getItem(STORED);
  } catch {
    // The browser may refuse storage; the choice then lasts as long as the page.
    return null;
  }
}

/** "?lang=" of a link, else the choice made earlier, else the browser's preference, else English. */
function initialLocale(): Locale {
  const linked = new URLSearchParams(location.search).get("lang");
  if (supported(linked)) return linked;
  const stored = storedLocale();
  if (supported(stored)) return stored;
  return navigator.languages.map((tag) => tag.split("-")[0].toLowerCase()).find(supported) ?? "en";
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
    try {
      localStorage.setItem(STORED, chosen);
    } catch {
      // See storedLocale().
    }
    // A "lang" from a link would override the choice on the next load.
    const url = new URL(location.href);
    if (url.searchParams.has("lang")) {
      url.searchParams.delete("lang");
      // Keeps the slash in "?place=node/123" readable.
      url.search = url.searchParams.toString().replaceAll("%2F", "/");
      history.replaceState(history.state, "", url);
    }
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
