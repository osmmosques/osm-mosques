# Translations

- Texts are in `osm-mosques-frontend/messages/`, one JSON file per language.
  English is the source.
- Translation service: Hosted Weblate. It reads the repository through its
  GitHub app and proposes its changes as pull requests. Machine translation only
  suggests, a person accepts.
- Weblate's pull requests are merged with a merge commit, never squashed or
  rebased: Weblate has to find its own commits again, or it runs into conflicts.
- A translation may lack texts, which then show in English, but may not add keys
  or change placeholders and markup. The build and a GitHub workflow check
  this.
- Translated: page, place details and names of the map controls. OSM values and
  names stay as recorded, except common ones such as wheelchair access.
- German is required before the site goes live.
- Language choice: `?lang=` of a link, else the choice made with the selector on
  the page, else the first of the browser's languages that there is, else
  English. The choice is kept in the browser only.
- Basemap labels show the name in the chosen language where the map data has
  one; names in other scripts stay below or beside it.
