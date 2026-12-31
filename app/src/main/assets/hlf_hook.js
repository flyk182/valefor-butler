
(function(){
  // v2：给每次 getList 带递增序号，并记录“请求中”数量，防止旧响应/并发刷新。
  if ((window.__hlfHookV || 0) >= 2) return 'already';
  window.__hlfHooked = true;
  window.__hlfHookV = 2;
  if (!window.__hlfCaptures) window.__hlfCaptures = [];
  window.__hlfListSeq = Number(window.__hlfListSeq || 0);
  window.__hlfListInFlight = Math.max(0, Number(window.__hlfListInFlight || 0));
  const capPush = function(rec) {
    window.__hlfCaptures.push(rec);
    if (window.__hlfCaptures.length > 60) window.__hlfCaptures.shift();
  };
  const origOpen = XMLHttpRequest.prototype.open;
  const origSend = XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.open = function(method, url) {
    this.__hlfUrl = String(url || '');
    this.__hlfMethod = method;
    return origOpen.apply(this, arguments);
  };
  XMLHttpRequest.prototype.send = function() {
    const isList = /raid\/getList/i.test(String(this.__hlfUrl || ''));
    if (isList) {
      this.__hlfReqId = ++window.__hlfListSeq;
      this.__hlfReqStart = Date.now();
      window.__hlfListInFlight += 1;
      this.addEventListener('loadend', function() {
        window.__hlfListInFlight = Math.max(0, window.__hlfListInFlight - 1);
      }, {once: true});
    }
    this.addEventListener('load', function() {
      try {
        const u = String(this.__hlfUrl || '');
        if (/raid\/getList/i.test(u)) {
          capPush({
            url: u,
            method: this.__hlfMethod,
            status: this.status,
            body: this.responseText,
            at: Date.now(),
            reqId: Number(this.__hlfReqId || 0),
            startedAt: Number(this.__hlfReqStart || 0)
          });
        }
      } catch(e) {}
    });
    return origSend.apply(this, arguments);
  };
  const origFetch = window.fetch;
  if (origFetch) {
    window.fetch = function(input, init) {
      const u = (typeof input === 'string') ? input : ((input && input.url) || '');
      const isList = /raid\/getList/i.test(u);
      let reqId = 0;
      let reqStart = 0;
      if (isList) {
        reqId = ++window.__hlfListSeq;
        reqStart = Date.now();
        window.__hlfListInFlight += 1;
      }
      let p;
      try {
        p = origFetch.apply(this, arguments);
      } catch (e) {
        if (isList) window.__hlfListInFlight = Math.max(0, window.__hlfListInFlight - 1);
        throw e;
      }
      return Promise.resolve(p).then(function(resp){
        try {
          if (isList) {
            resp.clone().text().then(function(txt){
              capPush({
                url: u,
                method: (init && init.method) || 'GET',
                status: resp.status,
                body: txt,
                at: Date.now(),
                reqId: reqId,
                startedAt: reqStart
              });
            }).catch(function(){}).then(function(){
              window.__hlfListInFlight = Math.max(0, window.__hlfListInFlight - 1);
            });
          }
        } catch(e) {
          if (isList) window.__hlfListInFlight = Math.max(0, window.__hlfListInFlight - 1);
        }
        return resp;
      }, function(err){
        if (isList) window.__hlfListInFlight = Math.max(0, window.__hlfListInFlight - 1);
        throw err;
      });
    };
  }
  return 'hooked-v2';
})()
