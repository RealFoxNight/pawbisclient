// The Pawbis Client server: a Cloudflare Worker. Everything under /v1/ goes to one Durable Object (the Hub), which keeps
// the data in its built-in SQLite database and holds the live connections of players who are online. Other paths are
// static files from ./public (the cosmetics' textures and models, the admin page), which Cloudflare serves for free.
// /discord/interactions is Pawbis Bot, the Discord server's bot: Discord sends it commands and button presses here, and
// another Durable Object (the Bot) answers them.
import { Hub } from './hub.js';
import { Bot } from './discord/bot.js';
import { verifyDiscord } from './discord/verify.js';

export { Hub, Bot };

const LANDING_PAGE = \`<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="theme-color" content="#0a0617">
<title>Pawbis — The Ultimate Minecraft Experience</title>
<style>
:root{--bg:#080512;--panel:#10091f;--panel2:#170d2b;--line:#4b2475;--purple:#a83cff;--violet:#7c2cff;--pink:#d66cff;--text:#f4efff;--muted:#a89bbd;--glow:0 0 34px rgba(160,62,255,.28)}
*{box-sizing:border-box}html{scroll-behavior:smooth;background:var(--bg)}body{margin:0;min-height:100vh;background:
radial-gradient(800px 520px at 76% 31%,rgba(119,39,224,.55),transparent 68%),
radial-gradient(650px 420px at 45% 62%,rgba(112,29,190,.28),transparent 70%),
linear-gradient(180deg,#080512 0%,#0b0617 42%,#07040f 100%);color:var(--text);font-family:"Courier New",monospace;overflow-x:hidden}
body:before{content:"";position:fixed;inset:0;pointer-events:none;opacity:.2;background-image:radial-gradient(#d8a6ff 1px,transparent 1px);background-size:82px 82px;mask-image:linear-gradient(to bottom,black,transparent 75%);z-index:0}
a{color:inherit;text-decoration:none}.wrap{position:relative;z-index:1}
.nav{height:110px;display:flex;align-items:center;padding:0 4.2%;border-bottom:1px solid rgba(151,81,220,.22);background:rgba(8,5,18,.82);backdrop-filter:blur(14px);position:sticky;top:0;z-index:20}
.brand{display:flex;align-items:center;gap:12px;min-width:340px}.brand-mark{width:72px;height:72px;object-fit:contain;filter:drop-shadow(0 0 12px rgba(170,64,255,.55));image-rendering:pixelated}.brand-word{font-size:39px;font-weight:900;letter-spacing:-4px;background:linear-gradient(#fff,#c98cff 70%,#8d32ff);-webkit-background-clip:text;background-clip:text;color:transparent;text-shadow:0 0 16px rgba(164,68,255,.3)}
.navlinks{display:flex;align-items:stretch;justify-content:center;gap:9px;flex:1;height:100%}.navlinks a{display:flex;align-items:center;gap:10px;padding:0 19px;color:#aa9abf;font-size:16px;position:relative;transition:.2s}.navlinks a:hover,.navlinks a.active{color:#c873ff}.navlinks a.active:after{content:"";position:absolute;bottom:17px;left:13px;right:13px;height:3px;background:#ae3fff;box-shadow:0 0 12px #9c38ff}.ico{font-size:24px;color:#a84cff;line-height:1}
.discord{display:flex;align-items:center;gap:12px;padding:14px 22px;border:1px solid #6b2ca0;border-radius:14px;background:linear-gradient(180deg,rgba(125,47,185,.32),rgba(77,24,116,.3));color:#d79bff;box-shadow:inset 0 0 18px rgba(170,65,255,.08);font-weight:700;white-space:nowrap}.discord:hover{box-shadow:0 0 24px rgba(162,53,255,.25)}
.hero{min-height:580px;position:relative;display:grid;grid-template-columns:52% 48%;align-items:center;padding:52px 4.3% 22px;overflow:hidden}.hero:before{content:"";position:absolute;inset:auto -10% -180px -10%;height:360px;background:radial-gradient(ellipse at center,rgba(147,41,255,.48),transparent 67%);filter:blur(8px)}
.stars{position:absolute;inset:0;background:
radial-gradient(circle at 52% 11%,#d98aff 0 2px,transparent 3px),
radial-gradient(circle at 68% 20%,#d98aff 0 2px,transparent 3px),
radial-gradient(circle at 82% 10%,#e7a4ff 0 2px,transparent 3px),
radial-gradient(circle at 74% 30%,#d47cff 0 3px,transparent 4px),
radial-gradient(circle at 47% 28%,#b958ff 0 2px,transparent 3px),
radial-gradient(circle at 89% 38%,#d47cff 0 2px,transparent 3px)}
.hero-copy{position:relative;z-index:4;padding:20px 0 65px}.eyebrow{display:inline-flex;gap:9px;align-items:center;border:1px solid #8a3bc0;border-radius:28px;padding:10px 17px;color:#ddb0ff;background:rgba(69,22,103,.35);box-shadow:0 0 18px rgba(163,56,255,.12);font-size:15px}.hero h1{font-size:clamp(48px,6.2vw,86px);line-height:.94;letter-spacing:-6px;margin:28px 0 22px;max-width:650px}.hero h1 span{display:block}.hero h1 .purple{color:#a844ff;text-shadow:0 0 22px rgba(167,54,255,.25)}.hero p{font-size:19px;line-height:1.55;color:#b7a9c8;max-width:680px;margin:0 0 28px;letter-spacing:-.6px}.actions{display:flex;gap:18px;flex-wrap:wrap}.btn{display:inline-flex;align-items:center;gap:13px;padding:17px 26px;border-radius:15px;font-size:18px;font-weight:900;border:1px solid #9b3bf0}.btn.primary{background:linear-gradient(135deg,#a637ff,#8c32e8);box-shadow:0 0 28px rgba(151,48,255,.34)}.btn.primary:hover{transform:translateY(-2px);box-shadow:0 0 38px rgba(151,48,255,.48)}.btn.secondary{background:rgba(16,8,30,.65);border-color:#4d316b;color:#c4b6d4}.btn:hover{transition:.18s}
.hero-art{position:relative;height:570px;min-width:0}.moon{position:absolute;right:9%;top:10px;width:142px;height:142px;background:linear-gradient(135deg,#fff0ff,#d783ff);box-shadow:0 0 70px rgba(219,107,255,.6);image-rendering:pixelated;clip-path:polygon(12% 0,88% 0,100% 12%,100% 88%,88% 100%,12% 100%,0 88%,0 12%)}.moon:after{content:"";position:absolute;inset:14px;background:linear-gradient(90deg,transparent 0 24%,rgba(142,74,186,.14) 24% 44%,transparent 44% 70%,rgba(142,74,186,.12) 70% 85%,transparent 85%);opacity:.8}
.castle{position:absolute;right:1%;bottom:92px;width:190px;height:300px;background:#100a21;clip-path:polygon(0 100%,0 42%,17% 42%,17% 26%,30% 26%,30% 39%,44% 39%,44% 12%,56% 12%,56% 0,64% 0,64% 12%,77% 12%,77% 34%,91% 34%,91% 50%,100% 50%,100% 100%);box-shadow:0 0 30px rgba(4,1,12,.7)}.castle:after{content:"";position:absolute;inset:70px 20px 20px;background:repeating-linear-gradient(90deg,#8e38ff 0 10px,transparent 10px 24px),repeating-linear-gradient(0deg,#8e38ff 0 9px,transparent 9px 28px);opacity:.65;filter:blur(1px)}
.horizon{position:absolute;left:-5%;right:-5%;bottom:0;height:185px;background:#0b0615;clip-path:polygon(0 35%,7% 28%,13% 41%,20% 19%,28% 35%,35% 12%,42% 39%,50% 22%,58% 42%,65% 16%,73% 36%,80% 24%,88% 40%,94% 13%,100% 33%,100% 100%,0 100%);box-shadow:0 -15px 60px rgba(105,30,180,.28)}
.cat{position:absolute;left:7%;right:3%;bottom:47px;height:430px;filter:drop-shadow(0 20px 20px rgba(0,0,0,.55));z-index:3}.cat svg{width:100%;height:100%;overflow:visible}.cat .outline{stroke:#bb55ff;stroke-width:8;stroke-linejoin:round;stroke-linecap:round}.cat .dark{fill:#0b0613}.cat .mid{fill:#27113f}.cat .light{fill:#a95bdb}.cat .shine{fill:#d8a1ff}
.features{position:relative;z-index:5;display:grid;grid-template-columns:repeat(4,1fr);gap:22px;padding:0 3.7% 62px;margin-top:-5px}.feature{min-height:118px;padding:23px 25px;border:1px solid #4d2a69;border-radius:15px;background:linear-gradient(145deg,rgba(26,13,42,.95),rgba(11,6,22,.93));box-shadow:inset 0 0 22px rgba(137,49,210,.06)}.feature:hover{border-color:#8c3bd0;transform:translateY(-2px);transition:.2s}.feature .fi{font-size:37px;color:#a640ff;float:left;margin:0 20px 30px 0;text-shadow:0 0 15px rgba(160,58,255,.35)}.feature h3{margin:0 0 8px;color:#d99aff;font-size:17px}.feature p{margin:0;color:#9d91ae;line-height:1.4;font-size:14px}
.section{padding:90px 5%;position:relative}.section h2{text-align:center;font-size:42px;letter-spacing:-2px;margin:0 0 12px}.section>p{text-align:center;color:#9e91ae;max-width:700px;margin:0 auto 36px}.grid{display:grid;grid-template-columns:repeat(3,1fr);gap:20px;max-width:1200px;margin:auto}.mini{padding:28px;border:1px solid #41245b;background:rgba(19,9,31,.78);border-radius:16px}.mini h3{color:#d18cff;margin:0 0 9px}.mini p{color:#9d91ae;line-height:1.55;margin:0}.download-panel{max-width:1000px;margin:auto;padding:40px;border:1px solid #6a3191;border-radius:20px;background:linear-gradient(135deg,rgba(74,22,106,.25),rgba(14,7,26,.92));box-shadow:var(--glow);text-align:center}.download-panel .btn{margin-top:18px}
.footer{padding:30px 5% 50px;text-align:center;color:#8e819e}.footer .line{height:1px;background:linear-gradient(90deg,transparent,#7e35a8,transparent);max-width:1100px;margin:0 auto 24px}.paw{color:#ad45ff;font-size:24px;vertical-align:middle}
@media(max-width:1050px){.brand{min-width:auto}.brand-word{font-size:30px}.navlinks a{padding:0 9px}.discord{padding:12px 14px}.hero{grid-template-columns:1fr}.hero-copy{padding-bottom:20px}.hero-art{height:480px;margin-top:-20px}.features{grid-template-columns:repeat(2,1fr)}}
@media(max-width:720px){.nav{height:auto;min-height:78px;padding:10px 4%;flex-wrap:wrap;gap:10px}.brand-mark{width:54px;height:54px}.brand-word{font-size:27px}.navlinks{order:3;overflow-x:auto;width:100%;height:50px;justify-content:flex-start}.navlinks a{font-size:12px;padding:0 12px}.discord{display:none}.hero{padding:35px 5% 15px}.hero h1{font-size:48px;letter-spacing:-4px}.hero p{font-size:15px}.hero-art{height:360px}.moon{width:88px;height:88px}.cat{left:-3%;right:-10%;bottom:18px;height:320px}.castle{transform:scale(.7);transform-origin:bottom right;bottom:35px}.features{grid-template-columns:1fr;padding:0 5% 45px}.grid{grid-template-columns:1fr}.section{padding:65px 5%}}
</style>
</head>
<body>
<div class="wrap">
<header class="nav">
  <a class="brand" href="#home" aria-label="Pawbis home"><img class="brand-mark" src="/pawbis-logo.svg" alt="Pawbis"><span class="brand-word">Pawbis <span style="color:#a83cff">✣</span></span></a>
  <nav class="navlinks">
    <a class="active" href="#home"><span class="ico">⌂</span>Home</a>
    <a href="#cosmetics"><span class="ico">◆</span>Cosmetics</a>
    <a href="#download"><span class="ico">↓</span>Download</a>
    <a href="#friends"><span class="ico">♟</span>Friends</a>
    <a href="#settings"><span class="ico">⚙</span>Settings</a>
  </nav>
  <a class="discord" href="https://discord.com" target="_blank" rel="noopener"><span style="font-size:22px">◉</span> Join our Discord</a>
</header>

<main id="home">
<section class="hero">
  <div class="stars"></div>
  <div class="hero-copy">
    <div class="eyebrow">✦ &nbsp;The Ultimate Minecraft Experience</div>
    <h1><span>Welcome to</span><span class="purple">Pawbis! ✣</span></h1>
    <p>A modern Minecraft launcher and client, packed with cosmetics, social features and more!</p>
    <div class="actions">
      <a class="btn primary" href="/download">↓ &nbsp; Download Pawbis &nbsp;›</a>
      <a class="btn secondary" href="#cosmetics">▣ &nbsp; Learn More</a>
    </div>
  </div>

  <div class="hero-art" aria-hidden="true">
    <div class="moon"></div><div class="castle"></div>
    <div class="cat">
      <svg viewBox="0 0 700 520" role="img">
        <path class="dark outline" d="M205 168L150 42L255 106Q350 65 445 106L550 42L495 176Q535 235 510 310Q490 372 432 401L468 460L232 460L268 401Q210 372 190 310Q165 235 205 168Z"/>
        <path class="mid outline" d="M220 194Q350 110 480 194L452 336Q415 392 350 402Q285 392 248 336Z"/>
        <path class="shine" d="M185 78L222 125L188 111Z M515 78L478 125L512 111Z"/>
        <path class="dark" d="M249 176Q350 120 451 176L430 230Q350 205 270 230Z"/>
        <path class="light outline" d="M270 226Q350 195 430 226L415 280Q350 305 285 280Z"/>
        <path class="dark" d="M292 233Q319 220 343 235L339 255Q315 266 294 251Z M357 235Q381 220 408 233L406 251Q385 266 361 255Z"/>
        <path class="shine" d="M308 239Q320 232 334 239L332 248Q320 253 309 248Z M367 239Q381 232 394 239L392 248Q380 253 368 248Z"/>
        <path class="dark outline" d="M235 305Q190 290 162 335Q205 320 238 350L275 399L313 365Q274 335 235 305Z"/>
        <path class="dark outline" d="M465 305Q510 290 538 335Q495 320 462 350L425 399L387 365Q426 335 465 305Z"/>
        <path class="mid outline" d="M178 348Q117 375 104 438Q177 420 248 431L280 382Q229 354 178 348Z"/>
        <path class="mid outline" d="M522 348Q583 375 596 438Q523 420 452 431L420 382Q471 354 522 348Z"/>
        <path class="dark outline" d="M475 376Q555 355 611 401Q648 432 636 481Q584 452 520 450L451 431Z"/>
        <path class="mid" d="M492 387Q555 376 600 409Q619 423 618 449Q562 427 510 431Z"/>
        <path class="shine" d="M557 391Q590 393 613 416Q585 408 562 411Z"/>
        <path class="shine" d="M255 360Q350 410 445 360L428 425Q350 458 272 425Z"/>
        <path class="dark" d="M280 373Q350 410 420 373L405 418Q350 440 295 418Z"/>
        <circle cx="276" cy="286" r="6" fill="#d76cff"/><circle cx="424" cy="286" r="6" fill="#d76cff"/>
      </svg>
    </div>
    <div class="horizon"></div>
  </div>
</section>

<section class="features">
  <article class="feature"><div class="fi">ϟ</div><h3>Fast &amp; Lightweight</h3><p>Launch Minecraft<br>with no hassle.</p></article>
  <article class="feature"><div class="fi">◇</div><h3>Rich Cosmetics</h3><p>Customize your<br>experience.</p></article>
  <article class="feature"><div class="fi">♟</div><h3>Stay Connected</h3><p>Play with your friends<br>and community.</p></article>
  <article class="feature"><div class="fi">⬟</div><h3>Secure &amp; Reliable</h3><p>Your account is always<br>safe with us.</p></article>
</section>

<section class="section" id="cosmetics">
  <h2>Rich Cosmetics</h2>
  <p>Build your own style with Pawbis cosmetics, loadouts and custom looks.</p>
  <div class="grid">
    <article class="mini"><h3>✦ Wear your style</h3><p>Choose cosmetics and loadouts that follow your Pawbis account between supported installations.</p></article>
    <article class="mini"><h3>◆ Collections</h3><p>Discover themed cosmetic collections and unlock special items through the Pawbis ecosystem.</p></article>
    <article class="mini"><h3>✧ Your wardrobe</h3><p>Manage what you wear without leaving the Minecraft experience.</p></article>
  </div>
</section>

<section class="section" id="friends">
  <h2>Play More, Together</h2>
  <p>Friends, social features and a client built around your Minecraft community.</p>
  <div class="grid">
    <article class="mini"><h3>♟ Friends</h3><p>Keep track of your Pawbis friends and stay connected while you play.</p></article>
    <article class="mini"><h3>◉ Social</h3><p>Share your presence and what you are playing with the people around you.</p></article>
    <article class="mini"><h3>⌁ Settings sync</h3><p>Your Pawbis preferences can follow your account instead of living on one PC.</p></article>
  </div>
</section>

<section class="section" id="download">
  <div class="download-panel">
    <h2>Ready to play?</h2>
    <p>Download the latest Pawbis launcher and start your Minecraft experience.</p>
    <a class="btn primary" href="/download">↓ &nbsp; Download Pawbis</a>
  </div>
</section>

<section class="section" id="settings">
  <h2>Secure &amp; Reliable</h2>
  <p>Pawbis is designed around account-backed features, protected server APIs and a launcher-to-client bridge.</p>
</section>
</main>

<footer class="footer"><div class="line"></div><div><span class="paw">✣</span> &nbsp; Pawbis — Play More, Together</div></footer>
</div>
</body>
</html>\`

async function staticAsset(request, env, url) {
  if (url.pathname === '/' || url.pathname === '/index.html') return new Response(LANDING_PAGE, {headers:{'Content-Type':'text/html; charset=UTF-8','Cache-Control':'no-store'}});
  if (env.ASSETS) return env.ASSETS.fetch(request);
  if (url.pathname === '/download') return Response.redirect('https://github.com/RealFoxNight/pawbisclient/releases', 302);
  if (url.pathname === '/pawbis-logo.svg') {
    try {
      const upstream = await fetch('https://raw.githubusercontent.com/RealFoxNight/pawbisclient/rebrand/pawbis-client/server/public/pawbis-logo.svg');
      if (upstream.status === 404) return new Response('Not found', {status:404});
      const headers = new Headers(upstream.headers);
      headers.set('Cache-Control','public, max-age=3600');
      headers.set('Content-Type','image/svg+xml; charset=UTF-8');
      headers.delete('Set-Cookie');
      return new Response(upstream.body,{status:upstream.status,headers});
    } catch { return new Response('Pawbis logo unavailable',{status:502}); }
  }
  if (url.pathname === '/pawbis-logo.png') return Response.redirect(new URL('/pawbis-logo.svg', url), 302);
  if (!/^\/(?:cosmetics|admin)(?:\/|$)/.test(url.pathname)) return new Response('Not found',{status:404});
  try {
    const upstream=await fetch('https://raw.githubusercontent.com/RealFoxNight/pawbisclient/rebrand/pawbis-client/server/public'+url.pathname);
    if(upstream.status===404)return new Response('Not found',{status:404});
    const headers=new Headers(upstream.headers); headers.set('Cache-Control','public, max-age=300'); headers.delete('Set-Cookie');
    return new Response(upstream.body,{status:upstream.status,headers});
  } catch { return new Response('Pawbis static asset unavailable',{status:502}); }
}

const bot = (env) => env.BOT.get(env.BOT.idFromName('polar-bot'));

async function discord(request, env, url) {
  if (request.method !== 'POST') return new Response('Pawbis Bot listens here for Discord.', { status: 405 });
  if (!env.DISCORD_PUBLIC_KEY || !env.BOT) return new Response('Pawbis Bot is not set up yet (deploy-server.bat --discord).', { status: 503 });
  const body = await verifyDiscord(request, env.DISCORD_PUBLIC_KEY);
  if (body === null) return new Response('Bad signature', { status: 401 });
  let i;
  try {
    i = JSON.parse(body);
  } catch {
    return new Response('Bad request', { status: 400 });
  }
  if (i.type === 1) return Response.json({ type: 1 }); // Discord checking the address works
  return bot(env).fetch(new Request('https://bot/interaction', { method: 'POST', body, headers: { 'X-Polar-Site': url.origin } }));
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname.startsWith('/v1/')) {
      const hub = env.HUB.get(env.HUB.idFromName('polar'));
      return hub.fetch(request);
    }
    if (url.pathname === '/discord/interactions') return discord(request, env, url);
    if (url.pathname.startsWith('/discord/admin/') && env.BOT) {
      const headers = new Headers(request.headers);
      headers.set('X-Polar-Site', url.origin);
      return bot(env).fetch(new Request(`https://bot${url.pathname}`, { method: request.method, headers, body: request.method === 'GET' ? undefined : await request.text() }));
    }
    return staticAsset(request, env, url);
  },
};
