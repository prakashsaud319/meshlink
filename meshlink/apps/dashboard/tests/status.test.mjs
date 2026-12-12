import { test } from "node:test";
import { strict as assert } from "node:assert";
import { errorForStatus, receiptLabel } from "../app/status.ts";
test("permission and offline responses stay distinct", () => {
  assert.equal(errorForStatus(401), "Sign in required");
  assert.equal(errorForStatus(403), "Permission denied for this action");
  assert.equal(errorForStatus(503), "Local API is offline");
});
test("server-stored receipts never claim delivery", () => {
  assert.match(receiptLabel("stored_unverified"), /not verified/);
  assert.doesNotMatch(receiptLabel("stored_unverified"), /delivered/);
});
