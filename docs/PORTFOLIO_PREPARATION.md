# HomeGo — Portfolio preparation report

HomeGo is the project author’s personal Android graduation project from 2025. This report records the later Codex-assisted preparation and verification. HomeGo explores a vacation-rental marketplace with property discovery, listing management, favorites, booking and messaging. The original application is written in Java with XML Android layouts.

This portfolio copy includes a dedicated offline demo built around the original `Home` and `ChatMessage` models and original HomeGo XML screens, cards, message layouts and artwork. The original service-backed activities remain in `app/src/main` for review. The demo launcher and local data logic are in `app/src/portfolio` and are the only HomeGo screens enabled in the default application manifest.


## Authorship and scope

The project author developed the original HomeGo Android graduation project in 2025, including its service-backed Java implementation, XML screens, branding and project materials. Codex assisted in the later portfolio preparation: creating an independent copy, removing embedded access credentials, configuring an offline demo, connecting existing layouts to fictional local data, validating builds and emulator flows, fixing demo defects, replacing undocumented visual assets and organizing this submission. The offline demo logic and preparation report are AI-assisted work.

## Technologies

- Java 8 source and target compatibility; Android XML layouts, AndroidX, Material Components and RecyclerView.
- Gradle 8.9, Android Gradle Plugin 8.7.0, compile and target SDK 34, minimum SDK 30 (Android 11).
- Original integrations: Firebase Authentication and Realtime Database, Google Play Services Location, Volley, external Stripe Checkout, JavaMail/SMTP, Firebase Cloud Messaging and Lottie.
- The portfolio build compiles the preserved service-backed source. It omits the Google Services plugin and the unused Stripe Android, Firebase Messaging and JavaMail client libraries. The local demo has no server dependency.

## Build locally

Requirements: Android Studio's bundled JDK 21 (the version used for verification), Android SDK Platform 34, installed Android build tools, Gradle 8.9 Wrapper distribution and the matching Gradle dependency cache. The original SDK and dependency versions are retained. No Firebase configuration, Stripe credentials or SMTP settings are required for this build.

On macOS, with Android Studio installed in its standard location:

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew assembleDebug --offline
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. The separate application ID is `com.daniel.homego.portfolio`, with launcher label `HomeGo Demo`. An existing installation of the original app can therefore remain separate. Use an Android 11 or newer emulator or test device to demonstrate the APK after authorizing its installation.

Offline builds require all dependencies and the wrapper distribution to be available locally. If they are missing, stop and obtain approval for an online dependency setup separately. Build outputs and local configuration are excluded by `.gitignore`.

## Offline demo

Every screen has an offline-demo label. All seed properties, host identifiers and chat responses are fictional; use fictional data in the publish form and the chat field. Both the local catalog and conversation are held in memory for the current app session, with a ViewModel retaining them across configuration changes. Restarting the session resets the sample data. No location permission, camera or live login is needed. An earlier private QA build used interior crops from the author’s original 2025 project book (PDF version 2, pages 72 and 100). Because their licensing provenance was undocumented, those crops and the media showing them were replaced during submission preparation. The final seed listings use newly generated fictional interior illustrations. Newly published properties display a project-local vector home icon.

1. **Explore** — search by property title or location; filter by Wi-Fi, pool or beach.
2. **Property details** — open a listing to view its description, amenities and weekday/weekend prices.
3. **Publish** — use the original title/description, pricing and review layouts in a three-step offline flow. Enter fictional details and a positive weekday rate, adjust the weekend premium, review and publish to the local catalog. The new listing appears in Explore.
4. **Favorites** — add or remove a property and switch to the Favorites list.
5. **Local chat** — send a message to a fictional host and see a labeled simulated reply using the original message layouts. This is a same-device, in-memory simulation, with no second account, remote delivery or push notification.

Email, reservations and payments are disabled in the offline launcher. The demo never opens a payment success screen. The original multi-step publishing flow, Firebase-backed navigation, account management, maps, photo uploads and booking screens remain available for source review; the offline controllers do not establish that those original service-backed flows work end to end.

