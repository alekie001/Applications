import assert from 'node:assert/strict';
import { test } from 'node:test';
import { createPassages } from '../lib/passages.js';

const PLACEHOLDER = 'Placeholder passage. (ESV)';

function setUp({ key = 'test-key', reply = () => Response.json({ passages: [PLACEHOLDER] }) } = {}) {
  let time = 0;
  const saved = new Map();
  const calls = [];
  const store = {
    async get(id) {
      const entry = saved.get(id);
      return entry && entry.until > time ? entry.value : null;
    },
    async set(id, value, { ttl }) {
      saved.set(id, { value, until: time + ttl * 1000 });
    },
  };
  const references = Array.from({ length: 6000 }, (_, i) => `Book ${i}:1`);
  const fetch = async (url, options) => {
    calls.push({ url: new URL(url), options });
    return reply(calls.length);
  };
  const passage = createPassages({ references, store, fetch, key, now: () => time });
  return { passage, calls, wait: (seconds) => { time += seconds * 1000; } };
}

test('asks the official service and returns its text unchanged', async () => {
  const { passage, calls } = setUp();
  assert.deepEqual(await passage('Book 1:1'), { status: 200, body: { reference: 'Book 1:1', text: PLACEHOLDER } });
  assert.equal(calls[0].url.origin + calls[0].url.pathname, 'https://api.esv.org/v3/passage/text/');
  assert.equal(calls[0].url.searchParams.get('q'), 'Book 1:1');
  assert.equal(calls[0].options.headers.Authorization, 'Token test-key');
});

test('asks once for a verse, then uses the saved copy for a week', async () => {
  const { passage, calls, wait } = setUp();
  await Promise.all([passage('Book 1:1'), passage('Book 1:1')]);
  await passage('Book 1:1');
  assert.equal(calls.length, 1);
  wait(8 * 86400);
  await passage('Book 1:1');
  assert.equal(calls.length, 2);
});

test('refuses references the app does not use, without asking', async () => {
  const { passage, calls } = setUp();
  assert.equal((await passage('Genesis 1')).body.error, 'invalid_reference');
  assert.equal(calls.length, 0);
});

test('reports a passage the service does not know', async () => {
  const { passage } = setUp({ reply: () => Response.json({ passages: [] }) });
  assert.equal((await passage('Book 1:1')).body.error, 'invalid_reference');
});

test('reports a missing key without asking', async () => {
  const { passage, calls } = setUp({ key: '' });
  assert.equal((await passage('Book 1:1')).body.error, 'not_configured');
  assert.equal(calls.length, 0);
});

for (const [status, error] of [[401, 'not_configured'], [403, 'not_configured'], [429, 'busy'], [500, 'unavailable']]) {
  test(`after a ${status} it pauses for a minute, then tries again`, async () => {
    const { passage, calls, wait } = setUp({
      reply: (n) => (n === 1 ? new Response('', { status }) : Response.json({ passages: [PLACEHOLDER] })),
    });
    assert.equal((await passage('Book 1:1')).body.error, error);
    assert.equal((await passage('Book 2:1')).body.error, error);
    assert.equal(calls.length, 1);
    wait(61);
    assert.equal((await passage('Book 1:1')).status, 200);
  });
}

test('a network failure or unreadable reply counts as unavailable', async () => {
  const broken = setUp({ reply: () => { throw new Error('offline'); } });
  assert.equal((await broken.passage('Book 1:1')).body.error, 'unavailable');
  const garbled = setUp({ reply: () => new Response('<html>') });
  assert.equal((await garbled.passage('Book 1:1')).body.error, 'unavailable');
});

test('stays under the minute, hour and day limits', async () => {
  const { passage, calls, wait } = setUp();
  let next = 0;
  const ask = async (times) => {
    for (let i = 0; i < times; i++) await passage(`Book ${next++}:1`);
  };
  await ask(60);
  assert.equal(calls.length, 30);
  for (let minute = 1; minute < 60; minute++) {
    wait(60);
    await ask(35);
  }
  assert.equal(calls.length, 500);
  for (let hour = 1; hour < 24; hour++) {
    wait(3600);
    for (let i = 0; i < 6; i++) {
      await ask(31);
      wait(60);
    }
    wait(-360);
  }
  assert.ok(calls.length <= 2500);
  assert.ok(calls.length > 1000);
});
