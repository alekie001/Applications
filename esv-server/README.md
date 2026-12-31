# ESV server

A small function that fetches the daily verse in the ESV for the app, so the API key never reaches a phone.
It only answers for the verses in `references.json`, which must match `app/src/main/assets/bible_verses.json`.
A unit test in the app checks that.

It is running as the Vercel project `visionboard-esv`, at https://visionboard-esv.vercel.app. To change the key,
edit `ESV_API_KEY` in that project's settings and redeploy.

## Setting it up again

1. Create a key at [api.esv.org](https://api.esv.org/). The free service is for non-commercial use only, so the app
   must stay free, without adverts, sales or donations.
2. In Vercel, import this repository and set **Root Directory** to `esv-server`.
3. Under Settings, Environment Variables, add `ESV_API_KEY` for Production. Never put it in a file here.
4. Deploy. Then put the address in `gradle.properties`, for example `esvServerUrl=https://your-project.vercel.app`,
   and build the app again.

Until then the app says that the ESV isn't available and keeps showing the World English Bible.

## Limits

Crossway allows 60 requests a minute, 1,000 an hour and 5,000 a day. The function stops at half of each, keeps
passages for a week, and waits a minute after any failure. Run the tests with `npm test`.