## Service configuration and credential remediation

The original `google-services.json` and personal `local.properties` are excluded from this copy. `config/google-services.json.example` and `config/services.properties.example` are templates with fictional identifiers or empty endpoints. The original checkout and notification endpoints are separated into blank `BuildConfig` fields; the portfolio build deliberately keeps them disabled and does not load service configuration. A future service-enabled build must be configured and reviewed separately. The offline manifest removes the Internet permission, Firebase's automatic initialization provider, Firebase authentication callback activities and the relevant service registration. It also disables cleartext traffic and backup.

The original Firebase Android client configuration contained project ID/number, storage bucket, app ID, package name and a client API key. A client API key identifies a Firebase project/application and is not evidence of a private server credential. No service-account private key, client secret or refresh token was identified in that file. Realtime Database/Storage security rules, API restrictions and account permissions are not available in this local copy and have not been verified. Use a separate Firebase project with synthetic data if live features are ever demonstrated.

The old source embedded an SMTP authentication credential. All three call sites were replaced with local demo notices; a locally generated verification code may be shown on-screen and no receipt email is sent. The internal SMTP client implementation and JavaMail dependencies were removed. Revoke or replace the exposed SMTP app password at the email provider, as it is present in older source, APKs and the project book. The Firebase client API key should be reviewed for appropriate API and app restrictions; rotate it if the provider review identifies a need. No account credentials were changed during preparation. Do not reuse a Stripe secret or SMTP credential in an Android client. The original backend and its credentials have not been recovered or verified.

## Verification performed locally before final asset replacement

- Reviewed the Gradle scripts and wrapper settings before running the build. Used Gradle 8.9 and Android Studio JDK 21 in offline mode with a temporary copy of the installed dependency cache. No dependencies or upgrades were downloaded.
- The first attempt failed before building due to the sandbox rejecting Gradle's local daemon socket. Re-running with the permitted local socket completed successfully (43 seconds). After tightening the offline manifest, removing unused service SDK dependencies and extracting the local conversation logic, the final `./gradlew assembleDebug --offline` succeeded (29 seconds; 32 actionable tasks, 16 executed and 16 up-to-date). The Java 21 compiler reported the existing Java 8 source/target deprecation warnings.
- Compiled and ran a standalone Java smoke harness against the actual `DemoCatalog`, `DemoConversation`, `Home` and `ChatMessage` classes. All 15 assertions passed. They covered the three seeds, case-insensitive search, details, amenity filtering, no results, local publication and price retention, favorite add/remove, invalid listing fields/prices, empty chat rejection, simulated reply, speaker roles and local conversation history.
- Inspected the generated APK with Android SDK `aapt`: application ID `com.daniel.homego.portfolio`, minimum SDK 30, target SDK 34, correct portfolio launcher, and no `android.permission.INTERNET`. The merged manifest has no Firebase auto-init provider or original payment activity. Scanned the APK entries and the project source for the exact original SMTP and Firebase configuration values; no matches were found.
- Verified the 149 original source/configuration files against the existing original ZIP; all matched. No original Android project files were modified.

The APK was installed and exercised on a fresh local emulator using the already installed Pixel 9 Pro/API 35 system image. The AVD had fresh userdata, no Google account and airplane mode enabled, with Wi-Fi and mobile data disabled. No physical device was used and no SDK components were installed during this pass.

**On-device UI verification (December 30, 2026):**

