# Cookie banner

Before the site is opened to the public: find out whether it needs a cookie
banner, and only add one if it does. The aim is to need none.

Today the application sets no cookies and has no analytics. It keeps the
chosen language and basemap in the browser's local storage, and the basemap
is loaded from OpenFreeMap, which therefore sees the visitor's address.

- [ ] List everything that is stored in the browser or loaded from others
- [ ] Decide whether consent is needed for any of it (German law: § 25 TDDDG,
      which covers local storage as well as cookies)
- [ ] Describe the storage and the third parties in the privacy notice
      (`TASK-12-public-site.md`)
- [ ] If consent is needed: a small banner, in all site languages, that leaves
      the map usable on a phone and makes refusing as easy as accepting
- [ ] Include the last view and home location, which would be new
      (`TASK-27-home-location.md`)
- [ ] Look again when login, editing or a new third party arrives
