const DEFAULT_BASE_URL = "https://hdplay4u.net";
const DEFAULT_UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

function getBaseUrl() {
  try {
    if (typeof __GALX_BASE_URL__ === "string" && __GALX_BASE_URL__.trim()) {
      return __GALX_BASE_URL__.trim().replace(/\/+$/, "");
    }
  } catch (e) {}
  return DEFAULT_BASE_URL;
}

function pad2(n) {
  const v = parseInt(n, 10) || 1;
  return v < 10 ? "0" + v : String(v);
}

async function fetchHttp(url, referer, extraHeaders) {
  const headers = { "User-Agent": DEFAULT_UA };
  if (referer) headers["Referer"] = referer;
  if (extraHeaders) {
    for (const k in extraHeaders) {
      if (Object.prototype.hasOwnProperty.call(extraHeaders, k)) {
        headers[k] = extraHeaders[k];
      }
    }
  }
  const raw = await host.httpGet(url, JSON.stringify(headers));
  try {
    return JSON.parse(raw);
  } catch (e) {
    return { status: 0, ok: false, url: url, body: "" };
  }
}

function normalizeTmdbImage(raw, size) {
  const s = String(raw || "").trim();
  if (!s) return "";
  if (s.indexOf("http://") === 0 || s.indexOf("https://") === 0) return s;
  if (s.indexOf("/") === 0) return "https://image.tmdb.org/t/p/" + (size || "w500") + s;
  return "";
}

function mapApiItem(it, baseUrl) {
  if (!it) return null;
  const mediaType = String(it.media_type || it.type || "").toLowerCase();
  const isSeries = mediaType === "series" || mediaType === "tv" || Boolean(it.series_season);
  const key = String(it.key || it.imdb_id || it.imdb || it.id || "").trim();
  let watchPath = String(it.watch || it.watch_url || "").trim();
  if (!watchPath && key) {
    watchPath = (isSeries ? "/series/" : "/watch/") + key;
  }
  if (!watchPath) return null;

  const fullUrl = host.resolveUrl(baseUrl + "/", watchPath);
  const poster =
    normalizeTmdbImage(it.poster_url || it.poster || it.poster_sm || it.poster_path, "w342") ||
    normalizeTmdbImage(it.backdrop, "w780");
  const backdrop =
    normalizeTmdbImage(it.backdrop, "w780") || poster;

  const langs = [];
  const rawLangs = Array.isArray(it.languages) ? it.languages : Array.isArray(it.langs) ? it.langs : [];
  for (let i = 0; i < rawLangs.length; i++) {
    const l = rawLangs[i];
    const name = typeof l === "string" ? l : (l && (l.name || l.code)) || "";
    if (name && langs.indexOf(name) === -1) langs.push(name);
  }

  const genres = Array.isArray(it.genre_names) ? it.genre_names.slice(0, 5) : [];
  const rating = it.vote_average ? String(Number(it.vote_average).toFixed(1)) : "";

  return {
    id: key || fullUrl,
    title: String(it.title || "Untitled").trim(),
    url: fullUrl,
    posterUrl: poster,
    backdropUrl: backdrop,
    type: isSeries ? "SERIES" : "MOVIE",
    year: String(it.year || "").slice(0, 4),
    quality: String(it.quality || "HD").trim(),
    languages: langs.slice(0, 6),
    genres: genres,
    rating: rating === "0.0" ? "" : rating,
    synopsis: String(it.overview || "").trim()
  };
}

async function fetchSearchApi(baseUrl, queryString) {
  const url = baseUrl + "/api/search.php?" + queryString;
  const res = await fetchHttp(url, baseUrl + "/", { Accept: "application/json,*/*" });
  if (!res || !res.ok || !res.body) return [];
  try {
    const data = JSON.parse(res.body);
    const arr = Array.isArray(data.items) ? data.items : [];
    const out = [];
    for (let i = 0; i < arr.length; i++) {
      const mapped = mapApiItem(arr[i], baseUrl);
      if (mapped) out.push(mapped);
    }
    return out;
  } catch (e) {
    return [];
  }
}

