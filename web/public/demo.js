import RFB from "/novnc/core/rfb.js";

const screen = document.querySelector("#screen");
const status = document.querySelector("#status");

const visitor = crypto.randomUUID();
const address = `${location.origin.replace("http", "ws")}/screen?visitor=${visitor}`;
const MAX_TRIES = 5;
const IDLE_LIMIT = 10 * 60 * 1000;

// The free server stops the app when a connection is 5 minutes old, so change to a new one before that.
const RENEW_AFTER = 3 * 60 * 1000;
const RENEW_AGAIN_AFTER = 3000;

let current = null;
let tries = 0;
let lastUsed = Date.now();

for (const event of ["pointermove", "pointerdown", "keydown", "wheel"])
  addEventListener(event, () => (lastUsed = Date.now()), { capture: true, passive: true });

function say(text) {
  status.textContent = text;
  status.hidden = text === "";
}

// With an old app, the new connection takes its place as soon as it works.
function open(old = null) {
  const box = document.createElement("div");
  screen.append(box);

  const socket = new WebSocket(old ? `${address}&renew` : address);
  const app = new RFB(box, socket);
  let connected = false;
  let busy = false;

  app.scaleViewport = true;
  app.qualityLevel = 8;

  socket.addEventListener("close", (event) => {
    busy = event.code === 4000;
  });

  app.addEventListener("connect", () => {
    connected = true;
    current = app;
    tries = 0;
    setTimeout(renew, RENEW_AFTER, app);

    if (old) {
      old.disconnect();
      app.focus();
    } else {
      waitForWindow(app, box);
    }
  });

  app.addEventListener("disconnect", () => {
    box.remove();

    // The new connection reached another server, where this visitor's app is not running.
    if (old && !connected) return setTimeout(renew, RENEW_AGAIN_AFTER, old);
    if (current && current !== app) return;

    current = null;
    if (busy) return say("Too many people are using the demo right now. Please try again in a few minutes.");
    if (isIdle()) return say("The app stopped because nobody was using it. Reload the page to start again.");
    if (++tries > MAX_TRIES) return say("The connection was lost. Please reload the page.");

    say("Connecting again...");
    setTimeout(open, 1000 * tries);
  });
}

function renew(app) {
  if (app !== current) return;

  if (isIdle()) app.disconnect();
  else open(app);
}

function isIdle() {
  return Date.now() - lastUsed > IDLE_LIMIT;
}

// The window is black or white until the app has drawn its content, so wait for some colors.
function waitForWindow(app, box) {
  const check = setInterval(() => {
    const canvas = box.querySelector("canvas");
    if (!canvas) return clearInterval(check);

    const { width, height } = canvas;
    const middle = canvas.getContext("2d").getImageData(width / 4, height / 4, width / 2, height / 2);
    if (new Set(new Uint32Array(middle.data.buffer)).size < 10) return;

    clearInterval(check);
    say("");
    app.focus();
  }, 500);
}

open();
