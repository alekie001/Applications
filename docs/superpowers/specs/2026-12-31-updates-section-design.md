# Updates section: design

## Intent
See technology news and find events nearby from inside VisionBoard+, next to
your own events.

## Goals
- The Events card on Home becomes two halves side by side: **My events** (opens
  the Events page, as now) and **Updates** (opens a new Updates screen).
- Updates has two tabs:
  - **Tech:** Hacker News top stories, and popular new GitHub projects.
  - **Nearby:** buttons that open TicketYetu (ticketyetu.com) and Madfun
    (madfun.com).
  - **Social:** buttons for WhatsApp, WhatsApp Business, Facebook, Instagram, X,
    Snapchat and Substack. Each opens the installed app, or its website. Posts and messages are not
    listed: they aren't free for another app to read.
- Tapping a story, project or button opens it in an in-app browser tab.
- Offline, or if a source fails, show the last saved results and say so. One
  source failing does not hide the other.

- Home's daily motivation comes from ZenQuotes' quote of the day, credited on
  screen, fetched once a day. Offline it shows the last one, or a built-in quote.

## Not doing
- Copying event listings off TicketYetu or Madfun.
- Accounts, API keys or a server of our own.
- Location permission, notifications or background refresh.
- A sixth item in the bottom bar.

## Approaches
1. **Open the event sites from the app (chosen).** Reliable; their events are not
   listed in the app.
2. Copy events off their pages. Listed in the app, but breaks when a site changes
   and their terms may not allow it.
3. Ask the sites for access. The proper way to list events, but depends on their
   reply. Can replace option 1 later.

## How
- Hacker News: `hacker-news.firebaseio.com/v0` (`topstories`, then `item/{id}`),
  first 15 stories.
- GitHub: public repository search, projects created in the last 7 days, most
  stars first, first 10. GitHub has no official "trending" feed. Without a key it
  allows 10 searches a minute.
- Fetch when the Updates screen opens and on a refresh button. Keep the last
  successful result of each source on the phone.

## Left to the builder
Networking and caching details, the in-app browser library, and layout within
the existing green and white style. Check that both event sites load on a phone.
