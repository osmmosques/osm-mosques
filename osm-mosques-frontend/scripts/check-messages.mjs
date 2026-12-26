// Every language has the texts of the English file, no others, with the same placeholders.
// Keys that a translation lacks, and empty texts, are reported and do not fail the build.
import { readdirSync, readFileSync } from "node:fs";

const dir = new URL("../messages/", import.meta.url);
const read = (file) => flatten(JSON.parse(readFileSync(new URL(file, dir), "utf8")));

function flatten(object, prefix = "", into = new Map()) {
  for (const [key, value] of Object.entries(object)) {
    if (typeof value === "string") into.set(prefix + key, value);
    else flatten(value, `${prefix}${key}/`, into);
  }
  return into;
}

const marks = /\{\w+\}|<[^>]+>/g;
const placeholders = (text) => (text.match(marks) ?? []).sort().join(" ");
// An unclosed tag is none of the above, and HTML could still complete it.
const strayMarkup = (text) => text.replace(marks, "").includes("<");

const english = read("en.json");
let errors = 0;
for (const file of readdirSync(dir).filter((name) => name.endsWith(".json") && name !== "en.json")) {
  const texts = read(file);
  for (const [key, source] of english) {
    const text = texts.get(key);
    if (!text) console.warn(`${file}: not translated: ${key}`);
    else if (placeholders(text) !== placeholders(source)) {
      console.error(`${file}: placeholders or markup differ: ${key}`);
      errors++;
    } else if (strayMarkup(text) && !strayMarkup(source)) {
      console.error(`${file}: "<" outside a tag: ${key}`);
      errors++;
    }
  }
  for (const key of texts.keys()) {
    if (!english.has(key)) {
      console.error(`${file}: not in en.json: ${key}`);
      errors++;
    }
  }
}
process.exit(errors ? 1 : 0);
