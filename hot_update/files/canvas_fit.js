(function () {
  if (window.__valeforCanvasFit) return;
  window.__valeforCanvasFit = true;

  function viewportSize() {
    try {
      var b = window.AndroidBridge;
      if (b && typeof b.getViewportMetrics === 'function') {
        var raw = b.getViewportMetrics();
        if (raw) {
          var m = JSON.parse(raw);
          if (m && m.w >= 200 && m.h >= 300) return { w: Math.round(m.w), h: Math.round(m.h) };
        }
      }
    } catch (e) {}
    var w = window.innerWidth || 0;
    var h = window.innerHeight || 0;
    try {
      if (document.documentElement) {
        w = w || document.documentElement.clientWidth || 0;
        h = h || document.documentElement.clientHeight || 0;
      }
    } catch (e) {}
    if (w < 200) w = (window.screen && window.screen.width) || 375;
    if (h < 300) h = (window.screen && window.screen.height) || 667;
    return { w: Math.round(w), h: Math.round(h) };
  }

  function parseUrl(src) {
    try { return new URL(String(src || ''), location.href); } catch (e) { return null; }
  }

  function isEroGameFrame(src) {
    var u = parseUrl(src);
    if (!u || u.protocol !== 'https:') return false;
    var host = String(u.hostname || '').toLowerCase();
    var path = String(u.pathname || '');
    var pathOk = /^\/client\/[^/]+\/index(?:_erolabs(?:_sp)?)?\.html$/i.test(path);
    if (!pathOk) return false;
    if (/^erolabs-client-[a-z0-9-]+\.r\.cravesaga\.johren\.games$/i.test(host)) return true;
    if (/^d[a-z0-9]{8,24}\.cloudfront\.net$/i.test(host)) return /[?&]token=[^&]+/.test(u.search || '');
    if (/(^|\.)(?:mg|www)?\.?ero-labs\.(?:com|tech|guru)$/i.test(host)) return true;
    return /cravesaga|crave-saga|erolabs/i.test(host);
  }

  function isDirectEroGame(src) {
    var u = parseUrl(src);
    if (!u) return false;
    var host = String(u.hostname || '').toLowerCase();
    return /^erolabs-client-[a-z0-9-]+\.r\.cravesaga\.johren\.games$/i.test(host)
      && /^\/client\/[^/]+\/index(?:_erolabs(?:_sp)?)?\.html$/i.test(String(u.pathname || ''));
  }

  function applyOuter() {
    try {
      if (window !== window.top) return;
      if (/^\/client\/[^/]+\/index(?:_erolabs(?:_sp)?)?\.html$/i.test(location.pathname)) return;
      if (/login|signin|auth/i.test(location.href)) return;
      var id = 'hlf-pure-outer';
      var isDmm = /(?:^|\.)dmm\.(com|co\.jp)$/i.test(location.hostname);
      var iframes = Array.prototype.slice.call(document.querySelectorAll('iframe'));
      var isIgnoredFrame = function (src) {
        return /(cloudflare\.com|challenges\.cloudflare|recaptcha|hcaptcha|turnstile|login|signin|auth)/i.test(String(src || ''));
      };
      var gameIframe = null;
      if (isDmm) {
        gameIframe = document.querySelector(
          'iframe#game_frame, iframe[name="game_frame"], iframe[src*="osapi.dmm.com"], iframe[src*="osapi.dmm.co.jp"], iframe[src*="artemis.games.dmm.com"], iframe[src*="artemis.games.dmm.co.jp"]'
        );
      } else {
        // EROLABS：优先精准匹配 /client/.../index_erolabs*.html（含 cloudfront 中转页）
        gameIframe = iframes.find(function (f) { return isEroGameFrame(f.src); }) || null;
        if (!gameIframe) {
          gameIframe = iframes.find(function (f) {
            var src = String(f.src || '');
            if (isIgnoredFrame(src)) return false;
            return /(crave-saga|cravesaga|c-saga|csaga|erolabsshare|game|play)/i.test(src) || f.id === 'game_frame' || f.name === 'game_frame';
          }) || iframes.find(function (f) {
            var src = String(f.src || '');
            if (isIgnoredFrame(src)) return false;
            var r = f.getBoundingClientRect();
            return r.width >= 200 && r.height >= 200;
          }) || null;
        }
        // 和葛卜出击一致：直连游戏入口时不再保留 EROLABS 外壳，直接顶层进入游戏页
        if (gameIframe && isDirectEroGame(gameIframe.src)) {
          var direct = String(gameIframe.src);
          if (direct !== location.href && !/\/client\/[^/]+\/index(?:_erolabs(?:_sp)?)?\.html$/i.test(location.pathname)) {
            try { location.replace(direct); } catch (e) {}
            return;
          }
        }
      }
      if (!gameIframe) return;
      if (gameIframe.getAttribute('data-hlf-outer-game') !== '1') {
        gameIframe.setAttribute('data-hlf-outer-game', '1');
        var p = gameIframe.parentElement;
        while (p) {
          p.setAttribute('data-hlf-anc', '1');
          p = p.parentElement;
        }
      }
      var style = document.getElementById(id);
      if (!style) {
        style = document.createElement('style');
        style.id = id;
        (document.head || document.documentElement).appendChild(style);
      }
      var vp = viewportSize();
      if (isDmm) {
        style.textContent = [
          'html, body { margin: 0 !important; padding: 0 !important; overflow: hidden !important;',
          '  background: #070b0f !important; width: ' + vp.w + 'px !important; height: ' + vp.h + 'px !important; }',
          'header, footer, nav, aside, .dmm-ntgnavi, [class*="ntgnavi"], #ntg-recommend { display: none !important; }',
          '[data-hlf-anc="1"] { transform: none !important; filter: none !important; perspective: none !important;',
          '  contain: none !important; clip-path: none !important; opacity: 1 !important; visibility: visible !important;',
          '  overflow: visible !important; }',
          'iframe[data-hlf-outer-game="1"] { position: fixed !important; top: 0 !important; left: 0 !important;',
          '  width: ' + vp.w + 'px !important; height: ' + vp.h + 'px !important;',
          '  min-height: 0 !important; max-width: none !important; max-height: none !important;',
          '  border: 0 !important; margin: 0 !important; padding: 0 !important;',
          '  opacity: 1 !important; visibility: visible !important; display: block !important;',
          '  z-index: 2147483640 !important; background: transparent !important; }'
        ].join('\n');
      } else {
        // EROLABS 外壳页：像葛卜出击一样把游戏 iframe 钉满整个视口，并隐藏外壳所有兄弟节点（含站点头部）
        style.textContent = [
          'html, body { margin: 0 !important; padding: 0 !important; overflow: hidden !important;',
          '  background: #070b0f !important; width: 100% !important; height: 100% !important; }',
          'header, footer, nav, aside, #NewsFooter, #Background, .bannerimg { display: none !important; }',
          '[data-hlf-anc="1"] { transform: none !important; filter: none !important; perspective: none !important;',
          '  contain: none !important; clip-path: none !important; opacity: 1 !important; visibility: visible !important;',
          '  overflow: visible !important; z-index: 2147483647 !important; will-change: auto !important; }',
          'html[data-hlf-anc="1"], body[data-hlf-anc="1"] { width: 100% !important; height: 100% !important;',
          '  margin: 0 !important; padding: 0 !important; overflow: hidden !important; background: #070b0f !important; }',
          '[data-hlf-anc="1"] > :not([data-hlf-anc="1"]):not([data-hlf-outer-game="1"]) {',
          '  visibility: hidden !important; pointer-events: none !important; }',
          'iframe[data-hlf-outer-game="1"] { display: block !important; visibility: visible !important;',
          '  position: fixed !important; inset: 0 !important; margin: auto !important; transform: none !important;',
          '  padding: 0 !important; border: 0 !important; min-width: 0 !important; min-height: 0 !important;',
          '  max-width: none !important; max-height: none !important; width: 100vw !important; height: 100vh !important;',
          '  height: 100dvh !important; opacity: 1 !important; z-index: 2147483640 !important;',
          '  box-shadow: 0 0 0 100vmax #070b0f !important; background: #070b0f !important; }'
        ].join('\n');
      }
    } catch (e) {}
  }

  function hasGameDom() {
    try {
      if (window.cc) return true;
      if (document.getElementById('GameDiv') || document.getElementById('Cocos2dGameContainer')) return true;
      if (document.getElementById('GameCanvas')) return true;
    } catch (e) {}
    return false;
  }

  function applyInner() {
    try {
      if (!hasGameDom()) return;
      var vp = viewportSize();
      var vpW = vp.w;
      var vpH = vp.h;
      var id = 'hlf-pure-inner';
      var style = document.getElementById(id);
      if (!style) {
        style = document.createElement('style');
        style.id = id;
        (document.head || document.documentElement).appendChild(style);
      }
      style.textContent = [
        'html, body { position: fixed !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important;',
        '  margin: 0 !important; padding: 0 !important; overflow: hidden !important; overscroll-behavior: none !important;',
        '  touch-action: none !important; scrollbar-width: none !important; background: #070b0f !important;',
        '  width: ' + vpW + 'px !important; height: ' + vpH + 'px !important; }',
        'body { display: flex !important; align-items: center !important; justify-content: center !important; }',
        'html::-webkit-scrollbar, body::-webkit-scrollbar { display: none !important; width: 0 !important; height: 0 !important; }',
        '#Background, #NewsFooter, #copyright, .bannerimg, section + section { display: none !important; }',
        '#w, #page, #main { position: fixed !important; top: 0 !important; left: 0 !important; margin: 0 !important; padding: 0 !important;',
        '  overflow: hidden !important; touch-action: none !important; width: ' + vpW + 'px !important; height: ' + vpH + 'px !important;',
        '  display: flex !important; align-items: center !important; justify-content: center !important; }',
        '.GG_header { position: fixed !important; top: 0 !important; left: 0 !important; width: ' + vpW + 'px !important; height: ' + vpH + 'px !important;',
        '  margin: 0 !important; padding: 0 !important; overflow: hidden !important; display: flex !important;',
        '  align-items: center !important; justify-content: center !important; background: #070b0f !important; touch-action: none !important; }',
        '#GameDiv, #Cocos2dGameContainer { position: relative !important; top: auto !important; left: auto !important;',
        '  right: auto !important; bottom: auto !important; margin: 0 auto !important; flex-shrink: 0 !important; }'
      ].join('\n');

      if (window.scrollX !== 0 || window.scrollY !== 0) window.scrollTo(0, 0);

      if (window.cc && cc.view && cc.game && cc.game.frame && typeof cc.view.setFrameSize === 'function') {
        var ratio = 9 / 16;
        if (typeof cc.view.getDesignResolutionSize === 'function') {
          var d = cc.view.getDesignResolutionSize();
          if (d && d.width > 0 && d.height > 0) ratio = d.width / d.height;
        }
        var targetW = vpW;
        var targetH = Math.round(targetW / ratio);
        if (targetH > vpH) {
          targetH = vpH;
          targetW = Math.round(targetH * ratio);
        }
        var cur = cc.view.getFrameSize ? cc.view.getFrameSize() : null;
        if (!cur || Math.abs(cur.width - targetW) > 2 || Math.abs(cur.height - targetH) > 2) {
          cc.view.setFrameSize(targetW, targetH);
        }
        var frameEl = cc.game.frame || document.getElementById('GameDiv') || document.getElementById('Cocos2dGameContainer');
        if (frameEl && frameEl.style) {
          frameEl.style.marginLeft = 'auto';
          frameEl.style.marginRight = 'auto';
          frameEl.style.left = '0px';
        }
      }
    } catch (e) {}
  }

  function applyAll() {
    applyOuter();
    applyInner();
  }

  applyAll();
  setTimeout(applyAll, 250);
  setTimeout(applyAll, 800);
  setTimeout(applyAll, 1800);
  setInterval(applyAll, 1500);
  window.addEventListener('resize', applyAll);
  window.addEventListener('orientationchange', applyAll);
  window.addEventListener('scroll', function () {
    try {
      if (window.scrollX !== 0 || window.scrollY !== 0) window.scrollTo(0, 0);
    } catch (e) {}
  }, { passive: true });
  if (document && typeof document.addEventListener === 'function') {
    document.addEventListener('touchmove', function (e) {
      try {
        var t = e && e.target;
        if (!t || (t.id !== 'GameCanvas' && t.tagName !== 'CANVAS')) {
          if (e.cancelable) e.preventDefault();
        }
      } catch (err) {}
    }, { passive: false });
  }
})();
