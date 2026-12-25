# Place details

Implemented, except refreshing one place.

- `GET /api/places/{type}/{id}`: name and translated names, kind, address,
  denomination, contact, opening hours, wheelchair, OSM version and time.
  Built from `tags`; absent values are left out. A place that the map does not
  show is not found.
- A panel beside the map (bottom sheet on small screens), with an address of
  its own so that a place can be shared (`?place=node/123`); position and zoom
  stay in the fragment. The selected place is marked, and on a small screen
  below the map, so that it covers neither
  the place nor the attribution.
- Little is tagged (see `old-features.md`): the panel must look right with a
  position and nothing else, and invite to add data.
- Links: view on OSM, history, edit in iD, JOSM remote control. All are built
  in the browser; no account.
- The label of the wheelchair entry links to the place on Wheelmap, marked as
  leaving the site. Not for relations.
- Values from OSM are text. A website is linked only if it is `http(s)`, marked as
  leaving the site.

## Refreshing one place

After an edit a visitor wants to see it. Proposal: not in the first version.
It makes the server call the OSM API for anybody who asks; if built, it needs
a rate limit and follows the OSM API usage policy.
