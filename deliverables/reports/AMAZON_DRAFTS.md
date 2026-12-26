# Amazon Appstore draft package

The [Amazon listing guide](https://developer.amazon.com/docs/app-submission/add-store-listing-information) covers Fire tablet descriptions, feature bullets and screenshots. The local bundle contains draft copy for 22 app locales. See the console coverage below. Native-speaker review remains open. Use the CSV as a worksheet for transferring text.

## Regenerate

Use JDK 17 and Python with Pillow. Start from the original QA screenshots under `deliverables/store-assets/screenshots/<locale>` and the metadata JSON files. The screenshot inputs and generated package stay local.

~~~sh
java tools/TabletScreens.java
python tools/amazon_drafts.py
~~~

Set PUZZLEVADO_SUPPORT_EMAIL and PUZZLEVADO_PRIVACY_URL to approved public values before generating the drafts. Missing values leave their fields blank.

Open `deliverables/store-assets/amazon/index.html` to review the listing fields. Each locale has its own listing text and nine ordered PNG files. The ZIP includes the worksheet, review page, screenshots and icons. Extract it before using the review page. The exporter checks the 1280 by 800 capture size and the navigation area before exporting the 1280 by 720 app viewport. It compares every output pixel with the decoded source. No new UI or slogans are overlaid. These are earlier emulator captures, not the performance test recording.

## Console coverage for build 3

Amazon marked 14 descriptions complete. The ten localized tablet galleries each had nine screenshots. The US gallery loaded nine 1280 × 720 images and both required icon sizes.

| Listing locale | Description | Tablet gallery |
| --- | --- | --- |
| US, UK and Australian English, German, Spanish, Mexican Spanish, French, Italian, Japanese, Brazilian Portuguese | Complete | Complete |
| Dutch, Polish, European Portuguese and Swedish | Complete | Default assets |
| Indian English | Default copy | Default assets |

The console offers different language lists for descriptions, media and in-app items. All 12 available entitlement locales have saved copy, including Indian English and Simplified Chinese. The UK lifetime price is GBP 4.99.

The console has revised search terms for US English, both Spanish listings, French, Italian, Polish, both Portuguese listings and Swedish. The generator now includes those terms. Regenerate older worksheets before reuse. Check [release readiness](RELEASE_READINESS.md) before distribution. No generation script submits to Amazon.