- Explore displayed the original-style listing cards, typed search and the Pool filter. A nonexistent query displayed the centered original empty-result illustration, and clearing the query restored results.
- Property details opened from a card. Vertical scrolling exposed the description, location and amenity chips. The booking control was visually gray and disabled; no success/payment activity was exposed.
- Wishlist went from its original empty state to a populated list after adding a listing; removing it restored the empty state. Back navigation restored the previously typed search.
- The three-step publishing flow rejected a blank title and missing price, preserved the draft when moving backward, calculated ₪540 from a ₪450 weekday price and a 20% weekend premium, displayed the review, published a fictional listing and reopened that listing with its entered description and location.
- Chat rejected blank input, accepted a typed local message, rendered the original outgoing/incoming message bubbles and a clearly labeled simulated host reply. The keyboard was dismissed normally, and returning from chat opened the originating listing.
- The visual version built successfully offline (18 seconds). After centering the empty state, making the disabled booking button unambiguous and refining validation feedback, the final `./gradlew assembleDebug --offline` succeeded (12 seconds; 32 actionable tasks, 4 executed and 28 up-to-date). The final APK was reinstalled, and the search-empty/restore and disabled-booking state were rechecked successfully. The final recorded run also completed search/filter, detail, wishlist, chat, publishing review and the new listing in Explore. No HomeGo crash entry was found in the fresh emulator crash buffer. The emulator was shut down after verification.

The original template unit/instrumentation tests were not executed, and the external-service workflows were not exercised. No Firebase, Stripe, SMTP or other live service was contacted, and no real payment, identity verification, remote chat or notification delivery was tested.

## Visual comparison with the 2025 project book

The comparison used portrait screenshots in the original 118-page PDF, version 2. The old screenshots remain outside this copy.

| Original screens (PDF pages) | Preserved in offline demo | Current differences |
| --- | --- | --- |
| Explore/search (72, 100) | Original `activity_search_home`, search card, tabs, `item_home`, HomeGo blue, bottom navigation icons, image-first cards | New local data adapter, four supported tabs, simplified navigation, AI-generated interior illustrations paired with fictional data |
| Property details (66) | Original `activity_home_page`, host card, description, wishlist action, amenities and bottom message control | One sample image per seeded listing, fake host/location, no online profiles, gallery/map or reservations |
| Add home (42–52) | Original title/description, price/premium and review XML (44, 48, 50), blue next/publish controls | Three local steps; fictional location and three amenities are added to the description step; no actual map, room counter or photo upload; the new card is inserted in the local catalog |
| Wishlist (80) | Original wishlist XML, illustration and empty-state action, original listing cards | Session-only favorites with local adapter |
| Chat (91) | Original `activity_chat`, header and composer, two original message bubble layouts | Fictional host and clearly marked simulated response; no phone action, real delivery or account |

A fixed blue offline-demo label is visible on all available screens. The original service-backed activities and their XML remain preserved for code review, without being launched by this portfolio build.

## Local review media

Six emulator screenshots (`review/screenshots/`) and a 51.37-second real screen recording (`review/HomeGo-demo.mp4`, 720 × 1600 H.264 at 30 fps) are stored in `review/` for private review. The six screenshots are tracked in the local Git repository. The refreshed recording is included locally as a separate, ignored attachment; see [video attachment details](../review/VIDEO.md). The recording shows the actual local UI and uses no account details, real messages or payment confirmation. The earlier recording and screenshots showing the undocumented photos have been replaced with fresh emulator captures using the new assets.

## Known limitations and remaining work

- The demo is a local presentation layer with session-only fictional data. The original service-backed code still needs separate end-to-end verification in a safe test project.
- Original phone verification was incomplete. Booking relies on an external backend whose executable source was not found; the project book contains a Firebase Functions/Stripe Checkout snippet. The original payment success activity needs verified, server-side payment confirmation before any real reservation workflow can be enabled. Owner push notifications were not fully connected.
- The current source is not published. Before public sharing, revoke the old SMTP credential and manually sanitize the original project book, screenshots and old artifacts; they were intentionally kept outside this folder. Do not upload the original APKs.
- Review the final local emulator screenshots and recording before a future GitHub upload. The project has not been published.

## Preparation changes

- Copied the project to an independent portfolio directory, excluding IDE state, local SDK settings, service configuration, previous APKs and build/cache files.
- Replaced SMTP calls with local notices, removed account-specific configuration and set the contact address to a non-deliverable example.
- Preserved the original service-backed screens and manifest in `app/src/main`, corrected their service endpoint and mail references, and used a separate default demo manifest/launcher. Added a Git ignore policy for credentials, local metadata, generated output and signing material.
- Reused original models, search/detail/wishlist/chat screens, listing/message layouts, publishing screen XML and original artwork for the offline controller. No Android, Gradle, SDK or dependency versions were upgraded.

