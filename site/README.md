# site/

The GitHub Pages landing page: one scrolling document in the app's own colours and type.

- `npm ci && npm run dev` — local preview
- `npm run build` — one self-contained `dist/index.html` (fonts inlined, no external requests)
- `.github/workflows/pages.yml` builds and deploys it to https://mahimmazidul.github.io/TiringBiring/ on every push to `dev` that touches `site/`
- `python3 site/tools/make-og.py` — rebuilds both social cards from the CI screenshot and the app's own TTFs: `public/og.png` (1200×630, what `index.html` advertises) and `public/og-github.png` (1280×640, for the repository's Social preview, which GitHub crops to 2:1)

The three font families are OFL and are the same ones the APK ships; the notices are in
`../LICENSES/`.

Everything on the page is checked against the app, not against a wishlist: the token hexes come
from `docs/DESIGN.md`, the type is converted from the TTFs in `core/ui/src/main/res/font/`, the
mark is the same squircle-and-smile geometry as `LogoMark`, and the status table is what
`CHANGELOG.md` says has shipped. If a section drifts, it is a bug.
