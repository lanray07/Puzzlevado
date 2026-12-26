# Amazon Developer Support draft

**Subject** — Appstore SDK 3.0.9 skips a receipt on every full purchase history response in Fire OS Live App Testing

Please check the Test 1 purchase history returned for Puzzlevado on 26 December 2026. Does the service return an entry that SDK 3.0.9 cannot parse, and is there a supported fix for the history or SDK? Can a developer detect a partially parsed response through the public API?

* Package `com.puzzlevado.game`, version 0.1.3 (4), Test 1, UK marketplace
* Amazon Appstore installation, sandbox off, KFTRWI, Android API 28, en-GB
* Appstore client `release-9.2810.1.3.9920.0_2002834410`
* One-time entitlement `puzzlevado_premium_lifetime`, GBP 4.99

Register the listener in onCreate. Fetch the current account, request full history with `PurchasingService.getPurchaseUpdates(true)` and wait for the callback. Use More → Puzzlevado Premium → Restore purchases for a single manual refresh after startup.

The same production SDK message appears before the history callback for each isolated attempt.

    E Kiwi: Appstore SDK - Production Mode: d: fail to parse receipt, requestId:null

We verified the following on the same tablet after resetting only the Test 1 tester's entitlements and restarting the tablet.

| State | Manual restore result | History responses | Parse errors | Verification errors logged |
| --- | --- | ---: | ---: | ---: |
| No active Premium entitlement | Remained locked | 1 | 1 | 0 |
| After successful LAT repurchase | Premium active, Saved | 1 | 1 | 0 |
| After stopping and relaunching the app | Premium active, Saved | 1 | 1 | 0 |

The rejected entry is unavailable to our application. We cannot identify its SKU or infer its contents. We expect the SDK to parse every valid entry and flag incomplete history to the caller. The test did not involve public purchases.