## Documented Codex-assisted bug fix

**Issue found during the 2026 portfolio emulator QA: the disabled booking control looked active.** This defect was observed during the 2026 Codex-assisted offline demo preparation.

- **Symptom:** On the property screen, the booking button still appeared in the same bright blue accent as the functional Message button, despite booking being unavailable. Its wrapped label also made the disabled action visually prominent.
- **Cause:** The preserved `activity_home_page.xml` sets an explicit blue background tint on the Reserve button. The offline `PortfolioActivity` originally called `reserve.setEnabled(false)` while retaining that explicit tint, so its color did not communicate the disabled state.
- **Codex-assisted fix:** In `PortfolioActivity.showDetail`, the offline controller now changes the button label to `Booking off`, keeps it on one line, applies a gray background tint and explicitly disables the control. The original XML and original service-backed activity remain preserved.
- **Verification:** The updated APK built offline, was reinstalled on the local API 35 emulator and inspected. UIAutomator returned `enabled=false` for the `Booking off` control, and a new screenshot showed the gray button next to the blue Message action. The final property capture is [review/screenshots/03-property.png](../review/screenshots/03-property.png).

## Asset provenance and submission cleanup

The three final listing illustrations were generated from original text prompts using OpenAI image generation for this portfolio on December 30, 2026. They depict fictional interiors; no third-party photos or original project screenshots were used as generation inputs. The source PNG files are retained in `app/src/portfolio/res/drawable-nodpi/`.

| File | Origin and subject |
| --- | --- |
| `demo_coastal.png` | OpenAI image generation, fictional Mediterranean coastal studio |
| `demo_hills.png` | OpenAI image generation, fictional wooded hillside retreat |
| `demo_city.png` | OpenAI image generation, fictional city loft at dusk |

Usage basis: [OpenAI Terms of Use, Content and ownership](https://openai.com/policies/terms-of-use/) provides for user ownership of output as between the user and OpenAI, to the extent allowed by applicable law. The photos are identified as AI-generated rather than real-property photographs. They do not require attribution to a stock-photo photographer. No claim is made of an exclusive copyright or a general third-party rights clearance.

The prior generic PNG icons had no source or license record in the repository. Twenty-two generic icon and avatar-mask files were replaced with simple, newly authored Android VectorDrawable paths in the same resource names. This is an asset substitution only; screen layout and behavior are unchanged. The replacement icons were authored with Codex assistance using basic geometry and no external icon pack.

Retained artwork: `logo_black.png`, `logo_ic.png`, `logo_ic2.png`, `logo_profile.png` and `circle_background2.png` match files in the author’s original design folder; the two raw animation MP4s and both animation JSON files match that folder as well. These are retained author-provided HomeGo brand assets and original animation materials. The standard Android Studio launcher/template resources remain the original tooling assets. The Android robot is reproduced or modified from work created and shared by Google and used according to terms described in the Creative Commons 3.0 Attribution License. [Google Android brand guidelines](https://developer.android.com/distribute/marketing-tools/brand-guidelines).

The final asset-only revision was built and rerun on the same local Android 15 emulator in airplane mode. `./gradlew assembleDebug --offline` completed successfully in 9 seconds (32 actionable tasks: 10 executed, 22 up-to-date). The fresh recording demonstrated search and filter, property details, wishlist, simulated chat, three-step publishing, and the published listing in Explore. Six final screenshots and the 51.37-second recording were visually reviewed; they use the new assets and fictional details. No HomeGo crash entry was found in the emulator crash buffer. The emulator was shut down again.

A separate clean local submission folder is prepared with source, wrapper, example configuration, documentation and the refreshed review media. It excludes Gradle/IDE caches, APK/AAB files, SDK settings, signing material, real service configuration, the original project book and old demo captures. No publication, repository upload or external message was performed.
