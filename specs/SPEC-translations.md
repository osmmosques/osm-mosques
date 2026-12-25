# Translations

- Texts are in `osm-mosques-frontend/messages/`, one JSON file per language.
  English is the source.
- A translation service is to be chosen; ease of integration counts. Its
  changes arrive as pull requests.
- A translation may lack texts, which then show in English, but may not add keys
  or change placeholders and markup. The build and a GitHub workflow check
  this.
- Translated: page, place details and names of the map controls. OSM values and
  names stay as recorded, except common ones such as wheelchair access.
- German is required before the site goes live.
- Language choice: until there is a switcher, English unless `?lang=de`.
