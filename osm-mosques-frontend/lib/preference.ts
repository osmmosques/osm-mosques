// What a visitor chose on the page, such as the language. A link can name it
// ("?lang=de"); otherwise the browser keeps it.

function stored(name: string): string | null {
  try {
    return localStorage.getItem(name);
  } catch {
    // The browser may refuse storage; a choice then lasts as long as the page.
    return null;
  }
}

/** The value of a link, else the one chosen earlier; nothing if neither is allowed. */
export function preference<T extends string>(name: string, allowed: (value: string) => value is T): T | null {
  const linked = new URLSearchParams(location.search).get(name);
  if (linked !== null && allowed(linked)) return linked;
  const kept = stored(name);
  return kept !== null && allowed(kept) ? kept : null;
}

export function choosePreference(name: string, value: string) {
  try {
    localStorage.setItem(name, value);
  } catch {
    // See stored().
  }
  // The same name in the address would override the choice on the next load.
  const url = new URL(location.href);
  if (url.searchParams.has(name)) {
    url.searchParams.delete(name);
    // Keeps the slash in "?place=node/123" readable.
    url.search = url.searchParams.toString().replaceAll("%2F", "/");
    history.replaceState(history.state, "", url);
  }
}
