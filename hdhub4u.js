const DEFAULT_BASE_URL = "https://new18.hdhub4u.cl";
const DOMAIN_ENDPOINTS = [
  "https://h4.suncdn.org/host/",
  "https://cdn.hub4u.cloud/host/",
  "https://points.topapii.com/host/",
  "https://ml.theapii.org/host/"
];
const SEARCH_API_URL = "https://search.pingora.fyi/collections/post/documents/search";
const DEFAULT_UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

const CATEGORY_PATHS = {
  latest: "",
  "latest releases": "",
  movies: "/category/hd-movies/",
  series: "/category/web-series/",
  "web series": "/category/web-series/",
  "web series & shows": "/category/web-series/",
  bollywood: "/category/bollywood-movies/",
  hollywood: "/category/hollywood-movies/",
  south: "/category/south-hindi-movies/",
  "south hindi": "/category/south-hindi-movies/",
  action: "/category/action-movies/",
  adventure: "/category/adventure/",
  animation: "/category/animated-movies/",
  comedy: "/category/comedy-movies/",
  crime: "/category/crime/",
  drama: "/category/drama/",
  fantasy: "/category/fantasy/",
  horror: "/category/horror-movies/",
  mystery: "/category/mystery/",
  romance: "/category/romantic-movies/",
  "sci-fi": "/category/sci-fi/",
  scifi: "/category/sci-fi/",
  thriller: "/category/thriller/",
  hindi: "/category/hindi-dubbed/",
  "dual audio": "/category/dual-audio/"
};

let _cachedLiveBase = "";
let _cachedAtMs = 0;

function stripTrailingSlash(url) {
  return String(url || "").trim().replace(/\/+$/, "");
}

