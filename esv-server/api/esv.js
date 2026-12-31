import { readFileSync } from 'node:fs';
import { getCache } from '@vercel/functions';
import { createPassages } from '../lib/passages.js';

const references = JSON.parse(readFileSync(new URL('../references.json', import.meta.url), 'utf8'));

const passage = createPassages({
  references,
  store: getCache({ namespace: 'visionboard-esv' }),
  fetch: globalThis.fetch,
  key: process.env.ESV_API_KEY,
});

/** GET /api/esv?q=John+3%3A16 */
export async function GET(request) {
  const reference = new URL(request.url).searchParams.get('q') ?? '';
  let result;
  try {
    result = await passage(reference);
  } catch {
    result = { status: 502, body: { error: 'unavailable' } };
  }
  return Response.json(result.body, {
    status: result.status,
    headers: { 'Cache-Control': result.status === 200 ? 'public, max-age=0, s-maxage=86400' : 'no-store' },
  });
}
