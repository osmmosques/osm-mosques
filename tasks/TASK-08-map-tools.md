# Map tools

Decisions: `../specs/SPEC-frontend.md`, "Search and imagery".

- [x] Locate me: zoom to where the user is (position stays in the browser)

Before the site goes public, in this order:

- [x] Basemap selector, as the first site had: OpenFreeMap Liberty, Positron,
      Dark, Fiord
- [ ] Search for a mosque by name
- [ ] Search for a town or address (Photon, through the backend)
      - Start with komoot's public instance (`photon.komoot.io`: worldwide, no
        key, fair use, no guarantee); its address is a setting of the backend
      - Search when the visitor presses Enter, with a cache and a rate limit;
        the privacy notice names that the search text goes to the provider
      - Own instance later: the world needs about 95 GB of disk, twice that
        while updating; the ready-made databases know only English, German,
        French and local names (checked 2026-12-27)

Afterwards:

- [ ] A marker given in the address (#115)
- [ ] Link from a place to street-level imagery on Mapillary (#34, #50)
- [ ] Aerial imagery as a second background, once a source is found
