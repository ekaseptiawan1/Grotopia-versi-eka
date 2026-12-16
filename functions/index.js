const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

initializeApp();
const db = getFirestore();

// EKA trade requests are accepted only after both players confirm the exact offer.
exports.ekaAcceptTrade = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Login EKA diperlukan.");
  const { tradeId } = request.data || {};
  if (typeof tradeId !== "string" || !/^[A-Za-z0-9_-]{8,80}$/.test(tradeId)) {
    throw new HttpsError("invalid-argument", "ID transaksi EKA tidak valid.");
  }

  const tradeRef = db.collection("ekaTrades").doc(tradeId);
  return db.runTransaction(async (tx) => {
    const snap = await tx.get(tradeRef);
    if (!snap.exists) throw new HttpsError("not-found", "Penawaran EKA tidak ditemukan.");
    const trade = snap.data();
    if (trade.status !== "pending") throw new HttpsError("failed-precondition", "Penawaran EKA sudah tidak aktif.");
    if (trade.toUid !== request.auth.uid) throw new HttpsError("permission-denied", "Hanya penerima yang dapat menerima penawaran.");
    if (trade.fromUid === trade.toUid) throw new HttpsError("invalid-argument", "Tidak dapat berdagang dengan akun sendiri.");
    if (!trade.fromItems || !trade.toItems || !Array.isArray(trade.fromItems) || !Array.isArray(trade.toItems)) {
      throw new HttpsError("failed-precondition", "Rincian item penawaran tidak valid.");
    }
    // Inventory transfer is intentionally not enabled until the authoritative
    // inventory schema and item ownership model are deployed.
    tx.update(tradeRef, { status: "accepted_pending_inventory", acceptedAt: FieldValue.serverTimestamp() });
    return { ok: true, status: "accepted_pending_inventory", message: "Persetujuan tercatat; transfer item menunggu modul inventaris server." };
  });
});
