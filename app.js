const DB_NAME = "ruzhan-pwa-spike";
const DB_VERSION = 1;
const STORE_NAME = "notes";

const byId = (id) => document.getElementById(id);
const connectionStatus = byId("connection-status");
const connectionIndicator = byId("connection-indicator");
const saveFeedback = byId("save-feedback");
const notesList = byId("notes-list");
const emptyState = byId("empty-state");

function updateConnectionStatus() {
  const online = navigator.onLine;
  connectionStatus.textContent = online ? "اتصال اینترنت برقرار است" : "آفلاین هستید";
  connectionIndicator.className = online ? "indicator online" : "indicator offline";
}

function openDatabase() {
  return new Promise((resolve, reject) => {
    if (!("indexedDB" in window)) {
      reject(new Error("مرورگر از IndexedDB پشتیبانی نمی‌کند."));
      return;
    }
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = () => {
      const db = request.result;
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME, { keyPath: "id", autoIncrement: true });
      }
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error ?? new Error("بازکردن پایگاه داده ناموفق بود."));
    request.onblocked = () => reject(new Error("به‌روزرسانی پایگاه داده مسدود شده است؛ صفحه‌های دیگر را ببندید."));
  });
}

async function addNote(text) {
  const db = await openDatabase();
  try {
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, "readwrite");
      const request = tx.objectStore(STORE_NAME).add({
        text,
        createdAt: new Date().toISOString()
      });
      let savedId;
      request.onsuccess = () => { savedId = request.result; };
      request.onerror = () => reject(request.error ?? new Error("ذخیره یادداشت ناموفق بود."));
      tx.oncomplete = () => resolve(savedId);
      tx.onerror = () => reject(tx.error ?? new Error("ذخیره یادداشت ناموفق بود."));
      tx.onabort = () => reject(tx.error ?? new Error("تراکنش ذخیره‌سازی لغو شد."));
    });
  } finally {
    db.close();
  }
}

async function getNotes() {
  const db = await openDatabase();
  try {
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, "readonly");
      const request = tx.objectStore(STORE_NAME).getAll();
      request.onsuccess = () => resolve(request.result);
      request.onerror = () => reject(request.error ?? new Error("خواندن یادداشت‌ها ناموفق بود."));
    });
  } finally {
    db.close();
  }
}

async function renderNotes() {
  const notes = await getNotes();
  notesList.replaceChildren();
  emptyState.hidden = notes.length > 0;
  for (const note of notes.sort((a, b) => b.id - a.id)) {
    const item = document.createElement("li");
    item.textContent = note.text;
    notesList.append(item);
  }
  byId("storage-status").textContent = "وضعیت ذخیره‌سازی: IndexedDB آماده است";
}

byId("note-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const input = byId("note-input");
  const value = input.value.trim();
  if (!value) return;
  try {
    await addNote(value);
    input.value = "";
    saveFeedback.textContent = "یادداشت روی دستگاه ذخیره شد.";
    await renderNotes();
  } catch (error) {
    saveFeedback.textContent = error instanceof Error ? error.message : "خطای ناشناخته در ذخیره‌سازی";
  }
});

window.addEventListener("online", updateConnectionStatus);
window.addEventListener("offline", updateConnectionStatus);
updateConnectionStatus();
byId("today").textContent = new Intl.DateTimeFormat("fa-IR-u-ca-persian", {
  dateStyle: "full"
}).format(new Date());

renderNotes().catch((error) => {
  byId("storage-status").textContent = "وضعیت ذخیره‌سازی: خطا";
  saveFeedback.textContent = error instanceof Error ? error.message : "امکان راه‌اندازی ذخیره‌سازی وجود ندارد.";
});

if ("serviceWorker" in navigator && location.protocol.startsWith("http")) {
  window.addEventListener("load", async () => {
    try {
      await navigator.serviceWorker.register("./sw.js");
      byId("install-status").textContent = "وضعیت نصب: Service Worker ثبت شد";
    } catch (error) {
      byId("install-status").textContent = "وضعیت نصب: ثبت Service Worker ناموفق بود";
      console.error(error);
    }
  });
} else {
  byId("install-status").textContent = "وضعیت نصب: برای آزمون آفلاین باید صفحه از HTTPS یا localhost باز شود";
}
