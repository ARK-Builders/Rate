"""Run with: python3 -m unittest discover -s scripts -p 'test_*.py'"""

import json
import unittest
from unittest import mock

import update_crypto_data as updater


def coin(coin_id: str, symbol: str, price: float = 1.0) -> dict:
    return {"id": coin_id, "symbol": symbol, "name": coin_id.title(), "current_price": price}


class PinnedCoinsTest(unittest.TestCase):
    def test_nano_is_pinned(self):
        self.assertIn("nano", updater.PINNED_CRYPTO_IDS)

    def test_pinned_coin_is_appended_after_top_list(self):
        top = [coin("bitcoin", "btc"), coin("ethereum", "eth")]
        result = updater.add_pinned_coins(top, [coin("nano", "xno", 0.22)])
        self.assertEqual([c["symbol"] for c in result], ["btc", "eth", "xno"])
        self.assertEqual(len(top), 2)  # input list is left untouched

    def test_pinned_coin_already_in_top_list_is_not_duplicated(self):
        top = [coin("bitcoin", "btc"), coin("nano", "xno")]
        result = updater.add_pinned_coins(top, [coin("nano", "xno")])
        self.assertEqual([c["id"] for c in result], ["bitcoin", "nano"])

    def test_pinned_coin_with_taken_ticker_is_skipped(self):
        top = [coin("other-xno", "XNO")]
        result = updater.add_pinned_coins(top, [coin("nano", "xno")])
        self.assertEqual([c["id"] for c in result], ["other-xno"])

    def test_result_passes_validation_and_maps_to_resource_name(self):
        top = [coin("bitcoin", "btc")]
        result = updater.add_pinned_coins(top, [coin("nano", "xno", 0.22)])
        updater.validate_crypto_assets(result, expected_count=len(result))
        self.assertEqual(updater.android_resource_name("xno"), "xno")

    def test_fetch_pinned_coins_requests_ids_and_requires_every_id(self):
        payload = json.dumps([coin("nano", "xno", 0.22)]).encode()
        with mock.patch.object(updater, "fetch_with_retry", return_value=payload) as fetch:
            self.assertEqual(updater.fetch_pinned_coins(("nano",))[0]["symbol"], "xno")
        self.assertIn("ids=nano", fetch.call_args[0][0])

        with mock.patch.object(updater, "fetch_with_retry", return_value=b"[]"):
            with self.assertRaises(RuntimeError):
                updater.fetch_pinned_coins(("nano",))


if __name__ == "__main__":
    unittest.main()