function extractWindowJson(html, varName) {
  const marker = "window." + varName + " = ";
  let idx = html.indexOf(marker);
  if (idx === -1) {
    const alt = "window." + varName + "=";
    idx = html.indexOf(alt);
    if (idx === -1) return null;
    idx += alt.length;
  } else {
    idx += marker.length;
  }

  while (idx < html.length && /\s/.test(html[idx])) idx++;
  if (html[idx] !== "{") return null;

  let depth = 0;
  let inStr = false;
  let esc = false;
  for (let i = idx; i < html.length; i++) {
    const ch = html[i];
    if (inStr) {
      if (esc) {
        esc = false;
      } else if (ch === "\\") {
        esc = true;
      } else if (ch === '"') {
        inStr = false;
      }
      continue;
    }
    if (ch === '"') {
      inStr = true;
    } else if (ch === "{") {
      depth++;
    } else if (ch === "}") {
      depth--;
      if (depth === 0) {
        try {
          return JSON.parse(html.slice(idx, i + 1));
        } catch (e) {
          return null;
        }
      }
    }
  }
  return null;
}

function extractSealKey(html) {
  const m = String(html || "").match(/window\.__PA_SEAL_KEY__\s*=\s*["']([^"']+)["']/);
  return m ? m[1] : "pa4u-stream-seal-v1";
}

