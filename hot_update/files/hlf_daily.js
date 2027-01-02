/* 台服《Guts!R / Crave Saga》自动日常：页面内直接操作节点。
 * 逻辑与 PC 版 app/daily_auto.py 对齐：所有点击后都等服务器/界面回写再继续。
 * 对外暴露 window.__hlfDaily（通用节点工具）与 window.__hlfDailyAuto（一键日常执行器）。
 */
(function () {
  'use strict';
  if (window.__hlfDaily && window.__hlfDailyAuto) return;

  function compClass(c) { try { return cc.js.getClassName(c) || ''; } catch (e) { return ''; } }
  function scene() {
    try { return cc.director.getScene(); } catch (e) { return null; }
  }
  function at(rel) {
    var s = scene();
    if (!s) return null;
    var parts = String(rel || '').replace(/^\/+|\/+$/g, '').split('/').filter(function (x) { return !!x; });
    if (!parts.length) return s;
    // 1) 从场景根开始按名字逐层找（PC/部分环境可用）
    var cur = s;
    var missing = false;
    for (var i = 0; i < parts.length; i++) {
      var name = parts[i];
      var next = null;
      var arr = cur.children || [];
      for (var j = 0; j < arr.length; j++) {
        if (arr[j] && arr[j].name === name) { next = arr[j]; break; }
      }
      if (!next && cur.getChildByName) {
        try { next = cur.getChildByName(name); } catch (e) { next = null; }
      }
      if (!next) { missing = true; break; }
      cur = next;
    }
    if (!missing) {
      if (isActive(cur)) return cur;
      var hitActive = findBySuffix(s, parts, true);
      return hitActive || cur;
    }
    // 2) 安卓端场景容器名可能不是 Root：按「路径后缀」在整棵场景树中匹配
    //    例如 Root/HomeRoot/HomeWindow/... 可匹配到 Canvas/xxx/HomeRoot/HomeWindow/...
    var hit = findBySuffix(s, parts, true);
    if (hit) return hit;
    return findBySuffix(s, parts, false);
  }
  function pathSuffixMatch(node, parts) {
    var cur = node;
    for (var i = parts.length - 1; i >= 0; i--) {
      if (!cur || cur.name !== parts[i]) return false;
      cur = cur.parent || null;
    }
    return true;
  }
  function findBySuffix(root, parts, activeOnly) {
    if (!root) return null;
    var q = [root];
    var seen = 0;
    while (q.length) {
      var n = q.shift();
      if (!n) continue;
      if (++seen > 20000) break;
      if ((!activeOnly || isActive(n)) && pathSuffixMatch(n, parts)) return n;
      var ch = n.children || [];
      for (var i = 0; i < ch.length; i++) q.push(ch[i]);
    }
    return null;
  }
  function atFrom(root, rel) {
    var cur = root;
    if (!cur) return null;
    var parts = String(rel || '').replace(/^\/+|\/+$/g, '').split('/').filter(function (x) { return !!x; });
    if (!parts.length) return cur;
    var start = cur;
    for (var i = 0; i < parts.length; i++) {
      var name = parts[i];
      var next = null;
      var arr = cur.children || [];
      for (var j = 0; j < arr.length; j++) {
        if (arr[j] && arr[j].name === name) { next = arr[j]; break; }
      }
      if (!next && cur.getChildByName) {
        try { next = cur.getChildByName(name); } catch (e) { next = null; }
      }
      if (!next) {
        var hit = findBySuffix(start, parts.slice(i), true);
        if (hit) return hit;
        return findBySuffix(start, parts.slice(i), false);
      }
      cur = next;
    }
    return cur;
  }
  function isActive(n) { try { return !!(n && n.activeInHierarchy); } catch (e) { return false; } }
  function findDeep(root, pred, activeOnly, limit) {
    if (!root) return null;
    var q = [root];
    var seen = 0;
    var max = limit || 5000;
    while (q.length) {
      var n = q.shift();
      if (!n) continue;
      if (++seen > max) break;
      if (!activeOnly || isActive(n)) {
        try { if (pred(n)) return n; } catch (e) {}
      }
      var ch = n.children || [];
      for (var i = 0; i < ch.length; i++) q.push(ch[i]);
    }
    return null;
  }
  function findAll(root, name, classes, activeOnly) {
    var out = [];
    if (!root) return out;
    var q = [root];
    var seen = 0;
    while (q.length) {
      var n = q.shift();
      if (!n) continue;
      if (++seen > 8000) break;
      if (!activeOnly || isActive(n)) {
        if (!name || n.name === name) out.push(n);
      }
      var ch = n.children || [];
      for (var i = 0; i < ch.length; i++) q.push(ch[i]);
    }
    return out;
  }
  function findAny(root, name) { return findDeep(root, function (n) { return n.name === name; }, false); }
  function findActive(root, name) { return findDeep(root, function (n) { return n.name === name; }, true); }
  function findCompActive(clsName) {
    var s = scene();
    if (!s) return null;
    var q = [s];
    while (q.length) {
      var n = q.shift();
      if (!n) continue;
      if (!isActive(n)) continue;
      var cs = n._components || [];
      for (var i = 0; i < cs.length; i++) {
        if (compClass(cs[i]) === clsName) return cs[i];
      }
      var ch = n.children || [];
      for (var j = 0; j < ch.length; j++) q.push(ch[j]);
    }
    return null;
  }
  function labels(root, activeOnly, skip) {
    var out = [];
    if (!root) return out;
    var q = [root];
    var seen = 0;
    while (q.length) {
      var n = q.shift();
      if (!n) continue;
      if (++seen > 5000) break;
      if (activeOnly && !isActive(n)) continue;
      try {
        if (n.name === 'Label' || n.name === 'RichText' || n.name === 'Value' || n.name === 'DefaultText' || n.name === 'DefaultText2') {
          var c = n.getComponent ? n.getComponent('cc.Label') : null;
          if (!c) c = n.getComponent ? n.getComponent('cc.RichText') : null;
          var t = c && c.string != null ? String(c.string) : '';
          if (t) out.push(t);
        }
      } catch (e) {}
      var ch = n.children || [];
      for (var i = 0; i < ch.length; i++) q.push(ch[i]);
    }
    return out;
  }
  function text(root) {
    if (!root) return '';
    var parts = [];
    var q = [root];
    var seen = 0;
    while (q.length && seen < 5000) {
      var n = q.shift();
      if (!n) continue;
      seen++;
      var cs = n._components || [];
      for (var i = 0; i < cs.length; i++) {
        var nm = compClass(cs[i]);
        if (nm === 'Label' || nm === 'cc.Label' || nm === 'RichText' || nm === 'cc.RichText') {
          try { if (cs[i].string != null && String(cs[i].string).length) parts.push(String(cs[i].string)); } catch (e) {}
        }
      }
      try {
        var lb = n.getComponent && n.getComponent('cc.Label');
        if (lb && lb.string != null && String(lb.string).length) parts.push(String(lb.string));
      } catch (e) {}
      var ch = n.children || [];
      for (var j = 0; j < ch.length; j++) q.push(ch[j]);
    }
    return parts.join('\n');
  }
  function isButtonUsable(n) {
    if (!n || !isActive(n)) return false;
    try {
      if (n.getComponent) {
        var b = n.getComponent('cc.Button');
        if (b) {
          if (b.interactable === false || b.enabled === false) return false;
        }
      }
    } catch (e) {}
    try {
      var cs = n._components || [];
      for (var i = 0; i < cs.length; i++) {
        var c = cs[i];
        if (!c) continue;
        if (c._N$interactable === false) return false;
        var cn = compClass(c);
        if (c.enabled === false && cn !== 'cc.Label' && cn !== 'cc.RichText' && cn !== 'Label' && cn !== 'RichText') return false;
      }
    } catch (e) {}
    var g = findAny(n, 'GrayOut') || findAny(n, 'Grayout');
    if (g && isActive(g)) return false;
    if (n.name === 'GrayOut' || n.name === 'Grayout') return false;
    return true;
  }
  function tapNode(n) {
    if (!n) return 'no_node';
    if (!isActive(n)) return 'inactive';
    var cs = n._components || [];
    // 1) 与 PC 端一致：优先调用按钮自己的 getTapEventFunc() / _tapEventFunc()
    for (var i = 0; i < cs.length; i++) {
      var c = cs[i];
      if (!c) continue;
      try { if (c.enabled === false) continue; } catch (e) {}
      try { if (c._N$interactable === false) return 'disabled'; } catch (e) {}
      try {
        if (typeof c.getTapEventFunc === 'function') {
          var f = c.getTapEventFunc();
          if (typeof f === 'function') { f.call(c); return 'ok'; }
        }
      } catch (e) {}
    }
    for (var j = 0; j < cs.length; j++) {
      var c2 = cs[j];
      if (!c2) continue;
      try { if (c2.enabled === false) continue; } catch (e) {}
      try {
        if (typeof c2._tapEventFunc === 'function') { c2._tapEventFunc(); return 'ok_tap'; }
      } catch (e) {}
    }
    // 2) 其它组件回调兜底
    for (var k = 0; k < cs.length; k++) {
      var c3 = cs[k];
      if (!c3) continue;
      try { if (c3.enabled === false) continue; } catch (e) {}
      try {
        if (typeof c3._onClick === 'function') { c3._onClick(); return 'ok_onclick'; }
        if (typeof c3.onClick === 'function') { c3.onClick(); return 'ok_clickfn'; }
      } catch (e) {}
    }
    // 3) 最后才尝试 cc.Button 原生事件
    try {
      var b = n.getComponent ? (n.getComponent('cc.Button') || n.getComponent('cc.Toggle')) : null;
      if (b) {
        if (b.interactable === false || b.enabled === false) return 'disabled';
        var ce = b.clickEvents || [];
        if (ce.length && ce[0] && typeof ce[0].emit === 'function') { ce[0].emit([n]); return 'ok_event'; }
        if (typeof b._emitClickEvent === 'function') { b._emitClickEvent(); return 'ok_click'; }
      }
    } catch (e) {}
    try {
      if (typeof n.emit === 'function') { n.emit('click'); return 'ok_tap'; }
    } catch (e) {}
    return 'no_handler';
  }
  function tapText(rootRel, regex) {
    var r = typeof rootRel === 'string' && rootRel.indexOf('/') >= 0 && !rootRel.startsWith('Root/') && !rootRel.endsWith('popup')
      ? at(rootRel) : at(rootRel);
    if (!r) return 'no_root';
    var re = new RegExp(regex);
    var q = [r];
    var fallback = null;
    while (q.length) {
      var n = q.shift();
      if (!n) continue;
      if (isActive(n)) {
        if (!fallback && (n.name === 'Button' || n.name === 'CommonButton')) fallback = n;
        var lb = labels(n, true, []);
        var tx = text(n);
        if (re.test(tx) || re.test(lb.join(' '))) {
          var st = tapNode(n);
          if (st === 'ok' || st === 'ok_tap' || st === 'ok_click' || st === 'ok_event' || st === 'ok_onclick' || st === 'ok_clickfn' || st === 'ok_tapfn') return st;
          var b = findDeep(n, function (x) { return x.name === 'Button' || x.name === 'CommonButton'; }, true, 300);
          if (b) {
            var st2 = tapNode(b);
            if (st2.indexOf('ok') === 0) return st2;
          }
        }
      }
      var ch = n.children || [];
      for (var i = 0; i < ch.length; i++) q.push(ch[i]);
    }
    if (fallback) return tapNode(fallback);
    return 'no_match';
  }
  function stateAt(rel) {
    var n = at(rel);
    if (!n) return { exists: false, active: false, aih: false, enabled: false };
    var enabled = true;
    var inter = true;
    try {
      if (n.getComponent) {
        var b = n.getComponent('cc.Button');
        if (b) { if (b.enabled === false) enabled = false; if (b.interactable === false) inter = false; }
      }
    } catch (e) {}
    var g = findAny(n, 'GrayOut') || findAny(n, 'Grayout');
    if (g && isActive(g)) enabled = false;
    return { exists: true, active: !!n.active, aih: isActive(n), enabled: !!(enabled && inter) };
  }
  function reqModule(name) {
    var wins = [window];
    try {
      var frames = document.querySelectorAll('iframe');
      for (var i = 0; i < frames.length; i++) {
        try { if (frames[i].contentWindow) wins.push(frames[i].contentWindow); } catch (e) {}
      }
    } catch (e) {}
    for (var k = 0; k < wins.length; k++) {
      var w = wins[k];
      try { if (typeof w.__require === 'function') { var m = w.__require(name); if (m) return m; } } catch (e) {}
      try { if (typeof w.require === 'function') { var m2 = w.require(name); if (m2) return m2; } } catch (e) {}
      try { if (w.cc && typeof w.cc._require === 'function') { var m3 = w.cc._require(name); if (m3) return m3; } } catch (e) {}
      try { if (w.cc && typeof w.cc.require === 'function') { var m4 = w.cc.require(name); if (m4) return m4; } } catch (e) {}
      try {
        if (w.cc && w.cc.js && typeof w.cc.js.getClassByName === 'function') {
          var cl = w.cc.js.getClassByName(name);
          if (cl) return cl;
        }
      } catch (e) {}
      try { if (w[name]) return w[name]; } catch (e) {}
    }
    return null;
  }

  var D = {
    at: at, atFrom: atFrom, isActive: isActive, findDeep: findDeep, findAll: findAll,
    findAny: findAny, findActive: findActive, findCompActive: findCompActive,
    labels: labels, text: text, tapNode: tapNode, tapText: tapText,
    stateAt: stateAt, isButtonUsable: isButtonUsable, reqModule: reqModule
  };
  window.__hlfDaily = D;

  // ---------------- 执行器 ----------------
  var STEP_DEFS = [
    { id: 'expedition', title: '探索收菜+再次探索', desc: '红点检测 → 全部回收 → 催加载并再次探索' },
    { id: 'guild', title: '公会全部应援', desc: '公会入口 → 全部应援（已置灰自动跳过）' },
    { id: 'vip', title: 'VIP 每日/每月奖励', desc: '按红点判断，领取每日与每月奖励' },
    { id: 'quiz', title: '猜谜（每日一次）', desc: '读取题目答案，点正确选项并领奖' },
    { id: 'ortoh', title: '喂养欧特', desc: '汉堡/啤酒智能选择；满级自动领取并续种原道具' },
    { id: 'practice', title: '每日练习室', desc: '每日一键跳过 → 挑战 → 关闭结算' },
    { id: 'shop', title: '商店清理', desc: '金币商店购买全部；特别页只领免费原神石' },
    { id: 'raid', title: '团体战支援清 RP', desc: '按游戏内当前筛选逐房参战，不喝药，RP 不足结束' },
    { id: 'mission', title: '任务领取全部', desc: '反复「领取全部」直到置灰，含 50 原神石' }
  ];

  var HOME = 'Root/HomeRoot';
  var SUB = 'Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer2/Frame';
  function homeReady() {
    var h = at('Root/HomeRoot');
    if (!isActive(h)) return false;
    var b = at('Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer/Frame/Background/ExpeditionButton/Btn_SquareGrade');
    var m = at('Root/HomeRoot/HomeWindow/HomeTopLayer/SubButton/MissionButton/Btn_NormalMission');
    var q = at('Menu/GlobalFooter/Layout/QuestButton');
    var s = at('Menu/GlobalFooter/Layout/ShopButton');
    var hb = at('Menu/GlobalFooter/Layout/HomeButton');
    return isButtonUsable(b) || isButtonUsable(m) || isButtonUsable(q) || isButtonUsable(s) || isButtonUsable(hb);
  }

  function makeRunner(hooks) {
    hooks = hooks || {};
    var H = {
      log: function (msg, lv) { try { if (hooks.log) hooks.log(msg, lv || 'INFO'); } catch (e) {} },
      checkStop: function () { if (hooks.checkStop) hooks.checkStop(); },
      nap: function (ms) {
        var end = Date.now() + Math.max(0, ms || 0);
        return new Promise(function (resolve, reject) {
          function tick() {
            try { H.checkStop(); } catch (e) { reject(e); return; }
            if (Date.now() >= end) { resolve(); return; }
            setTimeout(tick, Math.min(150, Math.max(1, end - Date.now())));
          }
          tick();
        });
      }
    };
    function active(rel) { return isActive(at(rel)); }
    function anyActive(rels) { for (var i = 0; i < rels.length; i++) if (active(rels[i])) return true; return false; }
    function popupActive(name) {
      if (active('popupParent/' + name)) return true;
      return isActive(findActive(scene(), name));
    }
    function rootActive(name) {
      if (active('Root/' + name)) return true;
      if (active(name)) return true;
      var arr = String(name || '').split('/');
      return isActive(findActive(scene(), arr[arr.length - 1]));
    }
    function waitFor(pred, timeout, desc, interval) {
      var deadline = Date.now() + (timeout || 6000);
      var step = interval || 160;
      return new Promise(function (resolve, reject) {
        function poll() {
          try { H.checkStop(); } catch (e) { reject(e); return; }
          var v = false;
          try { v = !!pred(); } catch (e) { v = false; }
          if (v) { resolve(true); return; }
          if (Date.now() >= deadline) { reject(new Error('等待超时：' + (desc || '条件'))); return; }
          setTimeout(poll, step);
        }
        poll();
      });
    }
    function waitGone(pred, timeout, desc) {
      return waitFor(function () { return !pred(); }, timeout || 6000, (desc || '界面') + '消失', 160);
    }
    function waitRoot(name, timeout) { return waitFor(function () { return rootActive(name); }, timeout || 6000, 'Root/' + name); }
    function waitPopup(name, timeout) { return waitFor(function () { return popupActive(name); }, timeout || 6000, '弹窗 ' + name); }
    function waitPopupGone(name, timeout) { return waitFor(function () { return !popupActive(name); }, timeout || 6000, '弹窗 ' + name + ' 关闭'); }
    function waitGoneExpr(pred, timeout, desc) { return waitFor(function () { return !pred(); }, timeout || 6000, desc); }

    async function clickWhenReady(rel, desc, timeout) {
      H.checkStop();
      var deadline = Date.now() + (timeout || 6000);
      while (Date.now() < deadline) {
        H.checkStop();
        var n = at(rel);
        if (n && isActive(n) && isButtonUsable(n)) {
          var st = tapNode(n);
          if (st === 'ok' || st === 'ok_tap' || st === 'ok_click' || st === 'ok_event' || st === 'ok_onclick' || st === 'ok_clickfn' || st === 'ok_tapfn') {
            H.log('点击：' + (desc || rel), 'INFO');
            return st;
          }
        }
        await H.nap(120);
      }
      throw new Error('按钮不可用：' + (desc || rel));
    }
    async function click(rel, desc, timeout) {
      return clickWhenReady(rel, desc, timeout || 6000);
    }
    async function clickUnder(rootRel, name, desc, timeout) {
      H.checkStop();
      var deadline = Date.now() + (timeout || 6000);
      while (Date.now() < deadline) {
        H.checkStop();
        var r = at(rootRel);
        var n = r ? findActive(r, name) : null;
        if (n && isButtonUsable(n)) {
          var st = tapNode(n);
          if (st === 'ok' || st === 'ok_tap' || st === 'ok_click' || st === 'ok_event' || st === 'ok_onclick' || st === 'ok_clickfn' || st === 'ok_tapfn') {
            H.log('点击：' + (desc || name), 'INFO');
            return st;
          }
        }
        await H.nap(120);
      }
      throw new Error('未找到可点击节点：' + (desc || name));
    }
    async function clickTextUnder(rootRel, regex, desc, timeout) {
      H.checkStop();
      var deadline = Date.now() + (timeout || 6000);
      while (Date.now() < deadline) {
        H.checkStop();
        var r = at(rootRel);
        if (r) {
          var st = tapTextNodeByRegex(r, regex);
          if (st.indexOf('ok') === 0) { H.log('点击：' + (desc || regex), 'INFO'); return st; }
        }
        await H.nap(150);
      }
      throw new Error('未找到文字按钮：' + (desc || regex));
    }
    function tapTextNodeByRegex(root, regex) {
      var re = regex instanceof RegExp ? regex : new RegExp(regex);
      var q = [root];
      var fallback = null;
      while (q.length) {
        var n = q.shift();
        if (!n) continue;
        if (isActive(n)) {
          var tx = text(n);
          if (!fallback && (n.name === 'Button' || n.name === 'CommonButton')) fallback = n;
          if (re.test(tx)) {
            var st = tapNode(n);
            if (st.indexOf('ok') === 0) return st;
            var b = findDeep(n, function (x) { return x.name === 'Button' || x.name === 'CommonButton'; }, true, 200);
            if (b) {
              var st2 = tapNode(b);
              if (st2.indexOf('ok') === 0) return st2;
            }
          }
        }
        var ch = n.children || [];
        for (var i = 0; i < ch.length; i++) q.push(ch[i]);
      }
      if (fallback) return tapNode(fallback);
      return 'no_match';
    }
    function dismissLikePopup() {
      if (!popupActive('LikeCountNoticePopup')) return 0;
      H.log('检测到「受到应援了！」弹窗，点一次确认', 'INFO');
      try {
        var st = tapText('popupParent/LikeCountNoticePopup', '^确认$');
        if (st.indexOf('ok') !== 0) {
          var r = at('popupParent/LikeCountNoticePopup');
          var ns = r ? findAll(r, 'Button', [], true) : [];
          if (ns.length) tapNode(ns[0]);
        }
      } catch (e) {}
      return 1;
    }

    // ---------------- 探索 ----------------
    async function resolveExpeditionResult() {
      if (!active('QuestExpeditionResult')) return false;
      var retryRel = 'QuestExpeditionResult/Group2/ButtonLayout/RetryButton1';
      var screenRel = 'QuestExpeditionResult/ScreenButton';
      var deadline = Date.now() + 16000;
      var lastTap = 0;
      while (Date.now() < deadline) {
        H.checkStop();
        var st = stateAt(retryRel);
        if (st.aih && st.enabled) break;
        var sc = stateAt(screenRel);
        if (sc.aih && sc.enabled && Date.now() - lastTap > 900) {
          H.log('探索奖励播放中，点一次屏幕催加载', 'INFO');
          try { tapNode(at(screenRel)); lastTap = Date.now(); } catch (e) {}
        }
        await H.nap(180);
      }
      await waitFor(function () {
        var s = stateAt(retryRel);
        return !!(s.aih && s.enabled);
      }, 2000, '「再次探索」按钮可用', 140);
      await click(retryRel, '再次探索', 2000);
      try {
        await waitGone(function () { return active('QuestExpeditionResult'); }, 10000, '探索奖励页');
      } catch (e) {
        H.log('再次探索后奖励页还未关闭，先不重复点击', 'WARN');
      }
      return true;
    }
    async function ensureHome() {
      H.checkStop();
      for (var round = 0; round < 4; round++) {
        H.checkStop();
        dismissLikePopup();
        if (active('Root/GachaRoot/OrtohTopWindow')) {
          H.log('检测到残留欧特窗口，点关闭返回主页', 'INFO');
          try {
            await click('Root/GachaRoot/OrtohTopWindow/CloseButton', '欧特关闭', 4000);
            await waitGone(function () { return active('Root/GachaRoot/OrtohTopWindow'); }, 6000, '欧特窗口关闭');
          } catch (e) { H.log('关闭残留欧特窗口失败：' + e.message, 'WARN'); }
        }
        if (active('Root/HomeRoot')) {
          if (popupActive('VipPopup')) {
            H.log('检测到残留 VIP 弹窗，点返回关闭', 'INFO');
            try {
              await click('popupParent/VipPopup/ViewBackButton', 'VIP 返回', 4000);
              await waitPopupGone('VipPopup', 6000);
            } catch (e) {}
          }
          try {
            await waitFor(function () { return homeReady(); }, 5000, '主页入口加载完成', 150);
            await H.nap(250);
            return true;
          } catch (e) {}
        }
        if (active('QuestExpeditionResult')) {
          try { await resolveExpeditionResult(); } catch (e) { H.log('收尾探索结算页失败：' + e.message, 'WARN'); }
        }
        try {
          var homeBtn = 'Menu/GlobalFooter/Layout/HomeButton';
          if (active(homeBtn)) {
            await clickWhenReady(homeBtn, '底部主页按钮', 5000);
          } else {
            await H.nap(450);
          }
        } catch (e) { H.log('回主页点击失败：' + e.message, 'WARN'); }
        try {
          await waitFor(function () { return active('Root/HomeRoot'); }, 4000, 'Root/HomeRoot', 160);
        } catch (e) {}
      }
      dismissLikePopup();
      if (active('Root/HomeRoot')) {
        try {
          await waitFor(function () { return homeReady(); }, 3000, '主页入口加载完成', 150);
          await H.nap(250);
          return true;
        } catch (e) {}
      }
      throw new Error('无法回到主页（当前根节点：' + rootNames() + '）');
    }
    function rootNames() {
      var s = scene();
      if (!s) return '无场景';
      var names = [];
      var arr = s.children || [];
      for (var i = 0; i < arr.length && i < 8; i++) if (arr[i] && arr[i].name) names.push(arr[i].name);
      return '场景子节点=[' + names.join(',') + ']，找不到 HomeRoot 或主页入口';
    }
    async function ensureSubmenuExpanded() {
      var frame = SUB;
      if (active(frame + '/Background')) return true;
      await click(frame + '/OpenButton', '展开主页左侧折叠栏', 4000);
      await waitFor(function () { return active(frame + '/Background'); }, 4000, '左侧折叠栏展开', 150);
      return true;
    }

    async function stepExpedition() {
      await ensureHome();
      var exp = 'Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer/Frame/Background/ExpeditionButton/Btn_SquareGrade';
      await waitFor(function () { return active(exp); }, 3000, '主页探索入口', 150);
      var b = at(exp);
      var p = b ? findAny(b, 'IconAttention') : null;
      if (!p) {
        var par = at('Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer/Frame/Background/ExpeditionButton');
        p = par ? findAny(par, 'IconAttention') : null;
      }
      if (p && !p.active) {
        await ensureHome();
        return { status: 'skipped', reason: '无红点，探索未完成/仍在倒计时' };
      }
      if (!p) H.log('未找到探索红点节点，按进入检查处理', 'WARN');
      await click(exp, '主页探索入口', 4000);
      await waitFor(function () { return active('Root/QuestRoot/QuestSpAreaSelectWindow'); }, 6000, '素材探索页', 150);
      await clickUnder('Root/QuestRoot/QuestSpAreaSelectWindow', 'Full recovery', '全部回收', 6000);
      // 结算奖励逐个弹出时允许点屏幕催加载
      var deadline = Date.now() + 14000;
      var lastTap = 0;
      while (Date.now() < deadline && !active('QuestExpeditionResult')) {
        H.checkStop();
        var sb = stateAt('QuestExpeditionResult/ScreenButton');
        if (sb.aih && sb.enabled && Date.now() - lastTap > 900) {
          try { tapNode(at('QuestExpeditionResult/ScreenButton')); lastTap = Date.now(); } catch (e) {}
        }
        await H.nap(180);
      }
      await waitFor(function () { return active('QuestExpeditionResult'); }, 3000, '探索完成奖励页', 150);
      await resolveExpeditionResult();
      await ensureHome();
      return { status: 'done', reason: '探索已全部回收并重新派出' };
    }

    // ---------------- 公会 ----------------
    async function stepGuild() {
      await ensureHome();
      await click('Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer/Frame/Background/GuildButton/Btn_SquareGrade', '主页公会入口', 5000);
      await waitRoot('GuildRoot', 6000);
      await waitFor(function () { return active('Root/GuildRoot/GuildEntranceWindow'); }, 6000, '公会入口页', 150);
      var btnRel = 'Root/GuildRoot/GuildEntranceWindow/GuildtEntranceLayer/ButtonGroup/ CollectivelyLikeButton';
      var b = at(btnRel);
      var g = b ? findAny(b, 'GrayOut') : null;
      if (g && isActive(g)) {
        await ensureHome();
        return { status: 'skipped', reason: '今日已应援（按钮已置灰）' };
      }
      await click(btnRel, '全部应援', 4000);
      try {
        await waitFor(function () {
          var bb = at(btnRel);
          var gg = bb ? findAny(bb, 'GrayOut') : null;
          return !!(gg && isActive(gg));
        }, 9000, '全部应援按钮置灰', 180);
      } catch (e) {
        H.log('点完全部应援后按钮尚未置灰，先回主页', 'WARN');
        await ensureHome();
        return { status: 'blocked', reason: '全部应援后按钮未置灰，未能确认成功' };
      }
      await ensureHome();
      return { status: 'done', reason: '已点全部应援，按钮已置灰' };
    }

    // ---------------- VIP ----------------
    async function vipClaimCurrent(panelName, label) {
      var panel = 'popupParent/VipPopup/' + panelName;
      var btn = panel + '/AcquireGroup/BulkreceiptButton';
      var b = at(btn);
      if (!b) throw new Error('未找到' + label + '领取按钮');
      var g = findAny(b, 'Grayout') || findAny(b, 'GrayOut');
      var pa = at(panel);
      var unavailable = pa ? findAny(pa, 'IsNotAvailableSection') : null;
      var en = true;
      try {
        if (b.getComponent) {
          var bc = b.getComponent('cc.Button');
          if (bc) en = !(bc.enabled === false || bc.interactable === false);
        }
      } catch (e) {}
      if ((g && isActive(g)) || (unavailable && isActive(unavailable)) || !en) {
        H.log('VIP ' + label + '：已领取/不可领（按钮置灰）', 'INFO');
        return false;
      }
      await click(btn, 'VIP ' + label + '领取', 4000);
      await waitPopup('ReceiveItemListPopup', 7000);
      await click('popupParent/ReceiveItemListPopup/ButtonLayout/DecisionButton', '确认领取道具', 5000);
      await waitPopupGone('ReceiveItemListPopup', 6000);
      H.log('VIP ' + label + '：已领取', 'OK');
      return true;
    }
    async function stepVip() {
      await ensureHome();
      var vipBtn = 'Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer2/Frame/Background/VipButton/Btn_SquareGrade';
      var b = at(vipBtn);
      var r = b ? findAny(b, 'Base_RedRhombus') : null;
      if (!b || !r) return { status: 'skipped', reason: 'VIP 红点未亮，今日/本月奖励已领' };
      if (!r.active) return { status: 'skipped', reason: 'VIP 红点未亮，今日/本月奖励已领' };
      await ensureSubmenuExpanded();
      await click(vipBtn, 'VIP 入口', 4000);
      await waitPopup('VipPopup', 6000);
      var panels = [['MainControlGroup', '每日奖励'], ['MainControlGroupMonthly', '每月奖励']];
      var first = null;
      for (var i = 0; i < panels.length; i++) {
        if (active('popupParent/VipPopup/' + panels[i][0])) { first = panels[i]; break; }
      }
      if (!first) {
        await waitFor(function () {
          var p = at('popupParent/VipPopup');
          return !!(p && (findActive(p, 'MainControlGroup') || findActive(p, 'MainControlGroupMonthly')));
        }, 4000, 'VIP 奖励面板', 150);
        for (var j = 0; j < panels.length; j++) {
          if (active('popupParent/VipPopup/' + panels[j][0])) { first = panels[j]; break; }
        }
      }
      if (!first) throw new Error('VIP 页面内未找到每日/每月奖励面板');
      var other = first[0] === panels[0][0] ? panels[1] : panels[0];
      var claimed = [];
      if (await vipClaimCurrent(first[0], first[1])) claimed.push(first[1].replace('奖励', ''));
      await click('popupParent/VipPopup/SwitchButton', 'VIP 切换奖励面板', 4000);
      await waitFor(function () { return active('popupParent/VipPopup/' + other[0]); }, 5000, 'VIP ' + other[1] + '面板', 150);
      if (await vipClaimCurrent(other[0], other[1])) claimed.push(other[1].replace('奖励', ''));
      await click('popupParent/VipPopup/ViewBackButton', 'VIP 返回', 4000);
      await waitPopupGone('VipPopup', 6000);
      await ensureHome();
      if (!claimed.length) return { status: 'skipped', reason: 'VIP 页面内没有可领奖励' };
      return { status: 'done', reason: '已领取 VIP ' + claimed.join('、') + '奖励' };
    }

    // ---------------- 猜谜 ----------------
    function quizComp() { return findCompActive('QuizTopWindow'); }
    function quizReady() {
      var w = quizComp();
      if (!w || !w._quizInfo) return false;
      var a = w.answersButtonList || [];
      if (a.length < 4) return false;
      var vis = 0, en = 0;
      for (var i = 0; i < a.length; i++) {
        var b = a[i];
        if (b && b.node && isActive(b.node)) { vis++; if (b._enable !== false && b.node.activeInHierarchy) en++; }
      }
      var no = 0;
      try { no = Number(w._quizInfo.getAnswerNo()); } catch (e) { no = Number((w._quizInfo._data || {}).answerNo || 0); }
      return vis >= 4 && en >= 1 && no >= 1;
    }
    function quizAnswerInfo() {
      var w = quizComp();
      if (!w || !w._quizInfo) return null;
      var info = w._quizInfo;
      var d = info._data || {};
      var qid = '';
      try { qid = String(info.getQuizQuestionId ? info.getQuizQuestionId() : (d.quizQuestionId || '')); } catch (e) { qid = String(d.quizQuestionId || ''); }
      var no = 0;
      try { no = Number(info.getAnswerNo ? info.getAnswerNo() : d.answerNo); } catch (e) { no = Number(d.answerNo || 0); }
      var choices = [];
      try {
        choices = [info.getChoices1 ? info.getChoices1() : (d.choices1 || ''), info.getChoices2 ? info.getChoices2() : (d.choices2 || ''),
          info.getChoices3 ? info.getChoices3() : (d.choices3 || ''), info.getChoices4 ? info.getChoices4() : (d.choices4 || '')];
      } catch (e) {
        choices = [d.choices1 || '', d.choices2 || '', d.choices3 || '', d.choices4 || ''];
      }
      return { qid: qid || ('q-' + Date.now()), no: no, answer: (no >= 1 && no <= 4) ? String(choices[no - 1] || '') : '', choices: choices };
    }
    function quizAnswerTap(info) {
      var w = quizComp();
      if (!w) return 'no_window';
      var list = w.answersButtonList || [];
      var btn = list[info.no - 1];
      if (!btn || !btn.node) return 'no_answer_button';
      if (!isActive(btn.node)) return 'not_question_phase';
      if (btn._enable === false) return 'buttons_disabled';
      try {
        if (typeof btn._tapEventFunc === 'function') { btn._tapEventFunc(); return 'ok_tap_event'; }
      } catch (e) {}
      try {
        if (typeof w._correctAnimation === 'function') { w._correctAnimation(info.no); return 'ok_correct_animation'; }
      } catch (e) {}
      return 'no_tap_handler';
    }
    async function stepQuiz() {
      await ensureHome();
      var quizBtn = 'Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer2/Frame/Background/QuizButton';
      var b = at(quizBtn);
      var r = b ? findAny(b, 'IconAttention') : null;
      if (!b || !r) return { status: 'skipped', reason: '猜谜红点未亮，今日已答' };
      if (!r.active) return { status: 'skipped', reason: '猜谜红点未亮，今日已答' };
      await ensureSubmenuExpanded();
      await click(quizBtn, '猜谜入口', 4000);
      await waitRoot('QuizRoot', 6000);
      await waitFor(function () { return active('Root/QuizRoot/QuizTopWindow'); }, 6000, '猜谜开始页', 150);
      await click('Root/QuizRoot/QuizTopWindow/Button/StartButton', '挑战猜谜', 5000);
      await waitFor(quizReady, 10000, '猜谜题目与选项', 180);
      var info = quizAnswerInfo();
      if (!info || !(info.no >= 1 && info.no <= 4)) throw new Error('读取猜谜答案失败');
      H.log('猜谜题目 ' + info.qid + '：答案 ' + info.no + '「' + info.answer + '」', 'INFO');
      var res = quizAnswerTap(info);
      if (res.indexOf('ok') !== 0) throw new Error('猜谜作答点击失败：' + res);
      await waitFor(function () {
        var root = at('Root/QuizRoot/QuizTopWindow');
        var n = at('Root/QuizRoot/QuizTopWindow/Button/NextButton');
        if (!isActive(n)) return false;
        var w = quizComp();
        var a = (w && w.answersButtonList) || [];
        var anyBtn = false;
        for (var i = 0; i < a.length; i++) if (a[i] && a[i].node && isActive(a[i].node)) anyBtn = true;
        var t = text(root);
        return !anyBtn || /答对|正解|正确/.test(t);
      }, 10000, '猜谜答对结果', 180);
      await click('Root/QuizRoot/QuizTopWindow/Button/NextButton', '猜谜结束', 5000);
      var gotPopup = false;
      var t0 = Date.now();
      while (Date.now() - t0 < 6000) {
        H.checkStop();
        if (popupActive('QuizReceiveItemConfirmPopup')) { gotPopup = true; break; }
        if (active('Root/QuizRoot/QuizTopWindow/Button/StartButton')) break;
        await H.nap(180);
      }
      if (gotPopup) {
        await click('popupParent/QuizReceiveItemConfirmPopup/ButtonLayout/DecisionButton', '领取猜谜奖励', 5000);
        await waitPopupGone('QuizReceiveItemConfirmPopup', 6000);
        H.log('猜谜奖励已领取（原神石免费×10）', 'OK');
      } else {
        H.log('猜谜结束未出现奖励弹窗（可能今日奖励已领过）', 'INFO');
      }
      await ensureHome();
      return { status: 'done', reason: '猜谜已答对：' + (info.answer || info.no) };
    }

    // ---------------- 欧特 ----------------
    var ORTOH_WIN = 'Root/GachaRoot/OrtohTopWindow';
    var ORTOH_ENTRY = 'Root/HomeRoot/HomeWindow/HomeTopLayer/HomeSubMenuLayer2/Frame/Background/ortohNurtureButton';
    var ORTOH_INTIMATE = ORTOH_WIN + '/Layout/intimacyButton';
    var ORTOH_PRESENT = ORTOH_WIN + '/Layout/presentButton';
    var ORTOH_SELECT = ORTOH_WIN + '/Layout/intimacyselectitemButton';
    var ORTOH_RECEIVE = ORTOH_WIN + '/DecisionButton';
    var ORTOH_CLOSE = ORTOH_WIN + '/CloseButton';
    var ORTOH_MEM_KEY = 'hlf_ortoh_seed_v1';

    function ortohMemLoad() {
      try { var raw = localStorage.getItem(ORTOH_MEM_KEY); var o = raw ? JSON.parse(raw) : {}; return o && typeof o === 'object' ? o : {}; } catch (e) { return {}; }
    }
    function ortohMemSave(o) {
      try { localStorage.setItem(ORTOH_MEM_KEY, JSON.stringify(o || {})); } catch (e) {}
    }
    function ortohRemember(slotId, itemId, itemName) {
      slotId = Number(slotId || 1); itemId = Number(itemId || 0);
      if (itemId <= 0) return;
      var mem = ortohMemLoad();
      var key = String(slotId);
      var cur = mem[key] && typeof mem[key] === 'object' ? mem[key] : {};
      var oldId = Number(cur.item_id || 0);
      var oldName = String(cur.item_name || '');
      var name = String(itemName || oldName || '');
      if (oldId === itemId && (!name || oldName === name)) return;
      mem[key] = { item_id: itemId, item_name: name };
      ortohMemSave(mem);
    }
    function ortohGetSeed(slotId) {
      var mem = ortohMemLoad();
      var ent = mem[String(Number(slotId || 1))];
      if (!ent || typeof ent !== 'object') return { id: 0, name: '' };
      return { id: Number(ent.item_id || 0), name: String(ent.item_name || '') };
    }
    function ortohBtn(w) {
      if (!w) return { active: false, interactable: false, enabled: false };
      var n = w.node || w;
      var inter = true, en = true, active = false;
      try { inter = (w.interactable !== undefined) ? !!w.interactable : true; } catch (e) {}
      try { en = (w.enabled !== false); } catch (e) {}
      try { active = isActive(n); } catch (e) {}
      return { active: active, interactable: inter, enabled: en };
    }
    function ortohState() {
      var win = at(ORTOH_WIN);
      if (!isActive(win)) return { open: false };
      var comp = null;
      var cs = win._components || [];
      for (var i = 0; i < cs.length; i++) {
        if (compClass(cs[i]) === 'OrtohTopWindow') { comp = cs[i]; break; }
      }
      if (!comp) return { open: true, loaded: false };
      var uh = null;
      try { uh = comp._userHarvest || null; } catch (e) {}
      var gauge = [];
      try {
        var gn = at(ORTOH_WIN + '/nurtureBass/stageGaugeBass');
        gauge = gn ? labels(gn, false, []) : [];
      } catch (e) {}
      var out = {
        open: true, loaded: false, slotId: 0, hasItem: false,
        intimate: ortohBtn(comp.intimateButton), present: ortohBtn(comp.presentButton),
        endToday: ortohBtn(comp.endTodayButton), select: ortohBtn(comp.selectButton),
        back: ortohBtn(comp.backButton), gauge: gauge,
        dailyMax: 1, extraFeed: 0, passActive: false, usedToday: 0,
        feedsLeftToday: 0, pointsToNext: 0, beerCount: 0
      };
      try { out.slotId = Number(comp._currentSlotId || 0); } catch (e) {}
      try {
        out.loaded = !!(comp.selectButton && comp.receiveButton && comp.backButton && comp.intimateButton && comp.presentButton);
      } catch (e) {}
      try { out.beerCount = Number((comp.presentTotalCount && comp.presentTotalCount.string) || 0); } catch (e) {}
      var HM = null, DT = null, mm = null, rt = '000000';
      try {
        HM = reqModule('HarvestMasterUtils');
        DT = reqModule('DateTimeUtils');
        mm = HM.getMainMaster();
        rt = mm ? mm.getResetTime() : '000000';
      } catch (e) {}
      try {
        var CU = reqModule('CampaignUtils');
        if (CU && typeof CU.getLimitBreakOrutoPresent === 'function') out.extraFeed = Number(CU.getLimitBreakOrutoPresent() || 0);
      } catch (e0) {}
      out.passActive = out.extraFeed > 0;
      try {
        var baseMax = (mm && typeof mm.getGiftCount === 'function') ? Number(mm.getGiftCount()) : 1;
        out.dailyMax = (baseMax > 0 ? baseMax : 1) + out.extraFeed;
      } catch (e1) { out.dailyMax = 1 + out.extraFeed; }
      if (uh) {
        try {
          out.todayCount = Number(uh.getTodayCount());
          out.harvestDate = String(uh.getHarvestDate() || '');
          out.point = Number(uh.getPoint());
          out.level = Number(uh.getLevel());
          out.itemId = Number(uh.getItemId());
          out.hasItem = !!(out.itemId && out.itemId > 0);
        } catch (e) {}
        try {
          if (DT) {
            var todayKey = String(DT.getCheckDate(DT.getCurrentDate(), rt));
            var harvestKey = out.harvestDate ? String(DT.getCheckDate(out.harvestDate, rt)) : '';
            out.usedToday = (harvestKey && harvestKey === todayKey) ? out.todayCount : 0;
          } else { out.usedToday = out.todayCount; }
        } catch (e2) { out.usedToday = out.todayCount || 0; }
        out.feedsLeftToday = Math.max(0, out.dailyMax - out.usedToday);
      } else {
        out.feedsLeftToday = out.dailyMax;
      }
      if (out.hasItem) {
        try {
          var IM = reqModule('ItemMasterUtils');
          var im = HM.getItemMaster(out.itemId);
          out.levelMax = im ? Number(im.getHarvestItemLevelMax()) : 0;
          out.isMaxLevel = !!(out.levelMax > 0 && out.level >= out.levelMax);
          out.receiveDate = String(uh.getReceiveDate() || '');
          out.canReceiveToday = !out.receiveDate || String(DT.getCheckDate(out.receiveDate, rt)) < String(DT.getCheckDate(DT.getCurrentDate(), rt));
          try {
            var dm = HM.getDetailMaster(out.itemId, out.level);
            if (dm && !out.isMaxLevel) {
              out.pointsToNext = Math.max(0, Number(dm.getNextLevelPoint()) + Number(dm.getTotalHarvestPoint()) - Number(out.point));
            } else { out.pointsToNext = 0; }
          } catch (e3) { out.pointsToNext = 0; }
          try {
            var main = IM.getMainMaster(im.getItemId());
            out.seedName = (main && main.getName) ? String(main.getName()) : '';
          } catch (e2) {}
        } catch (e) { out.err = String(e); }
      } else {
        out.itemId = 0; out.todayCount = out.todayCount || 0; out.harvestDate = out.harvestDate || '';
        out.point = out.point || 0; out.level = out.level || 0; out.levelMax = 0; out.isMaxLevel = false;
        out.receiveDate = out.receiveDate || ''; out.canReceiveToday = true; out.seedName = ''; out.pointsToNext = 0;
      }
      out.ready = !!(out.loaded && (out.hasItem || (out.select && out.select.active) || (out.endToday && out.endToday.active)));
      return out;
    }
    function ortohChanged(before, now) {
      if (!now || !now.open || !now.loaded) return false;
      if (!!now.hasItem !== !!before.hasItem) return true;
      if (Number(now.itemId || 0) !== Number(before.itemId || 0)) return true;
      if (Number(now.todayCount || 0) !== Number(before.todayCount || 0)) return true;
      if (String(now.harvestDate || '') !== String(before.harvestDate || '')) return true;
      if (Number(now.point || 0) !== Number(before.point || 0)) return true;
      if (Number(now.level || 0) !== Number(before.level || 0)) return true;
      if (Number(now.levelMax || 0) !== Number(before.levelMax || 0)) return true;
      if (!!now.isMaxLevel !== !!before.isMaxLevel) return true;
      if (String(now.receiveDate || '') !== String(before.receiveDate || '')) return true;
      return JSON.stringify(now.gauge || []) !== JSON.stringify(before.gauge || []);
    }
    function ortohCanUse(btn) { return !!(btn && btn.active && btn.interactable && btn.enabled !== false); }
    function ortohChooseFeed(st) {
      var canBeer = ortohCanUse(st.present);
      var canBurger = ortohCanUse(st.intimate);
      if (!canBeer && !canBurger) return { choice: null, why: '两个喂养按钮都不可用' };
      var R = Number(st.pointsToNext || 0);
      var L = Number(st.feedsLeftToday || 0);
      var beer = Number(st.beerCount || 0);
      if (R <= 0 || L <= 0) return { choice: null, why: '剩余点数或今日次数为 0（剩' + R + '点，今日剩' + L + '次）' };
      if (!canBurger) {
        if (canBeer) return { choice: 'beer', why: '只剩啤酒可用（剩' + R + '点，今日' + L + '次）' };
        return { choice: null, why: '不可喂养' };
      }
      if (!canBeer) return { choice: 'burger', why: '啤酒不可用/已耗尽，用汉堡（剩' + R + '点，今日' + L + '次）' };
      if (R <= 2 * L) {
        var needBeer = Math.max(0, R - L);
        if (needBeer <= 0) return { choice: 'burger', why: '剩' + R + '点/今日' + L + '次，全用汉堡刚好够，不耗啤酒' };
        if (beer >= needBeer) return { choice: 'beer', why: '剩' + R + '点/今日' + L + '次，需' + needBeer + '瓶啤酒刚好补满（有' + beer + '瓶），选啤酒' };
        return { choice: 'burger', why: '剩' + R + '点/今日' + L + '次，需' + needBeer + '瓶啤酒但只有' + beer + '瓶，改用汉堡不硬凑' };
      }
      return { choice: 'burger', why: '剩' + R + '点超过今日' + L + '次上限（最多' + (2 * L) + '点），用汉堡节省啤酒' };
    }
    async function ortohCancelPopup(name) {
      try {
        var p = at('popupParent/' + name);
        if (p) {
          var b = findActive(p, 'CancelButton');
          if (b) tapNode(b);
        }
        await waitPopupGone(name, 4000);
      } catch (e) {}
    }
    async function closeOrtohWindow() {
      if (!active(ORTOH_WIN)) return false;
      await click(ORTOH_CLOSE, '关闭欧特窗口', 4000);
      await waitGone(function () { return active(ORTOH_WIN); }, 6000, '欧特窗口关闭');
      return true;
    }
    async function ortohWaitChanged(before, timeout, desc) {
      await waitFor(function () { return ortohChanged(before, ortohState()); }, timeout || 15000, desc || '欧特服务器回应', 220);
    }
    async function ortohReceiveMax(before) {
      if (!(before.isMaxLevel && before.canReceiveToday)) throw new Error('欧特未满级或今日已领取，拒绝点击领取');
      H.log('欧特已满级，开始领取满级奖励', 'INFO');
      await click(ORTOH_RECEIVE, '欧特满级领取', 4000);
      await waitPopup('ReceiveItemConfirmPopup', 6000);
      await H.nap(250);
      var p = at('popupParent/ReceiveItemConfirmPopup');
      var a = p ? findAny(p, 'DefaultText') : null;
      var b = p ? findAny(p, 'DefaultText2') : null;
      var finalOk = !!(a && isActive(a) && (!b || !isActive(b)));
      if (!finalOk) {
        await ortohCancelPopup('ReceiveItemConfirmPopup');
        throw new Error('欧特领取确认框不是最终阶段样式，已取消，未领取');
      }
      await click('popupParent/ReceiveItemConfirmPopup/ButtonLayout/DecisionButton', '确认领取欧特满级奖励', 5000);
      try { await waitPopupGone('ReceiveItemConfirmPopup', 5000); } catch (e) {}
      await waitPopup('ReceiveItemListPopup', 15000);
      await H.nap(250);
      await click('popupParent/ReceiveItemListPopup/ButtonLayout/DecisionButton', '确认欧特领取结果', 5000);
      await waitPopupGone('ReceiveItemListPopup', 6000);
      await H.nap(300);
      await ortohWaitChanged(before, 15000, '欧特满级领取后状态刷新');
      await H.nap(250);
      H.log('欧特满级奖励已领取', 'OK');
      return ortohState();
    }
    async function ortohReplant(st) {
      if (st.hasItem) return { ok: false, st: st };
      if (!(st.select && st.select.active && st.select.interactable && st.select.enabled !== false)) return { ok: false, st: st };
      var slotId = Number(st.slotId || 1);
      var want = ortohGetSeed(slotId);
      var wantId = want.id;
      var wantName = want.name;
      if (!wantId && !wantName) {
        H.log('欧特槽位为空，没有道具记忆，按汉堡包名称尝试续种', 'WARN');
        wantName = '汉堡';
      }
      var before = st;
      await click(ORTOH_SELECT, '选择欧特续种道具', 4000);
      await waitPopup('ItemSelectionPopup', 6000);
      await H.nap(350);
      var p = at('popupParent/ItemSelectionPopup');
      if (!p) throw new Error('欧特续种弹窗未打开');
      var q = [p], items = [];
      while (q.length) {
        var n = q.shift();
        if (!n || !isActive(n)) continue;
        var cs = n._components || [];
        for (var i = 0; i < cs.length; i++) {
          if (compClass(cs[i]) === 'OrtohAwakePieceItem') {
            var lb = text(n);
            var ex = false;
            try { ex = !!(cs[i].exclamationMark && cs[i].exclamationMark.active); } catch (e) {}
            items.push({ node: n, index: Number(cs[i].index), label: lb, exclam: ex });
          }
        }
        var ch = n.children || [];
        for (var j = 0; j < ch.length; j++) q.push(ch[j]);
      }
      var pick = null;
      for (var k = 0; k < items.length; k++) if (wantId > 0 && items[k].index === wantId) { pick = items[k]; break; }
      if (!pick && wantName) {
        for (var k2 = 0; k2 < items.length; k2++) if (items[k2].label.indexOf(wantName) >= 0) { pick = items[k2]; break; }
      }
      if (!pick && !wantId) {
        for (var k3 = 0; k3 < items.length; k3++) if (/汉堡|漢堡/.test(items[k3].label)) { pick = items[k3]; break; }
      }
      if (!pick) {
        await ortohCancelPopup('ItemSelectionPopup');
        throw new Error('欧特续种选不到原道具（可选项：' + items.map(function (x) { return x.index + ':' + x.label; }).join(' / ') + '）');
      }
      if (pick.exclam) {
        await ortohCancelPopup('ItemSelectionPopup');
        throw new Error('欧特续种道具数量不足：' + pick.label);
      }
      var tap = tapNode(pick.node);
      if (tap.indexOf('ok') !== 0) {
        await ortohCancelPopup('ItemSelectionPopup');
        throw new Error('欧特续种点击道具失败：' + tap);
      }
      H.log('欧特续种：已选中 ' + (pick.label || wantName || wantId), 'INFO');
      try { await clickWhenReady('popupParent/ItemSelectionPopup/ButtonLayout/DecisionButton', '欧特续种使用按钮', 3000); }
      catch (e) { await ortohCancelPopup('ItemSelectionPopup'); throw e; }
      await waitPopup('ItemSelectionConfirmPopup', 6000);
      await H.nap(250);
      try { await clickWhenReady('popupParent/ItemSelectionConfirmPopup/UseButton', '欧特续种确认按钮', 3000); }
      catch (e) {
        await ortohCancelPopup('ItemSelectionConfirmPopup');
        await ortohCancelPopup('ItemSelectionPopup');
        throw e;
      }
      try { await waitPopupGone('ItemSelectionConfirmPopup', 5000); } catch (e) {}
      try { await waitPopupGone('ItemSelectionPopup', 5000); } catch (e) {}
      await ortohWaitChanged(before, 15000, '欧特续种服务器回应');
      await H.nap(350);
      var st2 = ortohState();
      if (!st2.hasItem) throw new Error('欧特续种后仍未检测到槽位道具');
      ortohRemember(slotId, st2.itemId || wantId, st2.seedName || wantName);
      H.log('欧特续种完成，已放回原道具', 'OK');
      return { ok: true, st: st2 };
    }
    async function stepOrtoh() {
      await ensureHome();
      await ensureSubmenuExpanded();
      await clickWhenReady(ORTOH_ENTRY, '欧特入口', 4000);
      await waitRoot('GachaRoot', 6000);
      await waitFor(function () { var s = ortohState(); return !!(s && s.open && s.ready); }, 8000, '欧特页面加载完成', 200);
      await H.nap(250);
      var fed = 0, beerUsed = 0, burgerUsed = 0, received = 0, replanted = 0;
      var stFinal = ortohState();
      try {
        for (var phase = 0; phase < 5; phase++) {
          H.checkStop();
          var st = ortohState();
          if (!st.open) throw new Error('欧特窗口不在前台');
          if (!st.ready) {
            try { await waitFor(function () { var s2 = ortohState(); return !!(s2 && s2.open && s2.ready); }, 4000, '欧特页面状态刷新', 200); } catch (e) {}
            st = ortohState();
          }
          if (!st.hasItem) {
            if (replanted >= 1) break;
            var rr = await ortohReplant(st);
            if (rr.ok) { replanted++; continue; }
            break;
          }
          ortohRemember(st.slotId || 1, st.itemId || 0, st.seedName || '');
          if (st.isMaxLevel) {
            if (st.canReceiveToday) {
              if (received >= 1) { H.log('欧特领取后仍显示可领取，停止不重复点击', 'WARN'); break; }
              await ortohReceiveMax(st);
              received++;
              continue;
            }
            break;
          }
          for (var feedN = 0; feedN < 2; feedN++) {
            H.checkStop();
            var now = ortohState();
            if (!now.hasItem || now.isMaxLevel) break;
            var sel = ortohChooseFeed(now);
            if (!sel.choice) break;
            var kind = sel.choice === 'beer' ? '啤酒' : '汉堡包';
            var btnRel = sel.choice === 'beer' ? ORTOH_PRESENT : ORTOH_INTIMATE;
            var desc = sel.choice === 'beer' ? '欧特喂养·啤酒（亲密度+2）' : '欧特喂养·汉堡包（亲密度+1）';
            H.log('欧特喂养决策：' + sel.why, 'INFO');
            await clickWhenReady(btnRel, desc, 2500);
            await ortohWaitChanged(now, 12000, '欧特喂养服务器回应（' + kind + '）');
            await H.nap(350);
            fed++;
            if (sel.choice === 'beer') beerUsed++; else burgerUsed++;
            H.log('欧特第 ' + fed + ' 次喂养完成：' + kind, 'OK');
          }
          var afterFeed = ortohState();
          if (afterFeed.hasItem && afterFeed.isMaxLevel && afterFeed.canReceiveToday) continue;
          break;
        }
        stFinal = ortohState();
      } finally {
        try { await closeOrtohWindow(); } catch (e) { H.log('关闭欧特窗口异常：' + e.message, 'WARN'); }
        try { await ensureHome(); } catch (e) { H.log('欧特页返回主页异常：' + e.message, 'WARN'); }
      }
      if (received <= 0 && replanted <= 0 && fed <= 0) {
        if ((stFinal.endToday || {}).active) {
          if (!stFinal.hasItem) {
            if ((stFinal.select || {}).active) return { status: 'skipped', reason: '欧特槽位为空且未找到可续种的原道具' };
            return { status: 'skipped', reason: '今日欧特已领取，等待下次日常自动续种' };
          }
          return { status: 'skipped', reason: '今日欧特已喂养（今日已结束）' };
        }
        if (!stFinal.hasItem && (stFinal.select || {}).active) return { status: 'skipped', reason: '欧特槽位为空，未找到可续种的原道具' };
        return { status: 'skipped', reason: '欧特当前无需操作' };
      }
      var parts = [];
      if (received) parts.push('满级领取 ×1');
      if (replanted) parts.push('已续种原欧特道具');
      if (fed) {
        var ft = [];
        if (beerUsed) ft.push('啤酒 ×' + beerUsed);
        if (burgerUsed) ft.push('汉堡包 ×' + burgerUsed);
        parts.push('喂养 ' + fed + ' 次（' + ft.join('、') + '）');
      }
      if (received && replanted <= 0 && !stFinal.hasItem) parts.push('今日不能再续种，下次日常自动续种');
      return { status: 'done', reason: '欧特：' + parts.join('；') };
    }

    // ---------------- 练习室 ----------------
    async function stepPractice() {
      await ensureHome();
      await clickWhenReady('Menu/GlobalFooter/Layout/QuestButton', '底部关卡按钮', 6000);
      await waitRoot('QuestTopRoot', 6000);
      await waitFor(function () { return active('Root/QuestTopRoot/QuestTopWindow'); }, 5000, '关卡TOP', 150);
      var btnRel = 'Root/QuestTopRoot/QuestTopWindow/QuestTopLayer/ButtonGroup/DailySkipAllButton';
      var b = at(btnRel);
      var mark = b ? findAny(b, 'ExecutableMark') : null;
      if (mark && !mark.active) {
        await ensureHome();
        return { status: 'skipped', reason: '每日练习室已完成（可执行标记已灭）' };
      }
      await click(btnRel, '每日一键跳过', 5000);
      await waitPopup('DailyBulkSkipConfirmPopup', 6000);
      var popupRel = 'popupParent/DailyBulkSkipConfirmPopup';
      var pr = at(popupRel);
      var tx = pr ? text(pr) : '';
      H.log('跳过确认弹窗：' + tx.slice(0, 180), 'INFO');
      if (/AP\s*不足|体力不足|体力が不足/.test(tx)) return { status: 'blocked', reason: 'AP 不足，已停在确认弹窗' };
      var m = tx.match(/消耗\s*AP[^\d]{0,6}(\d+)/) || tx.match(/消費\s*AP[^\d]{0,6}(\d+)/);
      var cost = m ? Number(m[1]) : null;
      if (cost != null) H.log('练习室本次显示消耗 AP=' + cost + '（按钮可用性由游戏判定）', 'INFO');
      var sortie = popupRel + '/SortieButton';
      try { await clickWhenReady(sortie, '挑战按钮可用', 3000); }
      catch (e) {
        H.log('挑战按钮不可用：' + e.message, 'WARN');
        return { status: 'blocked', reason: '挑战按钮不可用（可能 AP 不足或次数用尽）' };
      }
      await click(sortie, '挑战（确认跳过）', 3000);
      await waitFor(function () { return active('DailyBulkSkipResult'); }, 16000, '练习室跳过结算页', 200);
      await click('DailyBulkSkipResult/Group1/Buttons/NextButton1', '前往下一页', 5000);
      await waitFor(function () { return active('DailyBulkSkipResult/Group2/Buttons/NextButton2'); }, 8000, '练习室结算第二页', 180);
      await click('DailyBulkSkipResult/Group2/Buttons/NextButton2', '关卡TOP', 5000);
      await waitGone(function () { return active('DailyBulkSkipResult'); }, 8000, '练习室结算关闭');
      var mark2 = at(btnRel) ? findAny(at(btnRel), 'ExecutableMark') : null;
      if (mark2 && mark2.active) {
        await ensureHome();
        return { status: 'failed', reason: '练习室完成后可执行标记仍亮' };
      }
      await ensureHome();
      return { status: 'done', reason: '每日练习室已通过每日一键跳过完成' };
    }

    // ---------------- 商店 ----------------
    function shopSelectTab(tabName) {
      var r = at('Root/ShopRoot/ShopListWindow2');
      if (!r) return 'no_shop';
      function tapUnder(node) {
        var st = tapNode(node);
        if (st.indexOf('ok') === 0) return st;
        var q = [node];
        while (q.length) {
          var n = q.shift();
          if (!n || !isActive(n)) continue;
          if (n !== node) {
            var s2 = tapNode(n);
            if (s2.indexOf('ok') === 0) return s2;
          }
          var ch = n.children || [];
          for (var j = 0; j < ch.length; j++) q.push(ch[j]);
        }
        return 'no_handler';
      }
      var items = findAll(r, 'ShopTabItem2', [], true);
      for (var i = 0; i < items.length; i++) {
        var it = items[i];
        var joined = labels(it, false, []).join('').replace(/\s/g, '');
        if (joined.indexOf(tabName) >= 0) return tapUnder(it);
      }
      return 'no_tab';
    }
    function shopFreeGemState() {
      var root = at('Root/ShopRoot/ShopListWindow2');
      if (!root) return { found: false };
      var q = [root], node = null, comp = null;
      while (q.length) {
        var n = q.shift();
        if (!n || !isActive(n)) continue;
        var cs = n._components || [];
        for (var i = 0; i < cs.length; i++) {
          if (compClass(cs[i]) === 'ShopPurchaseItem2') {
            var lid = Number(cs[i]._listId !== undefined ? cs[i]._listId : cs[i].listId);
            if (lid === 200004) { node = n; comp = cs[i]; break; }
          }
        }
        if (node) break;
        var ch = n.children || [];
        for (var j = 0; j < ch.length; j++) q.push(ch[j]);
      }
      if (!node) return { found: false };
      function get(nm) { return findAny(node, nm); }
      var remain = (comp.remainNum !== undefined) ? Number(comp.remainNum) : ((comp._remainNum !== undefined) ? Number(comp._remainNum) : null);
      var max = (comp.maxNum !== undefined) ? Number(comp.maxNum) : ((comp._maxNum !== undefined) ? Number(comp._maxNum) : null);
      var costEl = get('CostCount');
      var costNode = costEl ? findAny(costEl, 'Value') : null;
      var costTxt = costNode ? labels(costNode, false, []).join(' ') : (costEl ? labels(costEl, false, []).join(' ') : '');
      var mm = String(costTxt).match(/(\d+)/); var cost = mm ? Number(mm[1]) : null;
      var g = get('Gold'), dmm = get('DmmPoint'), paid = get('PaidGem'), bal = get('BalanceGem');
      var gray = get('GrayOut'), sold = get('SoldOut'), soldLabel = get('SoldOutLabel');
      var button = findActive(node, 'CommonButton');
      return {
        found: true, listId: 200004, remain: remain, max: max, costText: costTxt, cost: cost,
        gold: !!(g && isActive(g)), dmm: !!(dmm && isActive(dmm)), paid: !!(paid && isActive(paid)), bal: !!(bal && isActive(bal)),
        gray: !!(gray && isActive(gray)), sold: !!(sold && isActive(sold)), soldLabel: !!(soldLabel && isActive(soldLabel)),
        hasButton: !!button, text: text(node)
      };
    }
    async function stepShop() {
      await ensureHome();
      await clickWhenReady('Menu/GlobalFooter/Layout/ShopButton', '底部商店按钮', 6000);
      await waitRoot('ShopRoot', 6000);
      await waitFor(function () { return active('Root/ShopRoot/ShopListWindow2'); }, 6000, '商店列表', 150);
      var st1 = shopSelectTab('金币');
      if (st1.indexOf('ok') !== 0) throw new Error('切换商店页签「金币」失败：' + st1);
      H.log('切换到商店「金币」页签', 'INFO');
      await waitFor(function () {
        var r = at('Root/ShopRoot/ShopListWindow2');
        return !!(r && findActive(r, ' BulkPurchase'));
      }, 5000, '金币商店购买全部按钮', 160);
      var r0 = at('Root/ShopRoot/ShopListWindow2');
      var bulk = r0 ? findActive(r0, ' BulkPurchase') : null;
      var btxt = bulk ? text(bulk) : '';
      var bstate = stateAt('Root/ShopRoot/ShopListWindow2/ShopListLayer/base/ BulkPurchase');
      var bought = false;
      if (bstate.enabled === false || /\|\s*0\s*$/.test(btxt)) {
        H.log('金币商店暂无可买商品（' + btxt + '）', 'INFO');
      } else {
        await clickUnder('Root/ShopRoot/ShopListWindow2', ' BulkPurchase', '金币商店·购买全部商品', 5000);
        await waitPopup('ShopBulkPurchasseComfirmPopup', 6000);
        var pr = at('popupParent/ShopBulkPurchasseComfirmPopup');
        var ptxt = pr ? labels(pr, false, []).join(' ') : '';
        if (ptxt.indexOf('金币') < 0 || ptxt.indexOf('原神石') >= 0 || ptxt.indexOf('有偿') >= 0 || ptxt.indexOf('有償') >= 0) {
          return { status: 'failed', reason: '批量购买弹窗未确认是纯金币消费，已停止：' + ptxt.slice(0, 120) };
        }
        await click('popupParent/ShopBulkPurchasseComfirmPopup/ExecuteButton', '确认使用金币购买', 5000);
        await waitPopup('ReceiveItemListPopup', 9000);
        await click('popupParent/ReceiveItemListPopup/ButtonLayout/DecisionButton', '确认购买结果', 5000);
        await waitPopupGone('ReceiveItemListPopup', 6000);
        bought = true;
        H.log('金币商店已购买全部商品（只扣金币）', 'OK');
        await H.nap(500);
      }
      var st2 = shopSelectTab('特别');
      if (st2.indexOf('ok') !== 0) throw new Error('切换商店页签「特别」失败：' + st2);
      H.log('切换到商店「特别」页签', 'INFO');
      await waitFor(function () {
        var r = at('Root/ShopRoot/ShopListWindow2');
        if (!r) return false;
        var q = [r];
        while (q.length) {
          var n = q.shift();
          if (!n || !isActive(n)) continue;
          var cs = n._components || [];
          for (var i = 0; i < cs.length; i++) if (compClass(cs[i]) === 'ShopPurchaseItem2') return true;
          var ch = n.children || [];
          for (var j = 0; j < ch.length; j++) q.push(ch[j]);
        }
        return false;
      }, 6000, '特别页商品列表', 180);
      var gem = shopFreeGemState();
      var gemClaimed = false;
      if (!gem.found) {
        H.log('特别页未找到 _listId=200004 的免费原神石条目，未点击任何商品', 'WARN');
      } else if (gem.gray || gem.sold || gem.remain === 0) {
        H.log('特别页免费原神石：今日已领取/已售罄，未点击', 'INFO');
      } else {
        var okGuard = gem.cost === 0 && gem.gold === true && !gem.dmm && !gem.paid && !gem.bal && !gem.gray && !gem.sold && !gem.soldLabel
          && (gem.remain === null || Number(gem.remain) > 0) && String(gem.text || '').indexOf('每天更新') >= 0;
        if (!okGuard) {
          return { status: 'failed', reason: '免费原神石校验未通过，为防误买已停止：' + JSON.stringify(gem).slice(0, 240) };
        }
        var root2 = at('Root/ShopRoot/ShopListWindow2');
        var q2 = [root2], node2 = null;
        while (q2.length) {
          var n2 = q2.shift();
          if (!n2 || !isActive(n2)) continue;
          var cs2 = n2._components || [];
          for (var i2 = 0; i2 < cs2.length; i2++) {
            var lid2 = Number(cs2[i2]._listId !== undefined ? cs2[i2]._listId : cs2[i2].listId);
            if (compClass(cs2[i2]) === 'ShopPurchaseItem2' && lid2 === 200004) { node2 = n2; break; }
          }
          if (node2) break;
          var ch2 = n2.children || [];
          for (var j2 = 0; j2 < ch2.length; j2++) q2.push(ch2[j2]);
        }
        if (!node2) return { status: 'failed', reason: '免费原神石条目消失' };
        var btn = findActive(node2, 'CommonButton');
        var st3 = btn ? tapNode(btn) : tapNode(node2);
        if (st3.indexOf('ok') !== 0) return { status: 'failed', reason: '点击免费原神石失败：' + st3 };
        H.log('点击：特别页免费原神石（50）', 'INFO');
        await waitPopup('ReceiveItemListPopup', 9000);
        await click('popupParent/ReceiveItemListPopup/ButtonLayout/DecisionButton', '确认免费原神石', 5000);
        await waitPopupGone('ReceiveItemListPopup', 6000);
        gemClaimed = true;
        H.log('特别页免费原神石已领取（原神石免费×50）', 'OK');
      }
      await ensureHome();
      return { status: 'done', reason: (bought ? '金币商店已购买' : '金币商店无可买/已买') + '；' + (gemClaimed ? '免费原神石已领' : '免费原神石已领过/未领到') };
    }

    // ---------------- 团体战支援 ----------------
    async function stepRaid() {
      await ensureHome();
      if (!hooks.runRaidSupport) return { status: 'blocked', reason: '未接入团体战支援执行器' };
      var rounds = 0;
      try {
        rounds = Number(await hooks.runRaidSupport({ maxPeople: 3, autoDrink: false, manualFilter: true }) || 0);
        H.checkStop();
      } finally {
        try {
          if (popupActive('BpRecoveryPopup')) {
            H.log('检测到恢复 RP 弹窗，关闭（不自动喝药）', 'INFO');
            try { if (hooks.closeBpPopup) hooks.closeBpPopup(); } catch (e) {}
            await H.nap(600);
            if (popupActive('BpRecoveryPopup')) {
              try { await clickTextUnder('popupParent/BpRecoveryPopup', '关闭|取消|返回', '关闭恢复RP弹窗', 2500); } catch (e) {}
            }
            try { await waitPopupGone('BpRecoveryPopup', 4000); } catch (e) { H.log('恢复 RP 弹窗仍在，先回主页再检查', 'WARN'); }
          }
        } catch (e) { H.log('处理恢复 RP 弹窗异常：' + e.message, 'WARN'); }
        try { await ensureHome(); } catch (e) {}
      }
      if (rounds <= 0) return { status: 'blocked', reason: '团体战支援完成 0 场（没有可进入的房间）' };
      return { status: 'done', reason: '团体战支援完成 ' + rounds + ' 场，已打到 RP 不足' };
    }

    // ---------------- 任务 ----------------
    async function stepMission() {
      await ensureHome();
      var btn = 'Root/HomeRoot/HomeWindow/HomeTopLayer/SubButton/MissionButton/Btn_NormalMission';
      var b = at(btn);
      var r = b ? findAny(b, 'Base_RedRhombus') : null;
      if (!b || !r) return { status: 'skipped', reason: '任务按钮无红点，今日奖励已领完' };
      if (!r.active) return { status: 'skipped', reason: '任务按钮无红点，今日奖励已领完' };
      await click(btn, '主页任务入口', 5000);
      await waitRoot('MissionRoot', 6000);
      await waitFor(function () { return active('Root/MissionRoot/MissionWindow'); }, 6000, '任务窗口', 150);
      var allBtn = 'Root/MissionRoot/MissionWindow/MissionLayer/AllReceiveButton';
      var claimed = 0;
      for (var i = 0; i < 4; i++) {
        H.checkStop();
        var st = stateAt(allBtn);
        if (!st.exists || !st.aih) break;
        var node = at(allBtn);
        var g = node ? findAny(node, 'Cover_Grayout') : null;
        if (st.enabled === false || (g && isActive(g))) break;
        await click(allBtn, '领取全部', 4000);
        try { await waitPopup('ReceiveItemListPopup', 6000); }
        catch (e) { H.log('点领取全部后没有出现奖励弹窗，停止继续点击', 'WARN'); break; }
        await click('popupParent/ReceiveItemListPopup/ButtonLayout/DecisionButton', '确认任务奖励', 5000);
        await waitPopupGone('ReceiveItemListPopup', 6000);
        claimed++;
        H.log('第 ' + claimed + ' 次领取全部完成', 'OK');
        await H.nap(700);
      }
      var st2 = stateAt(allBtn);
      if (st2.exists && st2.enabled !== false) H.log('领取全部按钮仍可用，可能还有奖励未清', 'WARN');
      else H.log('领取全部按钮已置灰', 'INFO');
      await ensureHome();
      if (claimed <= 0) return { status: 'blocked', reason: '任务页没有可领取奖励' };
      return { status: 'done', reason: '已领取全部任务奖励（' + claimed + ' 次，含 50 原神石）' };
    }

    var STEP_FUNCS = {
      expedition: stepExpedition, guild: stepGuild, vip: stepVip, quiz: stepQuiz,
      ortoh: stepOrtoh, practice: stepPractice, shop: stepShop, raid: stepRaid, mission: stepMission
    };

    async function run(cfg) {
      cfg = cfg || {};
      var steps = cfg.steps && typeof cfg.steps === 'object' ? cfg.steps : {};
      var enabled = [];
      for (var i = 0; i < STEP_DEFS.length; i++) if (steps[STEP_DEFS[i].id] !== false) enabled.push(STEP_DEFS[i]);
      if (!enabled.length) {
        H.log('自动日常：没有任何开启的环节，已取消', 'WARN');
        return { ok: false, reason: '没有开启任何环节' };
      }
      var counts = { done: 0, skipped: 0, blocked: 0, failed: 0 };
      var lines = [];
      try {
        H.log('自动日常开始：先确认回到主页（已开启 ' + enabled.length + ' 项）', 'INFO');
        await ensureHome();
        H.log('已确认在主页，开始按开启项执行', 'OK');
        for (var s = 0; s < enabled.length; s++) {
          H.checkStop();
          var def = enabled[s];
          H.log('—— [' + (s + 1) + '/' + enabled.length + '] ' + def.title + ' ——', 'INFO');
          var res = null;
          try {
            res = await STEP_FUNCS[def.id]();
          } catch (e) {
            if (String(e && e.message || e) === '__STOP__') throw e;
            res = { status: 'failed', reason: '执行异常：' + (e && e.message ? e.message : String(e)) };
          }
          if (!res) res = { status: 'failed', reason: '没有返回结果' };
          counts[res.status] = (counts[res.status] || 0) + 1;
          var icon = res.status === 'done' ? 'OK' : (res.status === 'skipped' ? 'INFO' : 'WARN');
          H.log('[' + def.title + '] ' + (res.reason || res.status), icon);
          lines.push(def.title + '：' + (res.status === 'done' ? '完成' : res.status === 'skipped' ? '跳过' : res.status === 'blocked' ? '受阻' : '失败') + '（' + (res.reason || '') + '）');
          if (res.status === 'failed' || res.status === 'blocked') {
            try { await ensureHome(); } catch (e) { H.log('继续下一项前回主页失败：' + e.message, 'WARN'); }
          }
        }
        var summary = '自动日常结束：完成 ' + counts.done + ' 项，跳过 ' + counts.skipped + ' 项'
          + (counts.blocked ? '，受阻 ' + counts.blocked + ' 项' : '')
          + (counts.failed ? '，失败 ' + counts.failed + ' 项' : '');
        H.log(summary, (counts.failed || counts.blocked) ? 'WARN' : 'OK');
        if (hooks.onSummary) { try { hooks.onSummary(counts, lines); } catch (e) {} }
        return { ok: !(counts.failed || counts.blocked), counts: counts, lines: lines };
      } catch (e) {
        if (String(e && e.message || e) === '__STOP__') {
          H.log('自动日常：已停止', 'STOP');
        } else {
          H.log('自动日常异常：' + (e && e.message ? e.message : String(e)), 'ERR');
        }
        return { ok: false, reason: String(e && e.message || e), counts: counts, lines: lines };
      }
    }

    return { run: run, ensureHome: ensureHome };
  }

  window.__hlfDailyAuto = {
    steps: STEP_DEFS,
    create: makeRunner,
    run: function (cfg, hooks) { return makeRunner(hooks).run(cfg); }
  };
})();
