/* 无限池自动抽 BOX（安卓端页面内节点版）
 * 与 PC 版 app/box_gacha.py 对齐：只读取界面节点并调用游戏按钮自己的点击回调；
 * 沿用当前选定目标与多箱设置，抽到按钮不可用或抽签器不足为止。
 */
(function () {
  'use strict';
  if (window.__hlfAutoBox) return;
  var D = window.__hlfDaily;
  if (!D) return;

  function cls(c) { try { return cc.js.getClassName(c) || ''; } catch (e) { return ''; } }
  function scene() { try { return cc.director.getScene(); } catch (e) { return null; } }
  function active(n) { return !!(n && n.activeInHierarchy); }

  function snap() {
    try {
      var s = scene();
      if (!s) return { error: 'no_scene' };
      var win = null, res = null, conf = null, cfg = null, top = null, summon = null, raid = null;
      var errP = null, infoP = null, resumeP = null;
      (function w(n) {
        if (!n) return;
        var nm = n.name;
        if (nm === 'EventBoxGachaWindow' && active(n)) win = n;
        if (nm === 'EventBoxGachaResult' && active(n)) res = n;
        if (nm === 'EventBoxGachaConfigPopup' && active(n)) cfg = n;
        if (nm === 'EventBoxGachaConfirmPopup' && active(n)) conf = n;
        if (nm === 'EventTopWindow' && active(n)) top = n;
        if (nm === 'EventRaidEventSummonWindow' && active(n)) summon = n;
        if (nm === 'RaidAppearWindow' && active(n)) raid = n;
        if (nm === 'ErrorPopup' && active(n)) errP = n;
        if (nm === 'InformationPopup' && active(n)) infoP = n;
        if (nm === 'BattleResumePopup' && active(n)) resumeP = n;
        var ch = n.children || [];
        for (var i = 0; i < ch.length; i++) w(ch[i]);
      })(s);
      var out = {
        boxWindow: !!win, resultActive: !!res, confirmPopup: !!conf, configPopup: !!cfg,
        eventTop: !!top, summon: !!summon, raidList: !!raid,
        errorPopup: !!errP, infoPopup: !!infoP, resumePopup: !!resumeP
      };
      if (infoP) out.infoPopupText = D.text(infoP).trim().slice(0, 400);
      if (top) {
        var boxNode = null;
        (function w2(n) {
          if (!n || boxNode) return;
          if (n.name === 'boxGacha' && active(n)) boxNode = n;
          var ch = n.children || [];
          for (var i = 0; i < ch.length; i++) w2(ch[i]);
        })(top);
        out.boxEntry = !!boxNode;
      }
      if (win) {
        try {
          var wc = win.getComponent('EventBoxGachaWindow');
          var vm = wc._viewModel;
          var sess = vm.session;
          out.sess = {
            currentBoxNo: sess.currentBoxNo, resetCount: sess.resetCount, isSaveTarget: sess.isSaveTarget,
            multiBoxCount: sess.multiBoxCount, resetType: sess.resetType
          };
          try { out.cost = vm.getCostItem().userData.getCount(); } catch (e) { out.cost = null; }
          try { out.boxRemain = vm.getBoxRemainCount(); } catch (e) { out.boxRemain = null; }
          try { out.multiPlay = vm.getMultiBoxPlayCount(); } catch (e) { out.multiPlay = null; }
          var items = [];
          (function w3(n) {
            if (!n || !active(n)) return;
            if (n.name === 'EventBoxGachaLineupItem') {
              var nm = '', flag = false, ltype = null;
              try {
                var lc = n.getComponent('EventBoxGachaLineupItem');
                nm = String(lc.nameLabel._string || '');
                flag = !!(lc.resetTargetNodes && lc.resetTargetNodes[0] && active(lc.resetTargetNodes[0]));
                if (lc.lineupType !== undefined) ltype = lc.lineupType;
              } catch (e) {}
              var itemId = null, count = null, itemType = null;
              try {
                var ic = n.getComponentInChildren('ItemIcon');
                var d = ic._model._data.userData._data;
                itemId = d.itemId; count = d.count;
                try { itemType = ic._model.mainMaster.getItemType(); } catch (e) {}
              } catch (e) {}
              items.push({ name: nm, itemId: itemId, itemType: itemType, count: count, targetBadgeActive: flag, lineupType: ltype });
            }
            var ch = n.children || [];
            for (var i = 0; i < ch.length; i++) w3(ch[i]);
          })(win);
          out.items = items;
          var target = null;
          for (var ti = 0; ti < items.length; ti++) if (items[ti].targetBadgeActive) { target = items[ti]; break; }
          if (!target) for (var li = 0; li < items.length; li++) if (items[li].lineupType === 1) { target = items[li]; break; }
          if (!target && items.length) target = items[0];
          if (target) {
            out.target = target; out.targetName = target.name; out.targetId = target.itemId;
            out.targetType = target.itemType; out.targetCount = target.count; out.targetReset = target.targetReset;
          } else {
            out.target = null; out.targetName = ''; out.targetId = null; out.targetType = null; out.targetCount = null;
          }
          var btns = [];
          (function w4(n) {
            if (!n || !active(n)) return;
            if (n.name === 'EventGachaMultiButton') {
              var c = n.getComponent('EventBoxGachaButton');
              if (c) btns.push({
                enable: c._enable, interact: c._N$interactable,
                play: c.playCountLabel && c.playCountLabel._string,
                cost: c.costCountLabel && c.costCountLabel._string,
                multi: c.multiPlayCountLabel && c.multiPlayCountLabel._string
              });
            }
            var ch = n.children || [];
            for (var i = 0; i < ch.length; i++) w4(ch[i]);
          })(win);
          var readyBtn = null;
          for (var bi = 0; bi < btns.length; bi++) if (btns[bi].enable && btns[bi].interact) { readyBtn = btns[bi]; break; }
          out.multiBtn = readyBtn || btns[0] || null;
        } catch (e) { out.winError = String(e && e.stack || e); }
      }
      if (res) {
        var rbtn = null;
        (function w5(n) {
          if (!n || rbtn) return;
          if (n.name === 'BoxGachaTopButton' && active(n)) {
            var c = n.getComponent('CommonButton');
            if (c) rbtn = { enable: c._enable, interact: c._N$interactable };
          }
          var ch = n.children || [];
          for (var i = 0; i < ch.length; i++) w5(ch[i]);
        })(res);
        out.resultTopBtn = rbtn;
        try {
          var rewards = [];
          (function w6(n) {
            if (!n) return;
            var comp = null;
            try { comp = n.getComponent('BattleRewardIcon'); } catch (e) {}
            if (comp) {
              var iid = null, itype = null, cnt = null;
              try {
                var ic = comp._icon;
                if (ic) {
                  var m = ic.getModel && ic.getModel();
                  if (m) {
                    if (typeof m.getItemId === 'function') iid = m.getItemId();
                    if (iid === null && m._data && m._data.userData && m._data.userData._data) iid = m._data.userData._data.itemId;
                    if (m.mainMaster && typeof m.mainMaster.getItemType === 'function') itype = m.mainMaster.getItemType();
                    if (itype === null && m._data && m._data.userData && m._data.userData._data) itype = m._data.userData._data.itemType;
                  }
                  var lb = typeof ic.getLabel === 'function' ? ic.getLabel() : null;
                  if (lb && lb.string !== undefined && lb.string !== null && lb.string !== '') cnt = lb.string;
                }
              } catch (e) {}
              rewards.push({ itemId: iid, itemType: itype, count: cnt });
            }
            var ch = n.children || [];
            for (var i = 0; i < ch.length; i++) w6(ch[i]);
          })(res);
          out.rewardItems = rewards;
        } catch (e) { out.rewardError = String(e && e.message || e); }
      }
      if (cfg) {
        var tg = [];
        (function w7(n) {
          if (!n || !active(n)) return;
          var cs = n._components || [];
          for (var i = 0; i < cs.length; i++) {
            if (cls(cs[i]) === 'ToggleButton') tg.push({ name: String(n.name || ''), on: !!cs[i]._isOnToggle });
          }
          var ch = n.children || [];
          for (var j = 0; j < ch.length; j++) w7(ch[j]);
        })(cfg);
        out.configToggles = tg;
      }
      return out;
    } catch (e) { return { error: String(e && e.stack || e) }; }
  }

  function findRootByName(name) {
    var s = scene();
    var found = null;
    (function w(n) {
      if (!n || found) return;
      if (n.name === name && active(n)) { found = n; return; }
      var ch = n.children || [];
      for (var i = 0; i < ch.length; i++) w(ch[i]);
    })(s);
    return found;
  }
  function invokeUnder(root, nodeName, compName) {
    if (!root) return 'no_root';
    var n = D.findActive(root, nodeName);
    if (!n) return 'no_node';
    var c = n.getComponent(compName || 'CommonButton');
    if (!c) return 'no_cb';
    if (c._N$interactable === false || c.interactable === false || c.enabled === false) return 'disabled';
    try {
      if (typeof c.getTapEventFunc === 'function') {
        var f = c.getTapEventFunc();
        if (typeof f === 'function') { f(); return 'ok'; }
      }
    } catch (e) {}
    try {
      if (typeof c._tapEventFunc === 'function') { c._tapEventFunc(); return 'ok2'; }
      if (typeof c._onClick === 'function') { c._onClick(); return 'ok3'; }
      if (typeof c.onClick === 'function') { c.onClick(); return 'ok4'; }
    } catch (e) {}
    return 'no_handler';
  }
  function clickEventBox() {
    var top = findRootByName('EventTopWindow');
    var r = top || scene();
    var n = r ? D.findActive(r, 'boxGacha') : null;
    if (!n) return 'no_node';
    var cb = n.getComponent('CommonButton');
    if (cb && (cb._N$interactable === false || cb.interactable === false)) return 'disabled';
    if (cb && typeof cb.getTapEventFunc === 'function') { var f = cb.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } }
    if (cb && typeof cb._tapEventFunc === 'function') { cb._tapEventFunc(); return 'ok2'; }
    if (cb && typeof cb._onClick === 'function') { cb._onClick(); return 'ok3'; }
    return 'no_handler';
  }
  function clickConfigOk() { return invokeUnder(findRootByName('EventBoxGachaConfigPopup'), 'InputButton', 'CommonButton'); }
  function clickConvenient() {
    var n = findRootByName('ConvenientButton');
    if (!n) return 'no_node';
    var cb = n.getComponent('CommonButton');
    if (!cb) return 'no_cb';
    if (cb._N$interactable === false || cb.interactable === false) return 'disabled';
    if (typeof cb.getTapEventFunc === 'function') { var f = cb.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } }
    if (typeof cb._tapEventFunc === 'function') { cb._tapEventFunc(); return 'ok2'; }
    if (typeof cb._onClick === 'function') { cb._onClick(); return 'ok3'; }
    return 'no_handler';
  }
  function clickMemoryOn() {
    var pop = findRootByName('EventBoxGachaConfigPopup');
    if (!pop) return 'no_popup';
    var n = D.findActive(pop, 'Memory_on') || D.findActive(pop, 'Memory_off');
    if (!n) return 'no_Memory';
    var names = ['ToggleButton', 'CommonButton'];
    for (var i = 0; i < names.length; i++) {
      var c = n.getComponent(names[i]);
      if (!c) continue;
      if (c._N$interactable === false || c.interactable === false) return 'disabled';
      try {
        if (typeof c.getTapEventFunc === 'function') { var f = c.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok:' + names[i]; } }
      } catch (e) {}
      try {
        if (typeof c._tapEventFunc === 'function') { c._tapEventFunc(); return 'ok2:' + names[i]; }
        if (typeof c._onClick === 'function') { c._onClick(); return 'ok3:' + names[i]; }
      } catch (e) {}
    }
    return 'no_handler';
  }
  function clickMulti() {
    var win = findRootByName('EventBoxGachaWindow');
    if (!win) return 'no_win';
    var nodes = [];
    (function w(n) {
      if (!n || !active(n)) return;
      if (n.name === 'EventGachaMultiButton') nodes.push(n);
      var ch = n.children || [];
      for (var i = 0; i < ch.length; i++) w(ch[i]);
    })(win);
    if (!nodes.length) return 'no_btn';
    var pick = null;
    for (var i = 0; i < nodes.length; i++) {
      var c = nodes[i].getComponent('EventBoxGachaButton');
      if (c && c._enable !== false && c._N$interactable !== false) { pick = nodes[i]; break; }
    }
    if (!pick) pick = nodes[0];
    var cc2 = pick.getComponent('EventBoxGachaButton');
    if (!cc2) return 'no_comp';
    if (cc2._enable === false || cc2._N$interactable === false) return 'disabled';
    try {
      if (typeof cc2.getTapEventFunc === 'function') { var f = cc2.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } }
    } catch (e) {}
    try {
      if (typeof cc2._tapEventFunc === 'function') { cc2._tapEventFunc(); return 'ok2'; }
      if (typeof cc2._onClick === 'function') { cc2._onClick(); return 'ok3'; }
    } catch (e) {}
    return 'no_handler';
  }
  function clickConfirmOk() { return invokeUnder(findRootByName('EventBoxGachaConfirmPopup'), 'GachaOkButton', 'CommonButton'); }
  function clickResultTop() { return invokeUnder(findRootByName('EventBoxGachaResult'), 'BoxGachaTopButton', 'CommonButton'); }
  function clickSummonEventTop() { return invokeUnder(findRootByName('EventRaidEventSummonWindow'), 'EventQuestTopButton', 'CommonButton'); }
  function clickBoxEventTop() { return invokeUnder(findRootByName('EventBoxGachaWindow'), 'EventQuestTopButton', 'CommonButton'); }
  function okStatus(r) { return r === 'ok' || r === 'ok2' || r === 'ok3' || r === 'ok4' || r === 'ok:ToggleButton' || r === 'ok:CommonButton' || r === 'ok2:ToggleButton' || r === 'ok2:CommonButton'; }
  function multiReady(btn) { return !!(btn && btn.enable !== false && btn.interact !== false); }

  function create(hooks) {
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
    function checkPopupState(st) {
      if (st.resumePopup) throw new Error('检测到「重启战斗确认」弹窗，请先手动处理后再试');
      if (st.errorPopup) throw new Error('检测到游戏错误弹窗，请先手动处理后再试');
      if (st.infoPopup) {
        var txt = String(st.infoPopupText || '');
        if (/资料不一致|資料不一致|认证|認證|登入|登录|ログイン|标题画面|標題畫面|通信|连线|連線|网络|網路/.test(txt)) {
          throw new Error('检测到掉线/通信提示弹窗：' + txt.slice(0, 60));
        }
      }
    }
    async function waitSnap(pred, timeout, desc) {
      var deadline = Date.now() + (timeout || 8000);
      var last = null;
      while (Date.now() < deadline) {
        H.checkStop();
        last = snap();
        if (last && !last.error) {
          checkPopupState(last);
          if (pred(last)) return last;
        }
        await H.nap(200);
      }
      return last;
    }
    async function closeResultOverlay() {
      for (var i = 0; i < 4; i++) {
        H.checkStop();
        var st = snap();
        if (!st.resultActive) return true;
        var rb = st.resultTopBtn || {};
        if (rb.interact === false || rb.enable === false) { await H.nap(250); continue; }
        var r = clickResultTop();
        if (!okStatus(r)) { await H.nap(350); continue; }
        var after = await waitSnap(function (s) { return !s.resultActive; }, 5000, '结果层关闭');
        if (after && !after.resultActive) return true;
      }
      return false;
    }
    function resultTargetGained(rst, targetId, targetType) {
      var items = rst && rst.rewardItems;
      if (!items || !items.length || targetId === null || targetId === undefined) return null;
      var wantId = String(targetId);
      var wantType = targetType === null || targetType === undefined ? null : String(targetType);
      var total = 0, sawValid = 0;
      for (var i = 0; i < items.length; i++) {
        var it = items[i];
        if (!it || it.itemId === null || it.itemId === undefined) continue;
        var cnt = parseInt(String(it.count == null ? '' : it.count).replace(/,/g, '').trim(), 10);
        if (!isFinite(cnt)) continue;
        sawValid++;
        if (String(it.itemId) !== wantId) continue;
        if (wantType !== null && it.itemType !== null && it.itemType !== undefined && String(it.itemType) !== wantType) continue;
        if (cnt > 0) total += cnt;
      }
      return sawValid > 0 ? total : null;
    }

    async function ensureBoxWindow() {
      var deadline = Date.now() + 120000;
      var lastNote = '';
      while (Date.now() < deadline) {
        H.checkStop();
        var st = snap();
        if (st && st.error) throw new Error('读取抽签页失败：' + st.error);
        checkPopupState(st);
        if (st.boxWindow) return st;
        if (st.resultActive) { await closeResultOverlay(); continue; }
        if (st.configPopup) {
          var r0 = clickConfigOk();
          await waitSnap(function (s) { return !s.configPopup; }, 3000, '便捷设定关闭');
          if (!okStatus(r0)) lastNote = '关闭便捷设定失败：' + r0;
          continue;
        }
        if (st.confirmPopup) throw new Error('当前停在抽取确认弹窗，为避免误点已停止，请手动关闭后重试');
        if (st.eventTop) {
          if (!st.boxEntry) throw new Error('活动 TOP 没有 BOX 入口');
          var r1 = clickEventBox();
          await waitSnap(function (s) { return s.boxWindow || s.eventTop; }, 5000, 'BOX 入口');
          if (!okStatus(r1)) lastNote = '活动 TOP 点 BOX 入口失败：' + r1;
          await H.nap(200);
          continue;
        }
        if (st.summon) {
          var r2 = clickSummonEventTop();
          await waitSnap(function (s) { return s.eventTop || s.boxWindow || s.summon; }, 6000, '活动 TOP');
          if (!okStatus(r2)) lastNote = '召唤页点活动 TOP 失败：' + r2;
          await H.nap(200);
          continue;
        }
        if (st.raidList) {
          var r3 = 'err';
          try { r3 = hooks.tapSummonEntry ? hooks.tapSummonEntry() : 'no_hook'; } catch (e) { r3 = 'E:' + e.message; }
          if (r3 === 'no_item') { await H.nap(300); continue; }
          await waitSnap(function (s) { return s.summon || s.eventTop || s.boxWindow; }, 6000, '团体战召唤窗口');
          if (r3 !== 'ok') lastNote = '救援列表点团体战召唤入口：' + r3;
          await H.nap(250);
          continue;
        }
        // 主页或其它页面：交给编排器现成的归位逻辑回团体战救援列表
        if (hooks.goRaidList) {
          H.log('自动抽 Box：当前不在抽签路线，先归位到团体战救援列表', 'INFO');
          var ok = false;
          try { ok = await hooks.goRaidList(); } catch (e) { lastNote = '归位失败：' + e.message; }
          if (ok) continue;
        }
        await H.nap(450);
      }
      throw new Error('找不到无限池抽签页（' + (lastNote || '超时') + '）');
    }

    async function ensureBoxConfig() {
      var st = snap();
      var sess = st.sess || {};
      var mb = Number(sess.multiBoxCount || 0);
      if (sess.isSaveTarget === 1 && mb > 1 && st.multiBtn) {
        H.log('已处于选定目标 + 多箱设置（多箱数量 ' + mb + '），跳过便捷设置', 'INFO');
        return st;
      }
      for (var attempt = 1; attempt <= 3; attempt++) {
        H.checkStop();
        st = snap();
        if (!st.configPopup) {
          var r = clickConvenient();
          if (!okStatus(r)) {
            H.log('打开便捷设定失败（' + r + '），重试 ' + attempt + '/3', 'WARN');
            await H.nap(600);
            continue;
          }
          st = await waitSnap(function (s) { return s.configPopup; }, 5000, '便捷设定弹窗') || snap();
          if (!st.configPopup) {
            H.log('便捷设定弹窗未出现，重试 ' + attempt + '/3', 'WARN');
            await H.nap(500);
            continue;
          }
        }
        var toggles = st.configToggles || [];
        var memOn = null, memOff = null;
        for (var i = 0; i < toggles.length; i++) {
          if (toggles[i].name === 'Memory_on') memOn = toggles[i];
          else if (toggles[i].name === 'Memory_off') memOff = toggles[i];
        }
        if ((memOn && !memOn.on) || (!memOn && memOff && !memOff.on) || (!memOn && !memOff)) {
          var rm = clickMemoryOn();
          H.log('点便捷设定「选定目标」：' + rm, 'INFO');
          await H.nap(450);
          st = snap();
        }
        var rk = clickConfigOk();
        if (!okStatus(rk)) {
          H.log('点便捷设定确认失败（' + rk + '），重试 ' + attempt + '/3', 'WARN');
          await H.nap(600);
          continue;
        }
        await waitSnap(function (s) { return !s.configPopup && s.boxWindow; }, 5000, '便捷设定确认生效');
        await H.nap(400);
        st = snap();
        sess = st.sess || {};
        var mb2 = Number(sess.multiBoxCount || 0);
        if (sess.isSaveTarget === 1 && mb2 > 1 && st.multiBtn) {
          H.log('便捷设定完成：选定目标已保存，多箱设置已生效（多箱数量 ' + mb2 + '）', 'OK');
          return st;
        }
        H.log('便捷设定确认后状态仍未就绪（isSaveTarget=' + sess.isSaveTarget + '，multiBoxCount=' + sess.multiBoxCount + '），重试 ' + attempt + '/3', 'WARN');
        await H.nap(400);
      }
      H.log('便捷设定未完全确认，将按当前 Box 设置尝试继续', 'WARN');
      return snap();
    }

    async function run(cfg) {
      cfg = cfg || {};
      try {
        H.log('启动自动抽 Box（读界面 + 模拟点击，不改游戏数据）', 'INFO');
        var st0 = await ensureBoxWindow();
        st0 = await ensureBoxConfig();
        var record = {
          tickets_used: 0, boxes_drawn: 0, target_gained: 0,
          target_name: st0.targetName || '', target_id: st0.targetId, target_type: st0.targetType,
          tickets_start: st0.cost, target_start: st0.targetCount
        };
        H.log('当前选定道具：' + (record.target_name || '未识别') + '（库存 ' + record.target_start + '）；当前抽签器：'
          + record.tickets_start + '；当前 BOX 剩余：' + st0.boxRemain, 'INFO');
        var batch = 0, bad = 0;
        while (true) {
          H.checkStop();
          var st = snap();
          if (st.error) throw new Error('读取抽签页失败：' + st.error);
          checkPopupState(st);
          if (st.resultActive) {
            if (!(await closeResultOverlay())) {
              bad++;
              if (bad >= 4) throw new Error('结果层一直关不掉，已停止');
              continue;
            }
            bad = 0;
            continue;
          }
          if (st.confirmPopup) {
            var rc = clickConfirmOk();
            if (!okStatus(rc)) {
              bad++;
              if (bad >= 4) throw new Error('确认弹窗无法关闭（' + rc + '）');
              await H.nap(600);
              continue;
            }
            await waitSnap(function (s) { return s.resultActive || s.confirmPopup || s.boxWindow; }, 20000, '确认后结果');
            continue;
          }
          if (st.configPopup) throw new Error('抽取前意外出现便捷设定弹窗，已停止');
          if (!st.boxWindow) throw new Error('当前不在抽签页');
          var btn = st.multiBtn;
          if (btn === null || btn === undefined) {
            st = await waitSnap(function (s) { return s.multiBtn !== null && s.multiBtn !== undefined; }, 4000, '多箱按钮出现') || st;
            btn = st.multiBtn;
          }
          var cost = st.cost, boxRemain = st.boxRemain;
          if (!multiReady(btn)) {
            var deadline = Date.now() + 8000;
            while (Date.now() < deadline) {
              H.checkStop();
              await H.nap(350);
              st = snap();
              if (st.resultActive) { await closeResultOverlay(); continue; }
              if (st.confirmPopup) break;
              btn = st.multiBtn; cost = st.cost; boxRemain = st.boxRemain;
              if (multiReady(btn)) break;
            }
          }
          if (!multiReady(btn)) {
            var bb = btn || {};
            H.log('多箱抽取按钮不可用，自动抽 Box 抽取阶段结束（抽签器 ' + (cost != null ? cost : '?') + '，BOX 剩余 '
              + (boxRemain != null ? boxRemain : '?') + '，按钮 enable=' + bb.enable + ' interact=' + bb.interact + '）', 'OK');
            break;
          }
          var needTickets = null;
          try {
            var digits = String((btn || {}).cost || '').replace(/[^0-9]/g, '');
            if (digits) needTickets = parseInt(digits, 10);
          } catch (e) { needTickets = null; }
          if (needTickets && cost !== null && cost !== undefined && cost < needTickets) {
            H.log('剩余抽签器 ' + cost + ' 不足一次多箱抽取（需要 ' + needTickets + '），抽取阶段结束', 'OK');
            break;
          }
          if (needTickets === null && cost !== null && cost !== undefined && boxRemain === 550 && cost < 550) {
            H.log('剩余抽签器 ' + cost + ' 不足一整箱（550），保留余票，抽取阶段结束', 'OK');
            break;
          }
          var rmul = clickMulti();
          if (!okStatus(rmul)) {
            bad++;
            H.log('点击多箱抽取失败：' + rmul + '（' + bad + '/4）', 'WARN');
            if (bad >= 4) throw new Error('多箱抽取按钮点击失败（' + rmul + '）');
            await H.nap(500);
            continue;
          }
          var cst = await waitSnap(function (s) { return !!s.confirmPopup; }, 8000, '抽取确认弹窗');
          if (!cst || !cst.confirmPopup) {
            bad++;
            H.log('等待抽取确认弹窗超时（' + bad + '/4）', 'WARN');
            await H.nap(500);
            continue;
          }
          var beforeCost = cst.cost;
          var beforeReset = (cst.sess || {}).resetCount;
          var beforeTarget = cst.targetCount;
          if (!record.target_name) {
            record.target_name = cst.targetName || '指定道具';
            record.target_id = cst.targetId;
            record.target_type = cst.targetType;
          }
          H.checkStop();
          var rcf = clickConfirmOk();
          if (!okStatus(rcf)) {
            bad++;
            H.log('点击抽取确认失败：' + rcf + '（' + bad + '/4）', 'WARN');
            await H.nap(600);
            continue;
          }
          var rst = await waitSnap(function (s) { return !!s.resultActive; }, 25000, '抽签结果层');
          if (!rst || !rst.resultActive) {
            bad++;
            H.log('等待抽签结果层超时（' + bad + '/4）', 'WARN');
            await H.nap(500);
            continue;
          }
          rst = await waitSnap(function (s) { return !!s.resultActive && !!(s.resultTopBtn || {}).interact; }, 10000, '结果层按钮') || rst;
          var sess = rst.sess || {};
          var afterCost = rst.cost;
          var afterReset = sess.resetCount;
          var afterTarget = rst.targetCount;
          var used = (beforeCost != null && afterCost != null) ? (beforeCost - afterCost) : 0;
          var boxes = (beforeReset != null && afterReset != null) ? (afterReset - beforeReset) : 0;
          var gotResult = resultTargetGained(rst, record.target_id || cst.targetId, record.target_type || cst.targetType);
          var got = gotResult !== null ? gotResult : ((beforeTarget != null && afterTarget != null) ? Math.max(0, afterTarget - beforeTarget) : 0);
          if (used < 0) used = 0;
          if (boxes < 0) boxes = 0;
          record.tickets_used += used;
          record.boxes_drawn += boxes;
          record.target_gained += got;
          batch++;
          bad = 0;
          H.log('第 ' + batch + ' 批：抽签器 -' + used + '，BOX +' + boxes + '，指定道具「' + (record.target_name || '指定道具') + '」+' + got
            + '（剩余抽签器 ' + (afterCost != null ? afterCost : '?') + '）', 'OK');
          if (hooks.progress) { try { hooks.progress(record, afterCost, afterReset); } catch (e) {} }
          H.checkStop();
          if (!(await closeResultOverlay())) H.log('结果层关闭失败，下一轮继续尝试关闭', 'WARN');
          else await waitSnap(function (s) { return s.boxWindow && s.multiBtn !== null && s.multiBtn !== undefined; }, 5000, '抽签页就绪');
          await H.nap(250);
        }
        H.log('自动抽 Box 完成：共 ' + batch + ' 批，抽签器 -' + record.tickets_used + '，BOX +' + record.boxes_drawn
          + '，指定道具「' + (record.target_name || '指定道具') + '」+' + record.target_gained, 'OK');
        if (hooks.onDone) { try { hooks.onDone(record); } catch (e) {} }
        return { ok: true, record: record };
      } catch (e) {
        var msg = String(e && e.message || e);
        if (msg === '__STOP__') {
          H.log('自动抽 Box：已停止', 'STOP');
        } else {
          H.log('自动抽 Box 异常：' + msg, 'ERR');
        }
        return { ok: false, reason: msg };
      }
    }
    return { run: run };
  }

  window.__hlfAutoBox = {
    create: create,
    run: function (cfg, hooks) { return create(hooks).run(cfg); }
  };
})();
