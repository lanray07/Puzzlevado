# Amazon Appstore draft package

The [Amazon listing guide](https://developer.amazon.com/docs/app-submission/add-store-listing-information) covers Fire tablet descriptions, feature bullets and screenshots. The local bundle contains draft copy for 22 app locales. Console availability and translation quality still need review. Use the CSV as a worksheet for transferring text.

## Regenerate

Use JDK 17 and Python with Pillow. Start from the original QA screenshots under `deliverables/store-assets/screenshots/<locale>` and the metadata JSON files. The screenshot inputs and generated package stay local.

~~~sh
java tools/TabletScreens.java
python tools/amazon_drafts.py
~~~

Set PUZZLEVADO_SUPPORT_EMAIL and PUZZLEVADO_PRIVACY_URL to approved public values before generating the drafts. Missing values leave their fields blank.

Open `deliverables/store-assets/amazon/index.html` to review the listing fields. Each locale has its own listing text and nine ordered PNG files. The ZIP includes the worksheet, review page, screenshots and icons. Extract it before using the review page. The exporter checks the 1280 by 800 capture size and the navigation area before exporting the 1280 by 720 app viewport. It compares every output pixel with the decoded source. No new UI or slogans are overlaid. These are earlier emulator captures, not the performance test recording.

## Outstanding fields

Confirm the public support address and privacy URL. Verify audience, rating, distribution rights, territories and price with the account owner. The optional upgrade is described in the existing localized drafts and needs billing validation before publication. Check the [release report](RELEASE_READINESS.md) and [privacy review](PRIVACY_AND_FAMILY.md) before making any declarations. No store submission is performed by these scripts.
