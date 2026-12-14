# KaoriReader

[![Download the latest APK](https://img.shields.io/github/v/release/Grandpa2137/KaoriReader?label=download%20APK&style=for-the-badge&color=6A54C8&logo=android&logoColor=white)](https://github.com/Grandpa2137/KaoriReader/releases/latest)

[![Android](https://github.com/Grandpa2137/KaoriReader/actions/workflows/android.yml/badge.svg)](https://github.com/Grandpa2137/KaoriReader/actions/workflows/android.yml)

An Android EPUB reader with a companion who reads **with** you — and who is not allowed
to spoil the book.

No account, no server, no telemetry. Your books, your progress and your API key stay on
your phone.

![Library, page turns and smooth scrolling](docs/demo.gif)

*Twelve seconds, nothing sped up: the library, a page turn, then scroll mode.*

| Library | Reader |
|---|---|
| ![Library](docs/screens/library.png) | ![Reader](docs/screens/reader.png) |

| Companion | Stats |
|---|---|
| ![Chat](docs/screens/chat.png) | ![Stats](docs/screens/stats.png) |

---

## What it does

**Reader**
- EPUB 2/3 with illustrations — inline in scroll mode, a full page in page mode. By default they
  sit **at the end of a chapter**, so opening a chapter spoils nothing; Settings → Reading →
  Illustrations switches them back to the start (the order in the printed book)
- two reading modes: pages or continuous scroll, both surviving chapter boundaries
- library with collections, multi-select, folder import (SAF)
- full-text search **inside a book** and **across the whole library**, jumping to the exact line
- bookmarks with exact position, reading progress that never gets lost
- built-in TTS: reads a page aloud and turns to the next one
- **reading marks**: long-press the title in the reader to declare "read up to here" or
  "unread from here" — for the days you read the same book somewhere else. The mark stays
  where you put it: it is not re-added when you open the book again
- **select and copy text**: long-press a word in the reader (pages or scroll), drag the
  handles, copy it — Japanese too. The selection menu is **Copy** and **Glossary**: the
  picked fragment lands in the glossary form's "as written" field, ready for its translation
- **stats that mean something**: pages read, this week, streak in days, minutes, and how much
  of it you spent with her
- **auto-collections**: the library groups series by title (tomes, "Vol. 3", "fixed" suffixes),
  so a 20-volume series becomes one shelf without any manual work
- **multi-select**: pick a dozen books, drop them into a collection or delete them at once
- **home-screen shortcut** from Settings, pointing straight at the app

**Companion (bring your own key)**

![Kaori answering a question about the page you are on](docs/demo-chat.gif)

*She reads with you: the question is about a page already read, and the answer comes from that
text. Nothing sped up — that is her typing, on a real phone.*

- any OpenAI-compatible endpoint: OpenAI, OpenRouter, DeepSeek, Groq, or your own URL —
  **including a server on your own network over plain http** (`localhost`, `10.x`, `192.168.x`,
  `172.16–31.x`, `*.local`), which is everything a local LM Studio / Ollama / LocalAI needs.
  Anything outside your LAN must be `https`, and the app refuses plain http to the internet
  before a single byte leaves the phone
- **she thinks before she answers** — on DeepSeek (`thinking`) and on OpenRouter (`reasoning`), chat
  and translation; memory updates stay cheap. It is a **setting you can switch off** — and the
  toggle only appears on providers that actually have such a field, so nobody is promised a
  switch that does nothing. The clock is also given to her as ready-made numbers, so she stops
  inventing "17 minutes ago"
- she sees the book you are reading, reacts to it, argues about characters
- **spoiler guard** — she only receives the text you have actually read. Skipped pages are
  not in her context at all, so she cannot leak them, even if the model has seen the book
  during training
- **local memory** — facts, open threads and conversation summaries, stored on the device
  (no vector database, no embeddings, no network beyond the model call)
- **personas** — Kaori (built in) or your own: name, emoji, language, tone, rules.
  A description is enough; the model fills in the rest. Or duplicate Kaori's card and rewrite
  it — it lands in the editor as plain text, not as a locked black box. Keep as many as you
  like and switch in Settings → Persona: **each persona has its own memory** (facts, open
  threads, summaries are stored per persona), so they never share what they were told and
  wiping one leaves the others alone
- **she can look things up** — paste a URL into the chat and she fetches and reads that page
  (plain HTML, or data hidden in the page's JSON), so you can ask about an article without
  copying it by hand. Only `https://` links are fetched, and never an address from your own
  network — a pasted `http://192.168.1.1/…` is refused, so she cannot be used to read your
  router or NAS. Redirects are followed one hop at a time and every hop is checked again, so a
  public page cannot bounce the request into your LAN
- **she can see pictures** — attach a photo to a message, and book illustrations from the part
  you have already read are sent along with the text, so she comments on the image itself
- **translate the page or the whole chapter** — the 文 button in the reader sends what you are
  looking at to the model (no persona, no memory, no spoilers). It is not a literal "translate
  this": the prompt is written as a **literary translator of light novels** —
  - idioms, slang and wordplay are rendered by their effect, not their words (*高嶺の花* →
    "out of my league", *キラキラ女子* → "the sparkly popular-girl type"); a Japanese saying
    named out loud gets the target-language idiom, never a literal picture with an explanation
  - the narrator keeps their voice (casual, witty teenager — no "obstruct", "indulge",
    "descended"), dialogue keeps its attitude, long sentences are rebuilt and split
  - Japanese **names and honorifics stay exactly as written** — `-san`, `-chan`, `-kun`,
    `-sama`, `senpai`, `onii-chan`, `onee-chan`, `ojisan` — in Japanese name order; never
    "Mr.", "big brother"
  - **token-sized chunks** (not character-sized), and the tail of the previous chunk rides
    along as read-only context, so names, tone and pronouns do not change halfway through
  - translation **thinks first** — the same Thinking switch as the chat (on DeepSeek and
    OpenRouter); without it models drift back to MTL
  - **copy-edit pass**, on by default: a second call rewrites the finished draft into natural
    prose — fixing calques, stiff sentences, repeated pronouns and flat dialogue. It costs 2×,
    one tap to switch off
- **translator glossary** — pin a term once (a name, a title, an honorific, a skill) and every
  translation uses it exactly as written. Entries can be for this book only or for all books;
  only the ones that actually appear in the text are sent. Editing the glossary re-translates
  (the cache key includes it), and a name you never put in stays untouched
- the dialog tells you **how many tokens it will cost** before you spend anything
- the result opens on its own full screen in your reading font, with copy to clipboard and
  **19 languages** to pick from. Translations are **cached on the device**: the same text, language
  and glossary never costs twice, the header says `saved, 0 tokens`, and Settings shows how much
  space they take (with a Clear button)
- Tap **Read** and the translated chapter opens in the reader as its own document — real pagination,
  chapter title, page counter and TTS — while the original book is left completely untouched;
  the back arrow returns you to where you were in the original
- **her language** — chips in the chat (auto / EN / PL / JA) change the language she answers in,
  for this conversation only, without touching the persona. On *auto* the app detects the
  language of your last message itself and tells her to stay in it, so she no longer drifts
  back to Polish in the middle of an English conversation. The microphone follows the same
  choice (EN → `en-US`, PL → `pl-PL`, JA → `ja-JP`, auto → your phone's language)
- **she plays the scene** — write what you do in `*asterisks*` and she answers in the same place
  and moment: a short `*beat*` of her own, then her line. She never narrates you, never writes
  your lines, never announces "roleplay", and skips the asterisks if your message had none
- **she is here, not "far away"** — no kilometres, no time-zone jokes about how far apart you
  are, and no telling you to drop it. The distance is simply not a subject she has
- **her jokes hold together** — she reads the line back before sending: no sentence whose reason
  argues against its own point, and never a visible "no wait, that's backwards" about herself
- **cheap long chats** — the system prompt is byte-identical on every turn, so your provider's
  prompt cache survives: you pay full price for the persona once, then mostly for the new tokens.
  The clock and the language hint ride at the end of your message, where they cannot break it
- **chat memory you can size** — Settings → Chat memory: 16k / 64k / 160k / 500k characters of the
  conversation are sent (16k is the cheapest default, about 50 messages; 500k is a whole long
  conversation). Whatever falls out of the window is not just dropped — a short compressed recap
  of it goes along as memory. If a request does not fit the model's window, the app retries with
  half the history instead of failing
- strict in-character mode: no "as an AI", no meta-commentary, no lists
- every reply is written in her voice; translation or language switching happens only when you
  ask for it in the message

> What she cannot do: fetch a page you did not paste, read the rest of the book ahead of you,
> or send anything anywhere except your own configured endpoint — plus, for the built-in
> persona only, a keyless Open-Meteo weather lookup (see Privacy).

**Small things that make it feel finished**
- replies arrive in bursts, like someone actually typing — not one giant wall of text
- every book gets its own chat thread, plus one "just talking" thread with no book at all
- the memory screen lists every fact, open thread and summary, each one deletable, plus a
  one-button wipe — you can see exactly what she knows
- reading keeps the screen awake; time spent is counted for the stats
- persona builder works **without an API key** too: describe her in a sentence and the fields
  are filled from a template, so the app is usable the minute it is installed
- "in-character mode" can be switched off in Settings if you would rather have a plain assistant
- five themes, three fonts, text size, pages or continuous scroll — per device, not per book

**Your data**
- export/import backup of progress, collections, bookmarks and stats (JSON)
- memories are viewable and deletable one by one, or wiped entirely — per persona
- translations are cached on the phone and can be cleared from Settings at any time
- the translator glossary (and everything else) is plain JSON on the phone, never uploaded
- API keys encrypted with Android Keystore, `allowBackup=false`
- every JSON store is written **atomically** (flushed to `tmp`, then renamed; the previous
  version kept as `.bak`), and if a file will not parse the app **loads the `.bak` and repairs
  the main file** before giving up — a crash mid-save cannot wipe your reading progress or the
  read-ranges the spoiler guard depends on. Only if both copies are unreadable is the file
  moved aside (`*.corrupt-<timestamp>`), never silently overwritten. Progress saves are
  serialised, so two quick saves cannot overwrite each other.

---

## Install (no PC, no cable)

1. On your phone, open the **[latest release](https://github.com/Grandpa2137/KaoriReader/releases/latest)**
   — that link always points at the newest build, so it cannot go stale.
2. Download the `KaoriReader-<version>.apk` file attached to it.
3. Tap the downloaded file. Android will ask once to allow installs from this source —
   allow it for the browser you used, then tap **Install**.
4. The app is now on your home screen. No account, no sign-in, no cable.

Updates work the same way: download the newer APK and install it over the old one —
books, progress, collections and memory stay in place.

### Automatic updates (Obtainium)

[Obtainium](https://github.com/ImranR98/Obtainium) installs apps straight from a GitHub repo
and tells you when a new release appears.

1. Install Obtainium (its own APK is on its releases page).
2. Add app → paste `https://github.com/Grandpa2137/KaoriReader` → Add.
3. From then on every new `KaoriReader-x.y.z.apk` release shows up as an update.

The file you already installed can stay — same signing key, so it updates in place.

---

## The one thing you have to set up: an API key

The reading part works the moment you install it. **Talking to her does not** — she is not
bundled and there is no server of mine behind her. You point the app at an AI provider and use
your own key. Here is what that means, in plain words. (The app shows a shorter version of this
once, on first launch, and again in Settings → API KEY.)

**What a key is.** A long string that works like a password to an AI service — usually starting
with `sk-`, something like `sk-1a2b3c4d…`. The app uses it to send your messages to the model
**on your behalf**. There is no account in this app and nothing to sign up for here.

**Where to get one.** Sign up with a provider — DeepSeek, OpenRouter, OpenAI, or any
OpenAI-compatible service — open their **API keys** (sometimes *API tokens*) page, create a key
and copy it. Those panels get redesigned all the time, so I deliberately do not walk through
someone else's website step by step: look for "API keys" and a "Create" button.
For a cheap start: `platform.deepseek.com`, sign up, top up, API keys → create.

**What it costs.** Per use, not a subscription. One message is a fraction of a cent; a whole
evening of chatting is usually less than a coffee. **About $5 of credit is plenty to start** —
that is what I keep on my own account and top up when it runs low.

**Keep it safe.** Never show it to anyone, never paste it into a chat, an issue or a screenshot.
If your provider lets you set a **spending limit**, set one — that caps the damage of a leaked
key. Here it is encrypted with the Android Keystore, backups are disabled, and it leaves the
phone only inside the requests you make to that provider.

**Check it before you need it.** Settings → API KEY → **Test connection** sends one minimal
request and tells you what happened: works, key rejected, no credit on the account, wrong model
name, or rate limited. A whole class of "it does not work" becomes one sentence.

---

## Build

```bash
# requirements: JDK 17, Android SDK 35, Gradle 8.9
cd android
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Windows:

```powershell
$env:JAVA_HOME='C:\path\to\jdk'
cd android
gradle assembleDebug --no-daemon
```

`local.properties` with `sdk.dir=...` is required (or set `ANDROID_HOME`).

Tests (no device, no network):

```bash
cd android
./gradlew testReleaseUnitTest
```

The suite (123 tests) covers the parts that must not break: `ReadRanges` (the spoiler guard —
ranges, merging, gaps, the 400-range cap and `textOf`), `TextChunks` (token estimate and
chapter splitting — both by characters and by tokens, so a long chapter is never cut in half
and a CJK chunk never overflows the answer budget), `Endpoints` (https everywhere,
plain http only on private hosts — including the ranges just outside the private blocks),
`detectLang` (which language the last message is in), `testVerdict` (what "Test connection"
says for 401, no credit, wrong model, rate limit and an unknown error — and that a plain
`http://` address to the internet is refused before the key is ever sent), `nextHop` (a redirect
that points at plain http, a private address or `*.local` is refused before the request is made)
and the data layer —
`AtomicJson` (temp file + rename, `.bak` of the previous version, recovery from `.bak` when the
main file is broken, quarantine when both are), `ProgressStore`
(corrupt JSON is set aside instead of being overwritten with an empty map),
`TranslationStore` (cache keys, no leaking between books), `GlossaryTest` (the glossary cache
key: same entries give the same key, different order does not matter, changing a term changes
the key), `imagesVisible`
(illustrations obey the same rule as the text: guard off → whole book, read ranges → only what
sits inside them, no ranges yet → up to the current chapter) and `Backup.readRanges`
(what a restored backup is allowed to mark as read).

---

## How the spoiler guard works

The app never asks the model to "please not spoil". It simply does not send the text.

![Asking how the book ends, at 48% read](docs/demo-spoiler.gif)

*Asked how the book ends at 48% read. She has not been sent the ending, so she does not have
one to give — and she says so instead of inventing it.*

1. Every page you actually dwell on (≥2 s) is recorded as a character range.
   Jumping with the table of contents or search marks nothing.
2. Those ranges are merged into a per-book set of read ranges.
3. When you write to the companion, she gets only the text from those ranges — **and only the
   illustrations that sit inside them**. An image from a chapter you skipped, or from a page
   below your current position, is never attached. Text and images are decided by one function
   (`ReadRanges.imagesVisible`), so the two can never drift apart: turn the guard off and she
   gets the whole book including the pictures; on a book from before read ranges existed, both
   fall back to "everything up to the chapter you are in".
4. Memories never store plot — only durable facts about you — so a summary of chapter 30
   cannot leak at chapter 2.

You can see exactly what she has been given: the badge in the chat header opens a preview
of the text that was sent.

**What it does not do.** The guard decides what she is *sent*, not what she *already knows*.
If you read chapters 1–30 and then tap "mark unread from here" at chapter 20, the guard will
stop sending 20–30 — but the earlier messages are still in the chat history, and anything she
learned there is still in her memory until you clear it (chat: the `clear` next to the thread;
memory: Settings → Memory → *Erase all memory*). It is a boundary on the model's input, not an
amnesia button. There is also nothing to stop a model from guessing a plot it was trained on —
the guard removes the evidence, not the possibility of a lucky guess.

---

## What it deliberately does not do

Being explicit here saves everyone a review comment:

- **no cloud, no sync, no account.** There is no KaoriReader server. Move to a new phone by
  exporting a backup.
- **no bundled model.** You bring the key, so there is no subscription and nothing to break
  when someone else's pricing changes.
- **no DRM.** It opens normal, unencrypted EPUB 2/3 files. PDF, MOBI, AZW3 and CBZ are not supported.
- **no voice chat.** Text to speech reads the book aloud, and for your own messages you can
  dictate with your phone's speech recognizer (in the language of the chat chips: EN / PL / JA) —
  the app asks the system recognizer, it has no microphone permission of its own. There is no
  spoken conversation.
- **translation is per page or per chapter**, on request. There is no "translate the whole book
  in one go" button: that is dozens of calls and a bill, and it belongs on a desktop.
- **the companion is not a search engine.** She reads what you paste and what you have read;
  she does not browse on her own.
- **no Play Store.** The APK lives in Releases, and Obtainium handles updates.

---

## Privacy

- No analytics, no crash reporting, no remote config.
- The only outbound requests are the ones you trigger: the model API you configured and an
  optional page fetch when you paste a link.
- The built-in Kaori persona also asks Open-Meteo for the weather in her town, so she can
  mention it — one small keyless request, cached for 30 minutes. Custom personas never do
  this.
- Keys live in Android Keystore; backups are excluded (`allowBackup="false"`).
- The manifest allows cleartext traffic, because Android cannot whitelist IP ranges — but the
  app checks every address in code: `http://` is accepted **only** for private hosts
  (`localhost`, `127.x`, `10.x`, `192.168.x`, `172.16–31.x`, `169.254.x`, `*.local`), and
  everything else has to be `https://`. Settings shows an explicit warning while a plain-http
  address is in use. `EndpointsTest` covers the ranges, including the ones just outside them.

---

## Licence

MIT. EPUB files are yours — none are shipped with the app.

---

## Credits

Made by **Grandpa** — and honestly labelled: this app was **vibecoded**.

That means the architecture, the decisions and every test on a real phone were driven
by a human, while large parts of the code were written in pair-programming sessions
with an AI assistant. If you find something that looks like it was written by a person
who was having fun rather than following a spec — that is exactly what happened.

The persona text of Kaori is original writing. The app ships no book content and no voice
model, and it has no server of its own.

Kaori is an original character, and the app icon is original artwork — both are covered by
the MIT licence above, so the whole package (code, persona text, artwork) can be forked and
redistributed under the same terms.