function swapOrigin(url, newOrigin) {
  const cleanOrigin = String(newOrigin || "").trim().replace(/\/+$/, "");
  if (!cleanOrigin || cleanOrigin.indexOf("http") !== 0) return "";
  return String(url || "").replace(/^https?:\/\/[^\/?#]+/i, cleanOrigin);
}

const CATEGORY_QUERIES = {
  latest: "sort=latest",
  movies: "type=movie&sort=latest",
  series: "type=series&sort=latest",
  bollywood: "industry=bollywood&type=movie",
  hollywood: "industry=hollywood&type=movie",
  hindi: "lang=hi",
  netflix: "tag=netflix",
  prime: "tag=prime-video",
  hotstar: "tag=jiohotstar"
};

const provider = {
  meta: {
    id: "hdplay4u",
    name: "HDPlay4u",
    version: "1.0.2",
    baseUrl: DEFAULT_BASE_URL
  },

  async getHome(page) {
    const baseUrl = getBaseUrl();
    const p = Math.max(1, Number(page) || 1);

    if (p > 1) {
      const items = await fetchSearchApi(baseUrl, "sort=latest&page=" + p);
      return {
        sections: [{ title: "Page " + p, categoryId: "latest", items: items }]
      };
    }

    const fetched = await Promise.all([
      fetchSearchApi(baseUrl, "sort=latest&page=1"),
      fetchSearchApi(baseUrl, "type=series&sort=latest&page=1"),
      fetchSearchApi(baseUrl, "type=movie&sort=latest&page=1"),
      fetchSearchApi(baseUrl, "industry=bollywood&type=movie&page=1"),
      fetchSearchApi(baseUrl, "industry=hollywood&type=movie&page=1"),
      fetchSearchApi(baseUrl, "tag=netflix&page=1")
    ]);

    const sections = [];
    if (fetched[0].length) sections.push({ title: "Latest Releases", categoryId: "latest", items: fetched[0].slice(0, 18) });
    if (fetched[1].length) sections.push({ title: "Web Series & Shows", categoryId: "series", items: fetched[1].slice(0, 20) });
    if (fetched[2].length) sections.push({ title: "Movies", categoryId: "movies", items: fetched[2].slice(0, 20) });
    if (fetched[3].length) sections.push({ title: "Bollywood", categoryId: "bollywood", items: fetched[3].slice(0, 18) });
    if (fetched[4].length) sections.push({ title: "Hollywood", categoryId: "hollywood", items: fetched[4].slice(0, 18) });
    if (fetched[5].length) sections.push({ title: "Netflix Picks", categoryId: "netflix", items: fetched[5].slice(0, 18) });

    if (!sections.length) {
      throw new Error("Failed to load HDPlay4u home feed");
    }
    return { sections: sections };
  },

  async getCategory(categoryId, page) {
    const baseUrl = getBaseUrl();
    const key = String(categoryId || "").trim().toLowerCase();
    const p = Math.max(1, Number(page) || 1);

    if (Object.prototype.hasOwnProperty.call(CATEGORY_QUERIES, key)) {
      const items = await fetchSearchApi(baseUrl, CATEGORY_QUERIES[key] + "&page=" + p);
      return { items: items };
    }
    return await provider.search(categoryId, p);
  },

  async search(query, page) {
    const baseUrl = getBaseUrl();
    const q = String(query || "").trim();
    if (!q) return { items: [] };
    const p = Math.max(1, Number(page) || 1);
    const items = await fetchSearchApi(baseUrl, "q=" + encodeURIComponent(q) + "&page=" + p);
    return { items: items };
  },

  async getDetails(url) {
    const baseUrl = getBaseUrl();
    const targetUrl = host.resolveUrl(baseUrl + "/", url);
    const res = await fetchHttp(targetUrl, baseUrl + "/");
    if (!res || !res.ok || !res.body) {
      throw new Error("Failed to load HDPlay4u details (HTTP " + (res ? res.status : 0) + ")");
    }

    const html = res.body;
    const play = extractWindowJson(html, "__PA_PLAY__") || {};
    const series = extractWindowJson(html, "__PA_SERIES__");
    const it = play.item || {};
    const mv = play.movie || {};

    const isSeries = Boolean(series) || Boolean(it.is_series) || targetUrl.indexOf("/series/") !== -1;
    const key = String((series && (series.key || series.imdb_id)) || it.key || it.imdb_id || mv.imdb_id || targetUrl);

    const title = String(
      (series && series.title) ||
      it.show_title ||
      mv.title ||
      it.title ||
      "Untitled"
    ).trim();

    const posterUrl = normalizeTmdbImage(
      (series && series.poster) || it.poster || it.portrait || mv.poster_url || it.poster_thumb,
      "w500"
    );
    const backdropUrl = normalizeTmdbImage(
      (series && series.backdrop) || it.cover || it.landscape || mv.cover_url || posterUrl,
      "w780"
    ) || posterUrl;

    const overview = String(
      (series && series.overview) || mv.overview || it.overview || ""
    ).trim();

    const releaseDate = String(mv.release_date || it.release_date || "").trim();
    const year = releaseDate.slice(0, 4);
    const rating = it.vote_average ? String(Number(it.vote_average).toFixed(1)) : "";

    const langs = [];
    const rawLangs = Array.isArray(it.languages) ? it.languages : [];
    for (let i = 0; i < rawLangs.length; i++) {
      const l = rawLangs[i];
      const name = typeof l === "string" ? l : (l && (l.name || l.code)) || "";
      if (name && langs.indexOf(name) === -1) langs.push(name);
    }

    const genres = [];
    const rawCats = Array.isArray(it.categories) ? it.categories : [];
    for (let i = 0; i < rawCats.length; i++) {
      const c = rawCats[i];
      const name = typeof c === "string" ? c : (c && c.name) || "";
      if (name && genres.indexOf(name) === -1) genres.push(name);
    }

    const episodes = [];
    if (series && series.seasons && typeof series.seasons === "object") {
      const seasonKeys = Object.keys(series.seasons).sort(function (a, b) {
        return (parseInt(a, 10) || 0) - (parseInt(b, 10) || 0);
      });
      for (let i = 0; i < seasonKeys.length; i++) {
        const sObj = series.seasons[seasonKeys[i]];
        if (!sObj || !sObj.episodes || typeof sObj.episodes !== "object") continue;
        const sNum = parseInt(sObj.number || seasonKeys[i], 10) || 1;
        const epKeys = Object.keys(sObj.episodes).sort(function (a, b) {
          return (parseInt(a, 10) || 0) - (parseInt(b, 10) || 0);
        });
        for (let j = 0; j < epKeys.length; j++) {
          const eObj = sObj.episodes[epKeys[j]];
          if (!eObj) continue;
          const eNum = parseInt(eObj.number || epKeys[j], 10) || (j + 1);
          const epTitle = String(eObj.title || ("Episode " + eNum)).trim();
          const epUrl = baseUrl + "/series/" + encodeURIComponent(key) + "/s-" + pad2(sNum) + "/ep-" + pad2(eNum);
          episodes.push({
            id: key + "_s" + sNum + "e" + eNum,
            season: sNum,
            number: eNum,
            title: epTitle,
            url: epUrl,
            thumbnailUrl: normalizeTmdbImage(eObj.still || eObj.thumbnail || sObj.poster || posterUrl, "w342")
          });
        }
      }
    }

    return {
      item: {
        id: key,
        title: title,
        url: targetUrl,
        posterUrl: posterUrl,
        backdropUrl: backdropUrl,
        type: (isSeries || episodes.length > 0) ? "SERIES" : "MOVIE",
        year: year,
        quality: "1080p",
        languages: langs.slice(0, 6),
        genres: genres.slice(0, 5),
        rating: rating === "0.0" ? "" : rating,
        synopsis: overview
      },
      episodes: episodes
    };
  },

  async getStreams(url) {
    const baseUrl = getBaseUrl();
    const targetUrl = host.resolveUrl(baseUrl + "/", url);
    const res = await fetchHttp(targetUrl, baseUrl + "/");
    if (!res || !res.ok || !res.body) {
      throw new Error("Failed to load stream page (HTTP " + (res ? res.status : 0) + ")");
    }

    const html = res.body;
    const play = extractWindowJson(html, "__PA_PLAY__");
    if (!play) {
      throw new Error("No stream metadata found on HDPlay4u page");
    }

    const sealKey = extractSealKey(html);
    const m3u8Urls = [];
    const rvOrigins = [];

    if (play.k && typeof host.unsealHdPlay === "function") {
      const unsealedRaw = host.unsealHdPlay(JSON.stringify(play.k), sealKey);
      if (unsealedRaw) {
        try {
          const entries = JSON.parse(unsealedRaw);
          if (Array.isArray(entries)) {
            for (let i = 0; i < entries.length; i++) {
              const pair = entries[i];
              if (!Array.isArray(pair) || pair.length < 2) continue;
              const pathArr = Array.isArray(pair[0]) ? pair[0] : [];
              const val = pair[1];
              const lastKey = pathArr.length ? String(pathArr[pathArr.length - 1]) : "";
              if (
                typeof val === "string" &&
                val.indexOf("http") === 0 &&
                (lastKey === "m3u8_url" || lastKey === "video_url")
              ) {
                if (m3u8Urls.indexOf(val) === -1) m3u8Urls.push(val);
              } else if (pathArr.indexOf("rv") !== -1) {
                if (typeof val === "string" && val.indexOf("http") === 0) {
                  if (rvOrigins.indexOf(val) === -1) rvOrigins.push(val);
                } else if (Array.isArray(val)) {
                  for (let r = 0; r < val.length; r++) {
                    if (typeof val[r] === "string" && val[r].indexOf("http") === 0 && rvOrigins.indexOf(val[r]) === -1) {
                      rvOrigins.push(val[r]);
                    }
                  }
                }
              }
            }
          }
        } catch (e) {
          host.log("HDPlay4u unseal parse err: " + e.message);
        }
      }
    }

    // Fallback if server ever sends unsealed m3u8 directly
    if (!m3u8Urls.length && Array.isArray(play.streams)) {
      for (let i = 0; i < play.streams.length; i++) {
        const u = play.streams[i] && play.streams[i].m3u8_url;
        if (u && u.indexOf("http") === 0 && m3u8Urls.indexOf(u) === -1) m3u8Urls.push(u);
      }
    }
    if (!m3u8Urls.length && play.item && play.item.video_url && play.item.video_url.indexOf("http") === 0) {
      m3u8Urls.push(play.item.video_url);
    }

    const audioLangs = [];
    const srcLangs =
      (Array.isArray(play.streams) && play.streams[0] && Array.isArray(play.streams[0].languages) && play.streams[0].languages) ||
      (play.item && Array.isArray(play.item.languages) && play.item.languages) ||
      [];
    for (let i = 0; i < srcLangs.length; i++) {
      const l = srcLangs[i];
      const name = typeof l === "string" ? l : (l && (l.name || l.code)) || "";
      if (name && audioLangs.indexOf(name) === -1) audioLangs.push(name);
    }

    const streamHeaders = {
      "User-Agent": DEFAULT_UA,
      Referer: baseUrl + "/",
      Origin: baseUrl
    };

    const streams = [];
    const seen = {};
    for (let i = 0; i < m3u8Urls.length; i++) {
      const primary = m3u8Urls[i];
      if (!seen[primary]) {
        seen[primary] = true;
        streams.push({
          url: primary,
          quality: i === 0 ? "Auto (1080p/720p HLS)" : "Server " + (i + 1) + " (HLS)",
          isHls: true,
          headers: streamHeaders,
          audioLanguages: audioLangs,
          subtitles: []
        });
      }
      // Add up to 2 backup mirrors from rv list
      for (let r = 0; r < rvOrigins.length && r < 2; r++) {
        const mirror = swapOrigin(primary, rvOrigins[r]);
        if (mirror && !seen[mirror]) {
          seen[mirror] = true;
          streams.push({
            url: mirror,
            quality: "Backup Mirror " + (r + 1) + " (HLS)",
            isHls: true,
            headers: streamHeaders,
            audioLanguages: audioLangs,
            subtitles: []
          });
        }
      }
    }

    return { streams: streams };
  }
};
