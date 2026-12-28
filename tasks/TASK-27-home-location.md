# Home location: where the map opens

Depends on `TASK-23-cookie-banner.md`: keeping anything new in the browser is
settled there first.

## Order

The first that exists wins:

1. A view or place given in the address (a shared link, a reload)
2. A home location the user set (`TASK-28-settings.md`, later)
3. The view last looked at, kept in the browser
4. The default

## To build

- [ ] Keep the last view (position and zoom) after the map is moved
- [ ] Keep it in the browser's local storage, like language and basemap: unlike
      a cookie it is not sent to the server
- [ ] No automatic geolocation: "locate me" stays a button
- [ ] Choose the default

## Default

- Today: the whole world (centre 20, 25, zoom 2)
- First implementation: a district view near Munich (zoom 11); its later
  rewrite, a street view in London (zoom 15). Neither used the visitor's
  position to start with.
- Suggestion: keep the world view, which favours no place
