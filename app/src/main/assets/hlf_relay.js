(function () {
  if (window.__hlfRelay) return;
  window.__hlfRelay = true;

  function forwardDown(data, win) {
    try {
      var doc = win.document;
      var frames = doc.querySelectorAll('iframe,frame');
      for (var i = 0; i < frames.length; i++) {
        try {
          if (frames[i].contentWindow) frames[i].contentWindow.postMessage(data, '*');
        } catch (e) {}
      }
    } catch (e) {}
  }

  window.addEventListener('message', function (ev) {
    try {
      var d = ev.data || {};
      if (d && d.__hlfNativeCall) {
        var name = String(d.__hlfNativeCall);
        var args = Array.isArray(d.args) ? d.args : [];
        var ok = false;
        try {
          if (window.AndroidBridge && typeof window.AndroidBridge[name] === 'function') {
            window.AndroidBridge[name].apply(window.AndroidBridge, args);
            ok = true;
          }
        } catch (e) {}
        if (!ok && window.parent && window.parent !== window) {
          try { window.parent.postMessage(d, '*'); } catch (e) {}
        }
        return;
      }
      if (d && d.__hlfCommand !== undefined) {
        forwardDown(d, window);
        return;
      }
      if (d && d.__hlfManifestRequest) {
        forwardDown(d, window);
        return;
      }
      if (d && d.__hlfFrameReady) {
        window.__hlfGameReady = true;
        if (window.parent && window.parent !== window) {
          try { window.parent.postMessage(d, '*'); } catch (e) {}
        }
      }
    } catch (e) {}
  }, false);

  // 供原生 evaluateJavascript 在顶层壳页调用：把清单请求转发给内部游戏 iframe
  window.__hlfRequestManifest = function (scope, kind) {
    forwardDown({ __hlfManifestRequest: { scope: scope || 'raid', kind: kind || 'preload' } }, window);
  };

  // 指令统一由游戏帧内的 orchestrator 直接调用 AndroidBridge.pollCommand 拉取。
  // 顶层 relay 不要再轮询，否则会和游戏帧争抢同一个待处理指令槽，导致缓存探测等指令偶发丢失。
})();
