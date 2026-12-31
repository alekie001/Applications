// Fetches ESV passages within Crossway's terms: https://api.esv.org/
// Never log the key or a passage.

const ESV_URL = 'https://api.esv.org/v3/passage/text/';

// Half of what Crossway allows (60, 1,000 and 5,000), because counting across
// several copies of the function is not exact.
const LIMITS = [
  { name: 'minute', seconds: 60, max: 30 },
  { name: 'hour', seconds: 3600, max: 500 },
  { name: 'day', seconds: 86400, max: 2500 },
];

const KEEP_SECONDS = 7 * 86400;
const PAUSE_SECONDS = 60;

const failure = (status, error) => ({ status, body: { error } });

/**
 * [store] is a shared cache with get(key) and set(key, value, { ttl }).
 * [references] are the only passages served, which also bounds what is stored.
 */
export function createPassages({ references, store, fetch, key, now = Date.now }) {
  const allowed = new Set(references);
  const running = new Map();

  async function takeTurn() {
    const seconds = Math.floor(now() / 1000);
    const windows = LIMITS.map((limit) => ({
      ...limit,
      id: `count:${limit.name}:${Math.floor(seconds / limit.seconds)}`,
    }));
    const counts = await Promise.all(windows.map(async ({ id }) => (await store.get(id)) ?? 0));
    if (windows.some(({ max }, i) => counts[i] >= max)) return false;
    await Promise.all(windows.map(({ id, seconds: ttl }, i) => store.set(id, counts[i] + 1, { ttl })));
    return true;
  }

  // After a failure nobody asks Crossway again for a while.
  async function pause(status, error) {
    await store.set('pause', { status, error }, { ttl: PAUSE_SECONDS });
    return failure(status, error);
  }

  async function load(reference) {
    const saved = await store.get(`text:${reference}`);
    if (saved) return { status: 200, body: { reference, text: saved } };
    if (!key) return failure(503, 'not_configured');

    const paused = await store.get('pause');
    if (paused) return failure(paused.status, paused.error);
    if (!(await takeTurn())) return failure(429, 'busy');

    let reply;
    let data;
    try {
      const query = new URLSearchParams({
        q: reference,
        'include-passage-references': 'false',
        'include-verse-numbers': 'false',
        'include-first-verse-numbers': 'false',
        'include-footnotes': 'false',
        'include-headings': 'false',
        'include-short-copyright': 'true', // Ends the text with "(ESV)".
        'indent-paragraphs': '0',
      });
      reply = await fetch(`${ESV_URL}?${query}`, {
        headers: { Authorization: `Token ${key}` },
        signal: AbortSignal.timeout(8000),
      });
      if (reply.ok) data = await reply.json();
    } catch {
      return pause(502, 'unavailable');
    }
    if (reply.status === 401 || reply.status === 403) return pause(503, 'not_configured');
    if (reply.status === 429) return pause(429, 'busy');
    if (!reply.ok) return pause(502, 'unavailable');

    const text = Array.isArray(data?.passages) ? data.passages.join('\n').trim() : '';
    if (!text) return failure(404, 'invalid_reference');
    await store.set(`text:${reference}`, text, { ttl: KEEP_SECONDS });
    return { status: 200, body: { reference, text } };
  }

  return async function passage(reference) {
    if (!allowed.has(reference)) return failure(404, 'invalid_reference');
    // People asking for the same verse at once share one request.
    if (!running.has(reference)) {
      running.set(reference, load(reference).finally(() => running.delete(reference)));
    }
    return running.get(reference);
  };
}
