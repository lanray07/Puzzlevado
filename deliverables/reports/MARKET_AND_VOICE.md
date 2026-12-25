# Audience and release matrix

Personal photos are an established category feature. [Magic Jigsaw Puzzles](https://apps.apple.com/us/app/magic-jigsaw-puzzles-games/id439873467) advertises photo puzzles and difficulty options. The proposed differentiator is reuse of a family picture across four offline games, shared tablet profiles and a simple large-piece option. Demand, willingness to pay, conversion and retention are hypotheses. A limited exact-name search produced no clear match. That is not trademark clearance.

## App and listing scope

The app has 22 selectable regional configurations. See localization.csv for key coverage and deliverables/store-assets/metadata for draft descriptions and feature copy. Settings use device locale on first launch, a manual override and an English fallback. User album names remain unchanged. The rendering engine uses physical coordinates independent of reading direction.

[Amazon international distribution](https://developer.amazon.com/docs/app-submission/distribute-your-app-internationally.html) distinguishes store languages, device languages and customer marketplaces. Prepare Dutch, Australian and US English, French, German, Italian, Japanese, Polish, Brazilian and European Portuguese, Spanish and Swedish for console review. Confirm UK and Indian English, Latin American Spanish and Canadian French mapping in the console. Arabic, Hindi, Indonesian, Turkish, Korean and Chinese app resources do not establish listing or marketplace support. No countries, store languages or device models have been approved for submission. Do not equate an app locale with a sales territory.

| Capability | Evidence and boundary |
|---|---|
| Fire OS | KFTRWI API 28 gameplay checked. Full model and firmware coverage NOT TESTED. |
| Generic Android | API 26 minimum, target API 35, compile API 36 |
| Speech input | BLOCKED on KFTRWI because Android reported no recognition service. PASS for English touch fallback without a microphone request. Actual recognition across locales is NOT TESTED. |
| Speech output | NOT TESTED for every locale and device, TTS language availability checked before speaking |
| Accessibility | NOT TESTED for TalkBack, switch access and expanded text per locale |
| Family disclosures | NOT TESTED for regional legal suitability |
| Terminology | Main navigation, four modes, play instructions and confirmation copy curated, remaining machine drafts require review |

## Assistant and measurements

Local recommendations rank the four modes by completed sessions and choose an unfinished gallery subject, falling back to the daily index. Commands use exact, case-insensitive matches of visible localised phrases. Allowed menu actions are opening Create, Home, Collections, Daily and mode setup. Play supports pause, continue, preview, hint and home. No remote model receives player input or photos. Test recognition denial, provider absence, wrong language, unsupported voices, no match and child mode before enabling in public distribution.

Local completion counts and times come from saved sessions. Proposed opt-in events for future review are onboarding completion, first puzzle start, completion by mode and size, day-seven return, purchase attempt, store-confirmed purchase and cancellation. Never collect names, images, voice transcripts, album titles or persistent advertising identifiers. No analytics service, revenue, user counts or conversion forecasts are reported.
