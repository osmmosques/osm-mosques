// MapLibre's worker is a module of its own that the bundler does not pick up.
// Serves it, with the module it imports, under a path that carries the version.
import { cpSync, mkdirSync, readFileSync, rmSync } from "node:fs";

const source = "node_modules/maplibre-gl";
const { version } = JSON.parse(readFileSync(`${source}/package.json`, "utf8"));
const target = `public/maplibre/${version}`;

rmSync("public/maplibre", { recursive: true, force: true });
mkdirSync(target, { recursive: true });
for (const file of ["maplibre-gl-worker.mjs", "maplibre-gl-shared.mjs"]) {
  cpSync(`${source}/dist/${file}`, `${target}/${file}`);
}