function getOrigin(url) {
  const m = String(url || "").match(/^(https?:\/\/[^\/?#]+)/i);
  return m ? m[1] : "";
}

function getQueryParam(url, key) {
  const qIdx = String(url || "").indexOf("?");
  if (qIdx === -1) return "";
  const hashIdx = url.indexOf("#", qIdx);
  const query = hashIdx === -1 ? url.slice(qIdx + 1) : url.slice(qIdx + 1, hashIdx);
  const parts = query.split("&");
  for (let i = 0; i < parts.length; i++) {
    const eq = parts[i].indexOf("=");
    const k = eq === -1 ? parts[i] : parts[i].slice(0, eq);
    if (decodeURIComponent(k || "") === key) {
      const rawVal = eq === -1 ? "" : parts[i].slice(eq + 1);
      try {
        return decodeURIComponent(rawVal.replace(/\+/g, " "));
      } catch (e) {
        return rawVal;
      }
    }
  }
  return "";
}

function safeBase64Decode(input) {
  const str = String(input || "").trim().replace(/\s+/g, "");
  if (!str) return "";
  try {
    return host.base64Decode(str);
  } catch (e) {
    const chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";
    let clean = str.replace(/-/g, "+").replace(/_/g, "/");
    while (clean.length % 4 !== 0) clean += "=";
    let out = "";
    for (let i = 0; i < clean.length; i += 4) {
      const e1 = chars.indexOf(clean.charAt(i));
      const e2 = chars.indexOf(clean.charAt(i + 1));
      const e3 = chars.indexOf(clean.charAt(i + 2));
      const e4 = chars.indexOf(clean.charAt(i + 3));
      const c1 = (e1 << 2) | (e2 >> 4);
      const c2 = ((e2 & 15) << 4) | (e3 >> 2);
      const c3 = ((e3 & 3) << 6) | e4;
      out += String.fromCharCode(c1);
      if (e3 !== 64 && e3 !== -1) out += String.fromCharCode(c2);
      if (e4 !== 64 && e4 !== -1) out += String.fromCharCode(c3);
    }
    return out;
  }
}

function safeBase64Encode(input) {
  try {
    return host.base64Encode(String(input || ""));
  } catch (e) {
    return "";
  }
}

function rot13(str) {
  return String(str || "").replace(/[a-zA-Z]/g, function (c) {
    const base = c <= "Z" ? 65 : 97;
    return String.fromCharCode(((c.charCodeAt(0) - base + 13) % 26) + base);
  });
}

function decodeHtmlEntities(text) {
  return String(text || "")
    .replace(/&#8211;/g, "-")
    .replace(/&#8212;/g, "-")
    .replace(/&#8216;/g, "'")
    .replace(/&#8217;/g, "'")
    .replace(/&#8220;/g, '"')
    .replace(/&#8221;/g, '"')
    .replace(/&#038;/g, "&")
    .replace(/&amp;/g, "&")
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&nbsp;/g, " ")
    .replace(/\s+/g, " ")
    .trim();
}

function isTrailerPost(title, url) {
  const combined = (String(title || "") + " " + String(url || "")).toLowerCase();
  return (
    /\b(official\s+)?trailers?\b/i.test(combined) ||
    /\bteaser\b/i.test(combined) ||
    /\/category\/trailers\b/i.test(combined) ||
    /-trailer(?:-?\d+)?\/?$/i.test(String(url || "").toLowerCase())
  );
}

async function fetchHttp(url, referer, extraHeaders) {
  const headers = Object.assign({ "User-Agent": DEFAULT_UA }, extraHeaders || {});
  if (referer) headers["Referer"] = referer;
  try {
    const raw = await host.httpGet(url, JSON.stringify(headers));
    return JSON.parse(raw);
  } catch (e) {
    return { status: 0, ok: false, url: url, body: "" };
  }
}

function selectElements(html, selector, baseUrl) {
  if (!html) return [];
  try {
    const raw = host.htmlSelect(html, selector, baseUrl || "");
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch (e) {
    return [];
  }
}

async function getLiveBaseUrl() {
  const configured = stripTrailingSlash(provider.meta.baseUrl || "");
  if (configured && configured !== DEFAULT_BASE_URL && configured.indexOf("hdhub4u.hot") === -1) {
    return configured;
  }

  const now = Date.now();
  if (_cachedLiveBase && (now - _cachedAtMs) < 15 * 60 * 1000) {
    return _cachedLiveBase;
  }

  const d = new Date();
  const stamp =
    d.getFullYear() * 1000000 +
    (d.getMonth() + 1) * 10000 +
    d.getDate() * 100 +
    d.getHours() +
    1;

  for (let i = 0; i < DOMAIN_ENDPOINTS.length; i++) {
    try {
      const res = await fetchHttp(DOMAIN_ENDPOINTS[i] + "?v=" + stamp, null, {
        Accept: "application/json,*/*"
      });
      if (res && res.ok && res.body) {
        const data = JSON.parse(res.body);
        if (data && data.c) {
          const decoded = stripTrailingSlash(safeBase64Decode(data.c).split("?")[0]);
          if (decoded.indexOf("http") === 0) {
            _cachedLiveBase = decoded;
            _cachedAtMs = now;
            provider.meta.baseUrl = decoded;
            return decoded;
          }
        }
      }
    } catch (e) {
      // Try next endpoint
    }
  }

  return configured || DEFAULT_BASE_URL;
}

function normalizeHdhubUrl(rawUrl, liveBase) {
  const resolved = host.resolveUrl(liveBase + "/", rawUrl || "");
  if (!resolved) return "";
  const liveOrigin = getOrigin(liveBase);
  if (liveOrigin && /^https?:\/\/[^\/]*hdhub4u\.[^\/]+/i.test(resolved)) {
    return resolved.replace(/^https?:\/\/[^\/]+/i, liveOrigin);
  }
  return resolved;
}

function parseTitleInfo(rawTitle, url) {
  const full = decodeHtmlEntities(rawTitle);
  const low = (full + " " + (url || "")).toLowerCase();

  const yearMatch = full.match(/\((\d{4})\)/) || full.match(/\b(19\d{2}|20\d{2})\b/);
  const year = yearMatch ? yearMatch[1] : "";

  let quality = "HD";
  if (/\b(4k|2160p)\b/i.test(full)) quality = "4K";
  else if (/\b1080p\b/i.test(full)) quality = "1080p";
  else if (/\b720p\b/i.test(full)) quality = "720p";
  else if (/\b480p\b/i.test(full)) quality = "480p";

  const knownLangs = [
    "Hindi",
    "English",
    "Bengali",
    "Tamil",
    "Telugu",
    "Malayalam",
    "Kannada",
    "Korean",
    "Japanese",
    "Spanish"
  ];
  const languages = [];
  for (let i = 0; i < knownLangs.length; i++) {
    if (full.toLowerCase().indexOf(knownLangs[i].toLowerCase()) !== -1) {
      languages.push(knownLangs[i]);
    }
  }

  const isSeries = /\b(season\s*\d+|s\d{1,2}\b|web[\s-]?series|full\s+series|all\s+episodes|episode\s*\d+)\b/i.test(low);

  let cleanTitle = full
    .replace(/\s*\|\s*(full\s+movie|full\s+series|watch\s+online|download).*$/i, "")
    .replace(/\s*\[[^\]]*(hindi|english|dual|multi|x264|x265|hevc|10bit|dd|esub|sub)[^\]]*\]/gi, "")
    .replace(/\s*\b(4k|2160p|1080p|720p|480p|bluray|web-dl|webrip|hdrip|dvdrip|hdts|camrip|predvd|hq|uncut|extended|remastered|x264|x265|hevc|10bit|dual\s*audio|multi\s*audio|full\s*movie|full\s*series|ds4k)\b.*$/i, "")
    .replace(/\s*[-–—|&]\s*$/g, "")
    .replace(/\s+/g, " ")
    .trim();

  if (!cleanTitle) cleanTitle = full;

  return {
    title: cleanTitle,
    year: year,
    quality: quality,
    languages: languages,
    type: isSeries ? "SERIES" : "MOVIE"
  };
}

function parseCardElements(html, liveBase, defaultGenres) {
  const cards = selectElements(html, "li.thumb, article.post, article", liveBase + "/");
  const items = [];
  const seen = {};

  for (let i = 0; i < cards.length; i++) {
    const cardHtml = cards[i].html || "";
    const links = selectElements(cardHtml, "a[href]", liveBase + "/");
    if (!links.length) continue;

    let href = "";
    let rawTitle = "";
    for (let j = 0; j < links.length; j++) {
      const h = (links[j].attrs && links[j].attrs.href) || "";
      if (!h || h === "#" || h.indexOf("javascript:") === 0) continue;
      href = normalizeHdhubUrl(h, liveBase);
      rawTitle =
        (links[j].attrs && (links[j].attrs["aria-label"] || links[j].attrs.title)) ||
        links[j].text ||
        "";
      if (href) break;
    }

    if (!href || seen[href]) continue;

    const imgs = selectElements(cardHtml, "img", liveBase + "/");
    let posterUrl = "";
    if (imgs.length && imgs[0].attrs) {
      const a = imgs[0].attrs;
      const rawImg = a["data-src"] || a["data-lazy-src"] || a["data-original"] || a.src || "";
      if (rawImg && rawImg.indexOf("data:image") !== 0) {
        posterUrl = host.resolveUrl(liveBase + "/", rawImg);
      }
      if (!rawTitle) {
        rawTitle = a.alt || a.title || "";
      }
    }

    if (!rawTitle) {
      const sr = selectElements(cardHtml, ".sr-only, figcaption, h2, h3", liveBase + "/");
      if (sr.length) rawTitle = sr[0].text || "";
    }

    if (isTrailerPost(rawTitle, href)) continue;

    const info = parseTitleInfo(rawTitle, href);
    if (!info.title) continue;

    seen[href] = true;
    items.push({
      id: href,
      title: info.title,
      url: href,
      posterUrl: posterUrl,
      backdropUrl: posterUrl,
      type: info.type,
      year: info.year,
      quality: info.quality,
      languages: info.languages,
      genres: Array.isArray(defaultGenres) ? defaultGenres : [],
      rating: "",
      synopsis: ""
    });
  }

  return items;
}

async function fetchCategoryPath(liveBase, pathPrefix, page, tagLabel) {
  const p = Math.max(1, Number(page) || 1);
  const cleanPrefix = pathPrefix ? ("/" + pathPrefix.replace(/^\/+|\/+$/g, "") + "/") : "/";
  const url = p === 1 ? (liveBase + cleanPrefix) : (liveBase + cleanPrefix + "page/" + p + "/");
  try {
    const res = await fetchHttp(url, liveBase + "/");
    if (!res || !res.ok || !res.body) return [];
    const genres = tagLabel ? [tagLabel] : [];
    return parseCardElements(res.body, liveBase, genres);
  } catch (e) {
    return [];
  }
}

function isStreamHostUrl(url) {
  const low = String(url || "").toLowerCase();
  if (!low || low.indexOf("http") !== 0) return false;
  if (
    low.indexOf("t.me/") !== -1 ||
    low.indexOf("telegram.") !== -1 ||
    low.indexOf("whatsapp.com") !== -1 ||
    low.indexOf("facebook.com") !== -1 ||
    low.indexOf("twitter.com") !== -1 ||
    low.indexOf("instagram.com") !== -1 ||
    low.indexOf("imdb.com") !== -1 ||
    low.indexOf("themoviedb.org") !== -1 ||
    low.indexOf("youtube.com") !== -1 ||
    low.indexOf("youtu.be") !== -1 ||
    low.indexOf("catimages.org") !== -1 ||
    low.indexOf("imgshare.") !== -1
  ) {
    return false;
  }
  return (
    low.indexOf("hubcloud") !== -1 ||
    low.indexOf("hubdrive") !== -1 ||
    low.indexOf("hubcdn") !== -1 ||
    low.indexOf("hblinks") !== -1 ||
    low.indexOf("greenmotors") !== -1 ||
    low.indexOf("gdflix") !== -1 ||
    low.indexOf("filepress") !== -1 ||
    low.indexOf("gamerxyt") !== -1 ||
    low.indexOf("pixeldrain") !== -1 ||
    low.indexOf("r2.cloudflarestorage.com") !== -1 ||
    low.indexOf(".r2.dev") !== -1 ||
    /\?id=[a-z0-9+\/=_-]{16,}/i.test(low)
  );
}

function extractEpisodesFromHtml(html, postUrl, liveBase, seasonFallback) {
  const blocks = selectElements(html, "h2, h3, h4, p", liveBase + "/");
  const epMap = {};
  const epOrder = [];

  for (let i = 0; i < blocks.length; i++) {
    const text = decodeHtmlEntities(blocks[i].text || "");
    const blockHtml = blocks[i].html || "";
    if (!text) continue;

    const epMatch = text.match(/\b(?:episode|ep|e)\s*0*(\d{1,3})\b/i);
    if (!epMatch) continue;
    if (/\btrailer\b/i.test(text)) continue;

    const epNum = parseInt(epMatch[1], 10);
    if (!epNum || epNum > 500) continue;

    const seasonMatch = text.match(/\b(?:season|s)\s*0*(\d{1,2})\b/i);
    const season = seasonMatch ? parseInt(seasonMatch[1], 10) : seasonFallback;

    const links = selectElements(blockHtml, "a[href]", liveBase + "/");
    const validUrls = [];
    for (let j = 0; j < links.length; j++) {
      const href = (links[j].attrs && links[j].attrs.href) || "";
      const resolved = host.resolveUrl(postUrl, href);
      if (isStreamHostUrl(resolved) && validUrls.indexOf(resolved) === -1) {
        validUrls.push(resolved);
      }
    }

    if (!validUrls.length) continue;

    const key = "s" + season + "e" + epNum;
    if (!epMap[key]) {
      epMap[key] = {
        id: postUrl + "#s" + season + "e" + epNum,
        season: season,
        number: epNum,
        title: "Episode " + epNum,
        urls: []
      };
      epOrder.push(key);
    }

    for (let k = 0; k < validUrls.length; k++) {
      if (epMap[key].urls.indexOf(validUrls[k]) === -1) {
        epMap[key].urls.push(validUrls[k]);
      }
    }
  }

  const episodes = [];
  for (let i = 0; i < epOrder.length; i++) {
    const entry = epMap[epOrder[i]];
    let finalUrl = entry.urls[0];
    if (entry.urls.length > 1) {
      const encodedPack = safeBase64Encode(JSON.stringify(entry.urls));
      if (encodedPack) {
        finalUrl = finalUrl + "#galx_pack=" + encodedPack;
      }
    }
    episodes.push({
      id: entry.id,
      season: entry.season,
      number: entry.number,
      title: entry.title,
      url: finalUrl,
      thumbnailUrl: ""
    });
  }

  episodes.sort(function (a, b) {
    if (a.season !== b.season) return a.season - b.season;
    return a.number - b.number;
  });

  return episodes;
}

function countDistinctResolutions(text) {
  const s = String(text || "");
  let n = 0;
  if (/\b(2160p|4k)\b/i.test(s)) n++;
  if (/\b1080p\b/i.test(s)) n++;
  if (/\b720p\b/i.test(s)) n++;
  if (/\b480p\b/i.test(s)) n++;
  return n;
}

function extractPageFileHint(html, fallbackHint) {
  const parts = [];
  const els = selectElements(html, ".card-header, h1, h2, h4, h5, h6, title", "");
  for (let i = 0; i < els.length && i < 6; i++) {
    const t = decodeHtmlEntities(els[i].text || "");
    // Skip generic multi-resolution titles like "Dark 4K 1080p 720p 480p" that mislabel files
    if (!t || countDistinctResolutions(t) > 1) continue;
    if (/\b(2160p|4k|1080p|720p|480p|hevc|10bit|x264|x265|hindi|english|gb|mb|mkv|mp4)\b/i.test(t)) {
      parts.push(t);
    }
  }
  const sizeMatch = String(html || "").match(/File\s*Size[^0-9]{0,25}(\d+(?:\.\d+)?\s*(?:GB|MB))/i);
  if (sizeMatch) {
    parts.push("[" + sizeMatch[1] + "]");
  }
  if (fallbackHint && countDistinctResolutions(fallbackHint) <= 1) {
    parts.push(fallbackHint);
  }
  return parts.join(" ");
}

function extractResolutionTag(text) {
  const s = String(text || "");
  if (/\b(2160p|4k)\b/i.test(s)) return "4K";
  if (/\b1080p\b/i.test(s)) return "1080p";
  if (/\b720p\b/i.test(s)) return "720p";
  if (/\b480p\b/i.test(s)) return "480p";
  return "";
}

function buildQualityLabel(hint, filenameOrUrl, serverName) {
  // Prefer actual filename over page/link hint so a 480p file can never be mislabeled as 1080p
  const fileStr = String(filenameOrUrl || "");
  const hintStr = String(hint || "");
  const res = extractResolutionTag(fileStr) || extractResolutionTag(hintStr) || "HD";

  const codecSource = extractResolutionTag(fileStr) ? fileStr : (fileStr + " " + hintStr);
  const tags = [];
  if (/\b10bit\b/i.test(codecSource)) tags.push("10Bit");
  if (/\b(hevc|x265)\b/i.test(codecSource)) tags.push("HEVC");
  else if (/\bx264\b/i.test(codecSource)) tags.push("x264");

  const combined = fileStr + " " + hintStr;
  const sizeMatch =
    combined.match(/\[(\d+(?:\.\d+)?\s*(?:GB|MB))\]/i) ||
    combined.match(/\b(\d+(?:\.\d+)?\s*(?:GB|MB))\b/i);
  const sizeTag = sizeMatch ? " · " + sizeMatch[1].replace(/\s+/g, "").toUpperCase() : "";

  const left = [res].concat(tags).join(" ");
  const srv = serverName ? " · " + serverName : "";
  return left + srv + sizeTag;
}

function detectAudioLanguages(text) {
  const low = String(text || "").toLowerCase();
  const langs = [];
  const map = [
    ["hindi", "Hindi"],
    ["english", "English"],
    ["bengali", "Bengali"],
    ["tamil", "Tamil"],
    ["telugu", "Telugu"],
    ["malayalam", "Malayalam"],
    ["kannada", "Kannada"],
    ["korean", "Korean"],
    ["japanese", "Japanese"]
  ];
  for (let i = 0; i < map.length; i++) {
    if (low.indexOf(map[i][0]) !== -1) langs.push(map[i][1]);
  }
  return langs;
}

function decodeGreenmotorsRedirect(html) {
  const m = String(html || "").match(/s\(\s*['"]o['"]\s*,\s*['"]([^'"]+)['"]/);
  if (!m) return "";
  try {
    const s1 = safeBase64Decode(m[1]);
    const s2 = safeBase64Decode(s1);
    const s3 = rot13(s2);
    const s4 = safeBase64Decode(s3);
    const obj = JSON.parse(s4);
    if (obj && obj.o) {
      return safeBase64Decode(obj.o).trim();
    }
  } catch (e) {
    // Ignore decode failure
  }
  return "";
}

/**
 * Parses an HBLinks archive page by quality row (4K / 1080p / 720p / 480p)
 * so every real quality tier is preserved instead of taking only the first 2 (480p/720p) links.
 */
function extractHblinksQualityTargets(body, finalUrl) {
  const tiers = {};
  const tierOrder = [];
  const hostRank = function (u) {
    const low = String(u || "").toLowerCase();
    if (low.indexOf("hubcloud.") !== -1) return 0;
    if (low.indexOf("hubdrive.") !== -1) return 1;
    if (low.indexOf("hubcdn.") !== -1) return 2;
    return 9;
  };

  // Split HTML into logical lines around <br>, </p>, </h*>, </div>, </li>
  const chunks = String(body || "").split(/<br\s*\/?>|<\/p>|<\/h[1-6]>|<\/div>|<\/li>/i);
  for (let i = 0; i < chunks.length; i++) {
    const chunk = chunks[i];
    if (!/hubcloud|hubcdn|hubdrive/i.test(chunk)) continue;

    const plain = decodeHtmlEntities(chunk.replace(/<[^>]+>/g, " "));
    const linkMatches = chunk.match(/href=["'](https?:\/\/[^"']+)["']/gi) || [];
    if (!linkMatches.length) continue;

    // Extract the quality label belonging specifically to THIS row
    const res = extractResolutionTag(plain);
    const is10Bit = /\b10bit\b/i.test(plain);
    const isHevc = /\b(hevc|x265)\b/i.test(plain);
    const isWebDl = /\bweb-dl\b/i.test(plain);
    const sizeM = plain.match(/\[(\d+(?:\.\d+)?\s*(?:GB|MB))\]/i);

    const rowHintParts = [];
    if (res) rowHintParts.push(res);
    if (is10Bit) rowHintParts.push("10Bit");
    if (isHevc) rowHintParts.push("HEVC");
    if (sizeM) rowHintParts.push("[" + sizeM[1] + "]");
    const rowHint = rowHintParts.join(" ");

    // Tier key separates 4K, 1080p, 1080p 10Bit, 1080p HEVC, 720p, 480p
    const tierKey = (res || "HD") + (is10Bit ? "_10bit" : isHevc ? "_hevc" : isWebDl ? "_webdl" : "");

    for (let j = 0; j < linkMatches.length; j++) {
      const m = linkMatches[j].match(/href=["'](https?:\/\/[^"']+)["']/i);
      if (!m) continue;
      const resolved = host.resolveUrl(finalUrl, m[1]);
      const r = hostRank(resolved);
      if (r > 2) continue;

      if (!tiers[tierKey]) {
        tiers[tierKey] = { key: tierKey, res: res || "HD", hint: rowHint, url: resolved, rank: r };
        tierOrder.push(tierKey);
      } else if (r < tiers[tierKey].rank) {
        tiers[tierKey].url = resolved;
        tiers[tierKey].rank = r;
        if (rowHint && !tiers[tierKey].hint) tiers[tierKey].hint = rowHint;
      }
    }
  }

  // Pick up to 5 best distinct qualities prioritizing 1080p -> 720p -> 4K -> 480p
  const priorityScore = function (t) {
    let s = 50;
    if (t.res === "1080p") s = 10;
    else if (t.res === "720p") s = 20;
    else if (t.res === "4K") s = 30;
    else if (t.res === "480p") s = 40;
    if (t.key.indexOf("_10bit") !== -1) s += 1;
    else if (t.key.indexOf("_hevc") !== -1) s += 2;
    else if (t.key.indexOf("_webdl") !== -1) s += 3;
    return s + t.rank * 0.1;
  };

  const list = tierOrder.map(function (k) { return tiers[k]; });
  list.sort(function (a, b) { return priorityScore(a) - priorityScore(b); });

  // Ensure balanced spread: keep max 2 of 1080p, max 2 of 720p, 1 of 4K, 1 of 480p (up to 5 total)
  const selected = [];
  const resCount = {};
  for (let i = 0; i < list.length && selected.length < 5; i++) {
    const t = list[i];
    const limit = (t.res === "1080p" || t.res === "720p") ? 2 : 1;
    const c = resCount[t.res] || 0;
    if (c < limit) {
      resCount[t.res] = c + 1;
      selected.push(t);
    }
  }
  return selected;
}

async function resolveStreamCandidate(rawUrl, labelHint, referer, visited, depth) {
  const cleanUrl = String(rawUrl || "").split("#")[0].trim();
  if (!cleanUrl || depth > 5 || visited[cleanUrl]) return [];
  visited[cleanUrl] = true;

  const low = cleanUrl.toLowerCase();

  // Direct R2 / CDN / video file URL
  if (
    low.indexOf("r2.cloudflarestorage.com") !== -1 ||
    low.indexOf(".r2.dev/") !== -1 ||
    /\.(mp4|mkv|m3u8)(\?|$)/i.test(low)
  ) {
    let filePart = "";
    try {
      filePart = decodeURIComponent(cleanUrl.split("?")[0].split("/").pop() || "");
    } catch (e) {
      filePart = cleanUrl.split("?")[0].split("/").pop() || "";
    }
    return [
      {
        url: cleanUrl,
        quality: buildQualityLabel(labelHint, filePart, "Direct"),
        isHls: /\.m3u8(\?|$)/i.test(low),
        headers: { "User-Agent": DEFAULT_UA },
        audioLanguages: detectAudioLanguages(labelHint + " " + filePart),
        subtitles: []
      }
    ];
  }

  // Pixeldrain direct file API
  const pdMatch = cleanUrl.match(/https?:\/\/pixeldrain\.(?:dev|com|net)\/u\/([a-zA-Z0-9]+)/i);
  if (pdMatch) {
    const apiUrl = "https://pixeldrain.dev/api/file/" + pdMatch[1] + "?download";
    return [
      {
        url: apiUrl,
        quality: buildQualityLabel(labelHint, "", "Pixeldrain"),
        isHls: false,
        headers: { "User-Agent": DEFAULT_UA },
        audioLanguages: detectAudioLanguages(labelHint),
        subtitles: []
      }
    ];
  }

  const res = await fetchHttp(cleanUrl, referer || null);
  if (!res || !res.ok || !res.body) return [];

  const finalUrl = res.url || cleanUrl;
  const finalLow = finalUrl.toLowerCase();
  const body = res.body;

  // 1. JS redirector page (greenmotors / ?id=...)
  if (body.indexOf("s('o','") !== -1 || body.indexOf('s("o","') !== -1) {
    const target = decodeGreenmotorsRedirect(body);
    if (target && target.indexOf("http") === 0) {
      return await resolveStreamCandidate(target, labelHint, finalUrl, visited, depth + 1);
    }
  }

  // 2. HubCDN page (base64 ?r= -> dl/?link=https://...r2.dev/...)
  if (finalLow.indexOf("hubcdn.") !== -1 || body.indexOf("reurl") !== -1) {
    const rMatch = body.match(/[?&]r=([A-Za-z0-9+\/=_-]{20,})/);
    if (rMatch) {
      const decodedReurl = safeBase64Decode(rMatch[1]);
      const directLink = getQueryParam(decodedReurl, "link") || decodedReurl;
      if (directLink && directLink.indexOf("http") === 0) {
        let filePart = "";
        try {
          filePart = decodeURIComponent(directLink.split("?")[0].split("/").pop() || "");
        } catch (e) {
          filePart = "";
        }
        return [
          {
            url: directLink,
            quality: buildQualityLabel(labelHint, filePart, "HubCDN"),
            isHls: /\.m3u8(\?|$)/i.test(directLink),
            headers: { "User-Agent": DEFAULT_UA },
            audioLanguages: detectAudioLanguages(labelHint + " " + filePart),
            subtitles: []
          }
        ];
      }
    }
  }

  // 3. HubDrive page -> extract HubCloud server link
  if (finalLow.indexOf("hubdrive.") !== -1) {
    const pageHint = extractPageFileHint(body, labelHint);
    const anchors = selectElements(body, "a[href]", finalUrl);
    for (let i = 0; i < anchors.length; i++) {
      const href = (anchors[i].attrs && anchors[i].attrs.href) || "";
      const txt = decodeHtmlEntities(anchors[i].text || "");
      const resolved = host.resolveUrl(finalUrl, href);
      if (
        resolved &&
        (resolved.toLowerCase().indexOf("hubcloud") !== -1 ||
          txt.toLowerCase().indexOf("hubcloud") !== -1)
      ) {
        return await resolveStreamCandidate(resolved, pageHint, finalUrl, visited, depth + 1);
      }
    }
    return [];
  }

  // 4. HBLinks archive page -> resolve each real quality tier (1080p, 720p, 4K, 480p)
  if (finalLow.indexOf("hblinks.") !== -1) {
    const qualityTargets = extractHblinksQualityTargets(body, finalUrl);
    if (!qualityTargets.length) return [];

    const nested = await Promise.all(
      qualityTargets.map(function (t) {
        return resolveStreamCandidate(t.url, t.hint || labelHint, finalUrl, visited, depth + 1);
      })
    );
    const out = [];
    for (let i = 0; i < nested.length; i++) {
      for (let j = 0; j < nested[i].length; j++) out.push(nested[i][j]);
    }
    return out;
  }

  // 5. HubCloud / Gamerxyt two-step extraction
  if (finalLow.indexOf("hubcloud.") !== -1 || finalLow.indexOf("gamerxyt.") !== -1) {
    const pageHint = extractPageFileHint(body, labelHint);
    const anchors = selectElements(body, "a[href]", finalUrl);
    const directStreams = [];

    let sharedFileHint = pageHint;
    for (let i = 0; i < anchors.length; i++) {
      const href = (anchors[i].attrs && anchors[i].attrs.href) || "";
      if (href.toLowerCase().indexOf("r2.cloudflarestorage.com") !== -1) {
        try {
          const fname = decodeURIComponent(href.split("?")[0].split("/").pop() || "");
          if (extractResolutionTag(fname)) {
            sharedFileHint = fname + " " + sharedFileHint;
          }
        } catch (e) {}
      }
    }

    for (let i = 0; i < anchors.length; i++) {
      const href = (anchors[i].attrs && anchors[i].attrs.href) || "";
      const txt = decodeHtmlEntities(anchors[i].text || "");
      const resolved = host.resolveUrl(finalUrl, href);
      const rLow = resolved.toLowerCase();
      const tLow = txt.toLowerCase();

      if (
        rLow.indexOf("r2.cloudflarestorage.com") !== -1 ||
        rLow.indexOf(".r2.dev/") !== -1 ||
        rLow.indexOf(".workers.dev/") !== -1
      ) {
        const srv = tLow.indexOf("fslv2") !== -1 ? "FSLv2" : "FSL";
        let filePart = "";
        try {
          filePart = decodeURIComponent(resolved.split("?")[0].split("/").pop() || "");
        } catch (e) {
          filePart = "";
        }
        directStreams.push({
          url: resolved,
          quality: buildQualityLabel(sharedFileHint, filePart, srv),
          isHls: false,
          headers: { "User-Agent": DEFAULT_UA },
          audioLanguages: detectAudioLanguages(sharedFileHint + " " + filePart),
          subtitles: []
        });
      }
    }

    // Only fall back to Pixeldrain if no R2/FSL direct link was found on this page
    if (!directStreams.length) {
      for (let i = 0; i < anchors.length; i++) {
        const href = (anchors[i].attrs && anchors[i].attrs.href) || "";
        const resolved = host.resolveUrl(finalUrl, href);
        if (resolved.toLowerCase().indexOf("pixeldrain.") !== -1 && resolved.toLowerCase().indexOf("/u/") !== -1) {
          const pd = await resolveStreamCandidate(resolved, sharedFileHint, finalUrl, visited, depth + 1);
          for (let k = 0; k < pd.length; k++) directStreams.push(pd[k]);
        }
      }
    }

    if (directStreams.length) {
      return directStreams;
    }

    // Otherwise hubcloud.*/drive/... -> find gamerxyt / hubcloud.php token URL
    let step2Url = "";
    const urlMatches = body.match(/https?:\/\/[^"'\s<>]+(?:gamerxyt|hubcloud\.php|dl\.php)[^"'\s<>]*/gi) || [];
    for (let i = 0; i < urlMatches.length; i++) {
      if (urlMatches[i].indexOf("token=") !== -1 || urlMatches[i].indexOf("id=") !== -1) {
        step2Url = urlMatches[i].replace(/&amp;/g, "&");
        break;
      }
    }
    if (!step2Url) {
      for (let i = 0; i < anchors.length; i++) {
        const href = (anchors[i].attrs && anchors[i].attrs.href) || "";
        const resolved = host.resolveUrl(finalUrl, href);
        if (
          resolved &&
          resolved !== finalUrl &&
          (resolved.toLowerCase().indexOf("gamerxyt") !== -1 ||
            resolved.toLowerCase().indexOf("hubcloud.php") !== -1)
        ) {
          step2Url = resolved;
          break;
        }
      }
    }

    if (step2Url) {
      return await resolveStreamCandidate(step2Url, pageHint, finalUrl, visited, depth + 1);
    }
  }

  return [];
}

function dedupeItems(list) {
  const out = [];
  const seen = {};
  for (let i = 0; i < list.length; i++) {
    const it = list[i];
    if (it && it.url && !seen[it.url]) {
      seen[it.url] = true;
      out.push(it);
    }
  }
  return out;
}

const provider = {
  meta: {
    id: "hdhub4u",
    name: "HDHub4u",
    version: "2.2.0",
    baseUrl: DEFAULT_BASE_URL
  },

  async getHome(page) {
    const p = Math.max(1, Number(page) || 1);
    const liveBase = await getLiveBaseUrl();

    if (p > 1) {
      const items = await fetchCategoryPath(liveBase, "", p, "");
      return {
        sections: [{ title: "Page " + p, categoryId: "latest", items: items }]
      };
    }

    const fetched = await Promise.all([
      fetchCategoryPath(liveBase, "", 1, ""),
      fetchCategoryPath(liveBase, "/category/web-series/", 1, "Web Series"),
      fetchCategoryPath(liveBase, "/category/bollywood-movies/", 1, "Bollywood"),
      fetchCategoryPath(liveBase, "/category/hollywood-movies/", 1, "Hollywood"),
      fetchCategoryPath(liveBase, "/category/south-hindi-movies/", 1, "South")
    ]);

    const homeItems = fetched[0];
    const webSeriesCat = fetched[1];
    const bollywoodItems = fetched[2];
    const hollywoodItems = fetched[3];
    const southItems = fetched[4];

    if (!homeItems.length && !webSeriesCat.length && !bollywoodItems.length) {
      throw new Error("Failed to load HDHub4u home page");
    }

    const featured = homeItems.slice(0, 15);
    const movieItems = [];
    const homeSeries = [];
    for (let i = 0; i < homeItems.length; i++) {
      if (homeItems[i].type === "SERIES") homeSeries.push(homeItems[i]);
      else movieItems.push(homeItems[i]);
    }
    const mergedSeries = dedupeItems(homeSeries.concat(webSeriesCat));

    const sections = [];
    if (featured.length) {
      sections.push({ title: "Latest Releases", categoryId: "latest", items: featured });
    }
    if (movieItems.length) {
      sections.push({ title: "Movies", categoryId: "movies", items: movieItems.slice(0, 20) });
    }
    if (mergedSeries.length) {
      sections.push({ title: "Web Series & Shows", categoryId: "series", items: mergedSeries.slice(0, 20) });
    }
    if (bollywoodItems.length) {
      sections.push({ title: "Bollywood", categoryId: "bollywood", items: bollywoodItems.slice(0, 18) });
    }
    if (hollywoodItems.length) {
      sections.push({ title: "Hollywood", categoryId: "hollywood", items: hollywoodItems.slice(0, 18) });
    }
    if (southItems.length) {
      sections.push({ title: "South Hindi", categoryId: "south", items: southItems.slice(0, 18) });
    }

    return { sections: sections };
  },

  async getCategory(categoryId, page) {
    const key = String(categoryId || "").trim().toLowerCase();
    const p = Math.max(1, Number(page) || 1);
    const liveBase = await getLiveBaseUrl();

    if (Object.prototype.hasOwnProperty.call(CATEGORY_PATHS, key)) {
      const pathPrefix = CATEGORY_PATHS[key];
      const tag = key === "latest" || key === "movies" || key === "series" ? "" : categoryId;
      const items = await fetchCategoryPath(liveBase, pathPrefix, p, tag);
      return { items: items };
    }

    return await provider.search(categoryId, p);
  },

  async search(query, page) {
    const q = String(query || "").trim();
    if (!q) return { items: [] };
    const p = Math.max(1, Number(page) || 1);
    const liveBase = await getLiveBaseUrl();

    try {
      const apiUrl =
        SEARCH_API_URL +
        "?q=" +
        encodeURIComponent(q) +
        "&query_by=post_title&page=" +
        p +
        "&per_page=24";
      const res = await fetchHttp(apiUrl, liveBase + "/", {
        Accept: "application/json,*/*",
        Origin: liveBase
      });
      if (res && res.ok && res.body) {
        const parsed = JSON.parse(res.body);
        const hits = (parsed && Array.isArray(parsed.hits)) ? parsed.hits : [];
        const items = [];
        for (let i = 0; i < hits.length; i++) {
          const doc = hits[i] && hits[i].document;
          if (!doc || !doc.permalink || !doc.post_title) continue;
          const itemUrl = normalizeHdhubUrl(doc.permalink, liveBase);
          if (isTrailerPost(doc.post_title, itemUrl)) continue;
          const info = parseTitleInfo(doc.post_title, itemUrl);
          const poster = doc.post_thumbnail
            ? host.resolveUrl(liveBase + "/", doc.post_thumbnail)
            : "";
          const genres = Array.isArray(doc.category)
            ? doc.category.filter(function (c) {
                return c && !/movies|dual audio|hindi dubbed|300mb/i.test(c);
              }).slice(0, 4)
            : [];
          items.push({
            id: itemUrl,
            title: info.title,
            url: itemUrl,
            posterUrl: poster,
            backdropUrl: poster,
            type: info.type,
            year: info.year,
            quality: info.quality,
            languages: info.languages,
            genres: genres,
            rating: "",
            synopsis: ""
          });
        }
        if (items.length > 0 || p > 1) {
          return { items: items };
        }
      }
    } catch (e) {
      // Fallback to HTML search below
    }

    const fallbackUrl =
      p === 1
        ? liveBase + "/?s=" + encodeURIComponent(q)
        : liveBase + "/page/" + p + "/?s=" + encodeURIComponent(q);
    const fbRes = await fetchHttp(fallbackUrl, liveBase + "/");
    if (!fbRes || !fbRes.ok || !fbRes.body) return { items: [] };
    return { items: parseCardElements(fbRes.body, liveBase) };
  },

  async getDetails(url) {
    const liveBase = await getLiveBaseUrl();
    const postUrl = normalizeHdhubUrl(url, liveBase);
    const res = await fetchHttp(postUrl, liveBase + "/");
    if (!res || !res.ok || !res.body) {
      throw new Error("Failed to load details (HTTP " + (res ? res.status : 0) + ")");
    }

    const html = res.body;
    const h1Els = selectElements(html, "h1, meta[property='og:title'], title", postUrl);
    let rawTitle = "";
    for (let i = 0; i < h1Els.length; i++) {
      const t =
        (h1Els[i].tag === "meta" && h1Els[i].attrs && h1Els[i].attrs.content) ||
        h1Els[i].text ||
        "";
      if (t && t.trim()) {
        rawTitle = t.trim();
        break;
      }
    }

    const info = parseTitleInfo(rawTitle, postUrl);
    const seasonMatch = rawTitle.match(/\bseason\s*0*(\d{1,2})\b/i);
    const defaultSeason = seasonMatch ? parseInt(seasonMatch[1], 10) : 1;

    let posterUrl = "";
    const ogImg = selectElements(html, "meta[property='og:image']", postUrl);
    if (ogImg.length && ogImg[0].attrs && ogImg[0].attrs.content) {
      posterUrl = host.resolveUrl(postUrl, ogImg[0].attrs.content);
    }
    if (!posterUrl) {
      const imgs = selectElements(html, ".entry-content img, main img", postUrl);
      for (let i = 0; i < imgs.length; i++) {
        const a = imgs[i].attrs || {};
        const src = a["data-src"] || a.src || "";
        if (src && src.indexOf("data:image") !== 0) {
          posterUrl = host.resolveUrl(postUrl, src);
          break;
        }
      }
    }

    let rating = "";
    const imdbMatch = html.match(/IMDb[^0-9]{0,20}(\d(?:\.\d)?)\s*\/\s*10/i);
    if (imdbMatch) rating = imdbMatch[1];

    const genres = [];
    const genreMatch = html.match(/Genre(?:s)?\s*[:\-]\s*([^<\n]{3,90})/i);
    if (genreMatch) {
      const parts = decodeHtmlEntities(genreMatch[1]).split(/[,|\/]+/);
      for (let i = 0; i < parts.length; i++) {
        const g = parts[i].trim();
        if (g && g.length <= 24 && genres.indexOf(g) === -1) {
          genres.push(g);
        }
      }
    }

    let synopsis = "";
    const paras = selectElements(html, ".entry-content p, main p", postUrl);
    for (let i = 0; i < paras.length; i++) {
      const txt = decodeHtmlEntities(paras[i].text || "");
      if (
        txt.length > 70 &&
        !/download|telegram|whatsapp|click here|how to|screenshot|we are truly delighted|released every single day|keep supporting us|^\s*note\b/i.test(txt)
      ) {
        synopsis = txt;
        break;
      }
    }

    const episodes = extractEpisodesFromHtml(html, postUrl, liveBase, defaultSeason);
    const resolvedType = episodes.length > 0 ? "SERIES" : info.type;

    return {
      item: {
        id: postUrl,
        title: info.title,
        url: postUrl,
        posterUrl: posterUrl,
        backdropUrl: posterUrl,
        type: resolvedType,
        year: info.year,
        quality: info.quality,
        languages: info.languages,
        genres: genres.slice(0, 5),
        rating: rating,
        synopsis: synopsis
      },
      episodes: episodes
    };
  },

  async getStreams(url) {
    const liveBase = await getLiveBaseUrl();
    const rawInput = String(url || "").trim();
    const candidates = [];

    const packMatch = rawInput.match(/#galx_pack=([A-Za-z0-9+\/=_-]+)/);
    if (packMatch) {
      try {
        const arr = JSON.parse(safeBase64Decode(packMatch[1]));
        if (Array.isArray(arr)) {
          for (let i = 0; i < arr.length; i++) {
            candidates.push({ url: arr[i], hint: "" });
          }
        }
      } catch (e) {}
    }

    const baseClean = rawInput.split("#")[0];
    if (!candidates.length) {
      if (isStreamHostUrl(baseClean)) {
        candidates.push({ url: baseClean, hint: "" });
      } else {
        const postUrl = normalizeHdhubUrl(baseClean, liveBase);
        const res = await fetchHttp(postUrl, liveBase + "/");
        if (res && res.ok && res.body) {
          const anchors = selectElements(res.body, ".entry-content a[href], main a[href], h3 a[href], h4 a[href], p a[href]", postUrl);
          const seenHref = {};
          for (let i = 0; i < anchors.length; i++) {
            const href = (anchors[i].attrs && anchors[i].attrs.href) || "";
            const label = decodeHtmlEntities(anchors[i].text || "");
            if (/trailer|pack|zip/i.test(label)) continue;
            const resolved = host.resolveUrl(postUrl, href);
            if (isStreamHostUrl(resolved) && !seenHref[resolved]) {
              seenHref[resolved] = true;
              candidates.push({ url: resolved, hint: label });
            }
          }
        }
      }
    }

    const visited = {};
    const limited = candidates.slice(0, 6);
    const nested = await Promise.all(
      limited.map(function (c) {
        return resolveStreamCandidate(c.url, c.hint, liveBase + "/", visited, 0);
      })
    );

    const streams = [];
    const seenBaseUrl = {};
    const seenQualityHost = {};
    for (let i = 0; i < nested.length; i++) {
      for (let j = 0; j < nested[i].length; j++) {
        const s = nested[i][j];
        if (!s || !s.url) continue;
        const canonicalBase = s.url.split("?")[0].toLowerCase();
        const hostKey = getOrigin(s.url).toLowerCase() + "|" + String(s.quality || "").toLowerCase();
        if (seenBaseUrl[canonicalBase] || seenQualityHost[hostKey]) continue;
        seenBaseUrl[canonicalBase] = true;
        seenQualityHost[hostKey] = true;
        streams.push(s);
      }
    }

    const rank = function (q) {
      const low = String(q || "").toLowerCase();
      let r = 40;
      if (low.indexOf("1080p") !== -1) r = 0;
      else if (low.indexOf("4k") !== -1) r = 10;
      else if (low.indexOf("720p") !== -1) r = 20;
      else if (low.indexOf("480p") !== -1) r = 30;
      if (low.indexOf("fslv2") !== -1) r += 0;
      else if (low.indexOf("fsl") !== -1) r += 1;
      else if (low.indexOf("hubcdn") !== -1) r += 2;
      else if (low.indexOf("pixeldrain") !== -1) r += 5;
      else r += 4;
      return r;
    };
    streams.sort(function (a, b) {
      return rank(a.quality) - rank(b.quality);
    });

    return { streams: streams };
  }
};
