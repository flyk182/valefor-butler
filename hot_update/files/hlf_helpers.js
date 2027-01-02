
(function(){
  if (window.__hlfUI && window.__hlfUI.v === 59 && typeof window.__hlfUI.setRaidFilter === 'function' && typeof window.__hlfUI.questProbe === 'function' && typeof window.__hlfUI.questNormalProbe === 'function') return 'already';
  const sleep = ms => new Promise(r => setTimeout(r, ms));
  function scene() {
    try { return (typeof cc !== 'undefined' && cc.director && cc.director.getScene()) || null; }
    catch (e) { return null; }
  }
  function walk(root, fn) {
    if (!root) return null;
    const q = [root];
    while (q.length) {
      const n = q.shift();
      if (!n) continue;
      try { if (fn(n)) return n; } catch (e) {}
      if (n.children) for (const c of n.children) q.push(c);
    }
    return null;
  }
  function findActive(name) {
    const s = scene();
    if (!s) return null;
    return walk(s, n => n.name === name && n.activeInHierarchy);
  }
  function findChildPath(root, path) {
    let n = root;
    for (const p of String(path).split('/')) {
      if (!p) continue;
      if (!n || !n.children) return null;
      n = n.children.find(c => c.name === p);
    }
    return n || null;
  }
  function compOf(n, cls) {
    if (!n || !n._components) return null;
    try { return n._components.find(c => cc.js.getClassName(c) === cls) || null; }
    catch (e) { return null; }
  }
  function labelOf(n) {
    try { const l = n.getComponent && n.getComponent(cc.Label); return l ? String(l.string || '') : ''; }
    catch (e) { return ''; }
  }
  function collectLabels(root, activeOnly) {
    const out = [];
    walk(root, n => {
      if (activeOnly && !n.activeInHierarchy) return false;
      const t = labelOf(n);
      if (t) out.push(t);
      return false;
    });
    return out;
  }
  function isRewardWarnText(t) {
    const s = String(t || '').replace(/\s+/g, ' ');
    return /(团体战奖励条件|團體戰獎勵條件|レイド.{0,8}報酬.{0,8}条件|Raid Reward Condition)/i.test(s) ||
           /(贡献点数.{0,8}未(达标|達標)|貢獻點數.{0,8}未(達標|达標)|貢献ポイント.{0,8}未達)/i.test(s) ||
           /(将不会有奖励|不會有獎勵|報酬.{0,12}(?:なし|得られ|獲得でき)|no reward)/i.test(s);
  }
  function isQuestLimitText(t) {
    // 次数不足 / 召唤镜或召唤素材不足导致无法再战：都属于资源耗尽，交给上层转 0 消耗 EXTRA。
    const s = String(t || '').replace(/\s+/g, '');
    return /挑战次数不足|挑戰次數不足|挑戦回数.{0,12}不足/.test(s) ||
           /(?:召唤镜|召喚鏡|召唤鏡)[^。！？]{0,24}不足/.test(s) ||
           /不足[^。！？]{0,18}[，,]?(?:无法|無法)(?:再战|再戰|再次战斗|再次戰鬥)/.test(s) ||
           /不足[^。！？]{0,18}再戦(?:でき|はでき)|再戦.{0,8}(?:できません|不可)/.test(s);
  }
  function infoPopupKind(pop) {
    let txt = '';
    try { txt = collectLabels(pop, true).join(' '); } catch (e) {}
    if (isRewardWarnText(txt)) return 'reward_warn';
    if (/战斗已结束|戰鬥已結束|戦闘.*終了|終了/.test(txt)) return 'ended';
    return 'info';
  }
  function tapCommon(n) {
    const cb = compOf(n, 'CommonButton');
    if (!cb) return false;
    try {
      const f = cb.getTapEventFunc();
      if (typeof f === 'function') { f(); return true; }
    } catch (e) {}
    return false;
  }
  function tapAny(n) {
    const cb = compOf(n, 'CommonButton');
    if (cb) {
      if (cb._N$interactable === false) return 'disabled';
      try { const f = cb.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } } catch (e) {}
      try { if (typeof cb._tapEventFunc === 'function') { cb._tapEventFunc(); return 'ok'; } } catch (e) {}
    }
    const ltb = compOf(n, 'LongTapIntervalButton');
    if (ltb) {
      try { const f = ltb.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } } catch (e) {}
      try { if (typeof ltb._tapEventFunc === 'function') { ltb._tapEventFunc(); return 'ok'; } } catch (e) {}
    }
    // 日服首页左下角团体战入口：FunctionLockButton（不是 CommonButton）
    const flb = compOf(n, 'FunctionLockButton');
    if (flb) {
      if (flb._N$interactable === false) return 'disabled';
      try { const f = flb.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } } catch (e) {}
      try { if (typeof flb._tapEventFunc === 'function') { flb._tapEventFunc(); return 'ok'; } } catch (e) {}
    }
    const lb = compOf(n, 'LabelButton');
    if (lb) {
      for (const k of ['_tapEventFunc', 'tapEventFunc', '_onClick', 'onClick', '_onTap', 'onTap', 'onButtonClick', 'click']) {
        if (typeof lb[k] === 'function') {
          try { lb[k](); return 'label:' + k; } catch (e) {}
        }
      }
    }
    try { if (n.emit) { n.emit('touchend'); return 'emit:touchend'; } } catch (e) {}
    return 'fail';
  }
  function raidTabState(name) {
    const win = findActive('RaidAppearWindow');
    if (!win) return 'none';
    const grp = findChildPath(win, 'TabGroup');
    if (!grp) return 'none';
    let tab = null;
    (grp.children || []).forEach(x => { if (x && x.name === name) tab = x; });
    if (!tab || !tab.activeInHierarchy) return 'none';
    let on = false, off = false;
    (tab.children || []).forEach(x => {
      if (!x || !x.activeInHierarchy) return;
      if (x.name === 'TabOn') on = true;
      if (x.name === 'TabOff') off = true;
    });
    return on ? 'on' : (off ? 'off' : 'unknown');
  }
  function tapRaidTabByName(name) {
    const win = findActive('RaidAppearWindow');
    if (!win) return 'no_win';
    const grp = findChildPath(win, 'TabGroup');
    if (!grp) return 'no_group';
    let tab = null;
    (grp.children || []).forEach(x => { if (x && x.name === name) tab = x; });
    if (!tab || !tab.activeInHierarchy) return 'no_tab';
    const tb = compOf(tab, 'ToggleButton');
    if (!tb) return 'no_comp';
    if (tb._N$interactable === false) return 'disabled';
    try { const f = tb.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } } catch (e) {}
    try { if (typeof tb._tapEventFunc === 'function') { tb._tapEventFunc(); return 'ok'; } } catch (e) {}
    return 'fail';
  }

  function findTextButton(regex) {
    const re = new RegExp(regex, 'i');
    const s = scene();
    let hit = null;
    walk(s, n => {
      if (!n.activeInHierarchy) return false;
      const t = labelOf(n);
      if (t && re.test(t.replace(/\s+/g, ' '))) {
        let p = n;
        for (let k = 0; k < 12 && p; k++) {
          if (compOf(p, 'CommonButton') || compOf(p, 'LabelButton')) { hit = p; return true; }
          p = p.parent;
        }
      }
      return false;
    });
    return hit;
  }

  function findRaidParticipantPopup() {
    // 日服/国际服的「团体战参加者一览」弹窗；优先按节点名找，
    // 找不到时用可见文字反查包含标题+确认按钮的弹窗/窗口/层作为兜底。
    const byName = findActive('RaidAchieveUserListPopup');
    if (byName) return byName;
    const s = scene();
    if (!s) return null;
    const re = /团体战参加者一览|團體戰參加者一覽|参加者一覧/;
    return walk(s, n => {
      if (!n || !n.activeInHierarchy) return null;
      const nm = String(n.name || '');
      if (!/(Popup|Window|Layer)(_\d+)?$/i.test(nm)) return null;
      const ls = collectLabels(n, true);
      if (!re.test(ls.join('').replace(/\s+/g, ''))) return null;
      const hasConfirm = ls.some(x => /^(确认|確認)$/.test(String(x).replace(/\s+/g, '')));
      return hasConfirm ? n : null;
    });
  }

  function headerComp() {
    const hdr = findActive('GlobalHeader');
    if (!hdr) return null;
    const comps = hdr._components || hdr.components || [];
    for (const c of comps) {
      try { if (c && c.apValueLabel && c.apMaxLabel) return c; } catch (e) {}
    }
    return compOf(hdr, 'RaidHeader') || compOf(hdr, 'GlobalHeader');
  }
  function readNum(n) {
    try {
      const l = n && n.getComponent && n.getComponent(cc.Label);
      const s = l ? String(l.string || '').replace(/[^\d]/g, '') : '';
      return s ? Number(s) : null;
    } catch (e) { return null; }
  }
  function bpItemNodes() {
    const pop = findActive('BpRecoveryPopup');
    if (!pop) return [];
    const layout = findChildPath(pop, 'ScrollComponent/Mask/Layout');
    if (!layout || !layout.children) return [];
    return layout.children.filter(n => n && n.name === 'ApRecoveryItem' && n.activeInHierarchy);
  }
  function bpKindOf(name) {
    const s = String(name || '').replace(/\s+/g, '');
    if (/原神石|げんしんせき|ジェム/.test(s)) return 'gem';
    // 只认团体战饮料（普通药 / 限定活动药）；其他名字（例如活力药）一律不选
    if (!/团体战饮料|團體戰飲料|レイドドリンク/.test(s)) return 'other';
    if (/限定|期間限定|期间限定/.test(s)) return 'event';
    return 'normal';
  }
  function bpReadItems() {
    const items = bpItemNodes();
    const out = [];
    for (let i = 0; i < items.length; i++) {
      const it = items[i];
      const nameNode = findChildPath(it, 'ItemName');
      const cntNode = findChildPath(it, 'Base_WhiteRoundSquare/Value');
      const useBtn = findChildPath(it, 'UseButton');
      const name = labelOf(nameNode).trim();
      const cntRaw = String(labelOf(cntNode) || '').replace(/[^\d]/g, '');
      const count = cntRaw ? Number(cntRaw) : null;
      let usable = !!(useBtn && useBtn.activeInHierarchy);
      if (usable) {
        const cb = compOf(useBtn, 'CommonButton');
        if (cb && cb._N$interactable === false) usable = false;
      }
      out.push({index: i, name: name, kind: bpKindOf(name), count: count, usable: usable});
    }
    return out;
  }
  function bpQtyTapButton(btn) {
    if (!btn) return 'no_btn';
    for (const cls of ['CommonButton', 'LongTapIntervalButton', 'LabelButton']) {
      const c = compOf(btn, cls);
      if (c && c._N$interactable === false) return 'disabled';
    }
    const r = tapAny(btn);
    const s = String(r);
    return (s === 'ok' || s.indexOf('label:') === 0 || s.indexOf('emit:') === 0) ? 'ok' : s;
  }
  function bpQtyNodeAction(name) {
    const pop = findActive('BpRecoveryCountSelectPopup');
    if (!pop) return 'no_popup';
    const btn = findChildPath(pop, 'ValueCount/' + name);
    if (!btn) return 'no_btn';
    return bpQtyTapButton(btn);
  }

  function questRootWindow() {
    const cf = findActive('QuestStageConfirmPopup');
    if (cf) return cf;
    return findActive('QuestSortieDeckSelectWindow');
  }
  function questBoostPick(root) {
    if (!root) return null;
    let btn = null, comp = null;
    walk(root, n => {
      if (!n || !n.activeInHierarchy) return false;
      if (n.name === 'ApBoostButton') {
        const q = compOf(n, 'QuestBoostCounter');
        if (q) { btn = n; comp = q; return true; }
      }
      return false;
    });
    if (!comp) return null;
    return {btn: btn, comp: comp};
  }
  function questAutoState(root) {
    if (!root) return 'none';
    const ab = walk(root, n => n.name === 'AutoChoicesButton' && n.activeInHierarchy);
    if (!ab) return 'none';
    const ls = collectLabels(ab, true).map(x => String(x).replace(/\s+/g, ' '));
    if (ls.some(t => /AUTO\s*OFF/i.test(t))) return 'off';
    if (ls.some(t => /FULL\s*AUTO/i.test(t))) return 'on';
    return 'unknown';
  }
  function questBtnTap(root, nodeName) {
    if (!root) return 'no_window';
    const btn = walk(root, n => n.name === nodeName && n.activeInHierarchy &&
                                 !!compOf(n, 'CommonButton'));
    if (!btn) return 'no_btn';
    const cb = compOf(btn, 'CommonButton');
    if (cb && cb._N$interactable === false) return 'disabled';
    if (tapCommon(btn)) return 'ok';
    const r = tapAny(btn);
    return (r && String(r).indexOf('fail') === 0) ? 'fail' : String(r || 'ok');
  }
  function questBoostTapNode(item) {
    if (!item || !item.comp) return 'no_boost';
    const comp = item.comp;
    if (comp._N$interactable === false) return 'disabled';
    try {
      const f = (typeof comp.getTapEventFunc === 'function') ? comp.getTapEventFunc() : comp._tapEventFunc;
      if (typeof f === 'function') { f(); return 'ok'; }
    } catch (e) {}
    return tapAny(item.btn);
  }
  // 战斗胜利「WIN」画面催加载：BattleWinAnimation（节点 AnimationCutInLayer/GG_win）
  // 是独立组件，不是 screenButton。setup() 在前 1 秒禁用按钮，1 秒后给节点注册
  // TOUCH_START→onClick；正常点击走 onClick()：清掉自动等待计时并播放第三段退场动画。
  // 这里只在该点击已生效（1 秒已过）后调用同一 onClick()，并记录已触发标记避免重复播放。
  function questSkipWinAnim() {
    const s = scene();
    if (!s) return 'none';
    let ret = 'none';
    walk(s, n => {
      if (!n || !n.activeInHierarchy) return false;
      const c = compOf(n, 'BattleWinAnimation');
      if (!c) return false;
      if (c.__hlfWinSkipped) { ret = 'already'; return true; }
      const anim = n.getComponent ? n.getComponent(cc.Animation) : null;
      const clips = (anim && anim.getClips) ? (anim.getClips() || []) : [];
      if (!anim || clips.length < 3) { ret = 'none'; return true; }
      let cur = '';
      try { cur = (anim.currentClip && anim.currentClip.name) || ''; } catch (e) {}
      if (cur && cur === clips[2].name) { ret = 'already'; return true; }
      if (!c.__hlfWinSeenAt) c.__hlfWinSeenAt = Date.now();
      // setup() 是 1 秒后才真正允许点击；等待满 1 秒再调用，等同于点屏幕。
      if (Date.now() - c.__hlfWinSeenAt < 1000) { ret = 'none'; return true; }
      if (typeof c.onClick !== 'function') { ret = 'none'; return true; }
      c.__hlfWinSkipped = true;
      try { c.onClick(); ret = 'skip'; } catch (e) { ret = 'none'; }
      return true;
    });
    return ret;
  }

  // 结算页催加载：只调用游戏自己绑在 screenButton 上的「点屏幕跳过」真实回调。
  // 第一页 _playWin1 绑的是 _skipWin1（跳过结算开场/经验/翻牌前置动画）；
  // 第二页 _endWinEvent2 / _endState2 绑的是 _skipWin2（加速获得道具奖励动画）。
  // 战斗刚结束的 WIN 胜利画面则由上面的 questSkipWinAnim 处理。
  // 不切场景、不改数据；是否推进下一步仍由调用方等界面真实变化决定。
  function questSkipResultTap() {
    const winRet = questSkipWinAnim();
    if (winRet === 'skip' || winRet === 'already') return winRet;
    const s = scene();
    if (!s) return 'none';
    const types = ['EventQuestBattleEndResult', 'QuestBattleEndResult',
                   'EventRaidBattleEndResult', 'RaidBattleEndResult',
                   'DailyBulkSkipBattleEndResult'];
    let ret = 'none';
    walk(s, n => {
      if (!n || !n.activeInHierarchy) return false;
      for (const t of types) {
        const c = compOf(n, t);
        if (!c) continue;
        try {
          const sb = c.screenButton;
          if (!sb || !sb.node || !sb.node.activeInHierarchy) continue;
          const f = (typeof sb.getTapEventFunc === 'function') ? sb.getTapEventFunc() : sb._tapEventFunc;
          if (typeof f !== 'function') continue;
          if (typeof c._skipWin1 !== 'function' && typeof c._skipWin2 !== 'function') continue;
          ret = 'skip';
          f();
          return true;
        } catch (e) {}
      }
      return false;
    });
    if (ret !== 'none') return ret;
    // 已经跳过且 screenButton 已关闭时，给调用方一个不重复触发的状态。
    walk(s, n => {
      if (!n || !n.activeInHierarchy) return false;
      for (const t of types) {
        const c = compOf(n, t);
        if (!c) continue;
        if (c._isSkipWin1 || c._isSkipWin2) { ret = 'already'; return true; }
      }
      return false;
    });
    return ret;
  }

  const api = {
    v: 59,
    ready: true,
    sleep: sleep,
    skipResultWin2: function() {
      return questSkipResultTap();
    },
    skipResultAnim: function() {
      return questSkipResultTap();
    },
    raidEndState: function() {
      const win = findActive('RaidBattleEndResult') ||
                  findActive('EventRaidBattleEndResult') ||
                  findActive('RaidBattleResult');
      if (!win) return {open: false};
      const isActive = path => {
        const n = findChildPath(win, path);
        return !!(n && n.activeInHierarchy);
      };
      let group = 0;
      if (isActive('Group2/Buttons/NextButton2') || isActive('Group2/Buttons/CloseButton2')) group = 2;
      else {
        const g3 = findChildPath(win, 'Group3');
        if (g3 && g3.activeInHierarchy && isActive('Group3/NextButton')) group = 3;
        else if (isActive('Group1/Buttons/NextButton1')) group = 1;
      }
      return {open: true, group: group};
    },
    tapRaidResultClose: function() {
      // 日服/国际服团体战结算第一页：参加者一览弹窗的「確認/确认」(BtnClose)
      // 兼容节点名不是 RaidAchieveUserListPopup 的情况：按标题文字定位弹窗，
      // 再找不到时退回全局可见的「确认」按钮（screen 已确认当前是 result）。
      const pop = findRaidParticipantPopup();
      let btn = null;
      if (pop) {
        btn = findChildPath(pop, 'BtnClose') ||
              walk(pop, n => {
                if (!n.activeInHierarchy) return false;
                const t = String(labelOf(n) || '').replace(/\s+/g, '');
                if (!/^(確認|确认)$/.test(t)) return false;
                let p = n;
                for (let k = 0; k < 8 && p; k++) {
                  if (compOf(p, 'CommonButton')) return p;
                  p = p.parent;
                }
                return false;
              });
      }
      if (!btn) {
        btn = findTextButton('^\\s*確\\s*認\\s*$|^\\s*确\\s*认\\s*$');
      }
      if (!btn) return pop ? 'no_btn' : 'no_popup';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(btn);
      return (r && String(r).indexOf('fail') === 0) ? r : 'ok';
    },
    tapRaidEndNext: function() {
      // 日服团体战结算后续页（两个 Group 会同时 active，按激活的按钮判断）：
      // Group2(获得道具) → NextButton2「レイド一覧へ」
      // Group3(活动道具) → NextButton「次 へ」
      // Group1(经验/个人得分) → NextButton1「次 へ」
      const win = findActive('RaidBattleEndResult') ||
                  findActive('EventRaidBattleEndResult') ||
                  findActive('RaidBattleResult');
      if (!win) return 'no_win';
      function btnAt(path) {
        const n = findChildPath(win, path);
        return (n && n.activeInHierarchy) ? n : null;
      }
      let grp = 0, btn = null;
      btn = btnAt('Group2/Buttons/NextButton2') || btnAt('Group2/Buttons/CloseButton2');
      if (btn) grp = 2;
      if (!btn) {
        const g3 = findChildPath(win, 'Group3');
        if (g3 && g3.activeInHierarchy) {
          btn = btnAt('Group3/NextButton');
          if (btn) grp = 3;
        }
      }
      if (!btn) { btn = btnAt('Group1/Buttons/NextButton1'); if (btn) grp = 1; }
      if (!btn) return 'not_ready:anim';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled:g' + grp;
      const r = tapAny(btn);
      if (r === 'ok') return 'ok:g' + grp;
      return r;
    },
    skipTap: function(ratio) {
      // 只走游戏自身的跳过回调；不再派发合成 MouseEvent（Cocos 不认，等于空点）。
      return questSkipResultTap() === 'skip';
    },
    screen: function() {
      const s = scene();
      if (!s) return 'loading';
      if (findActive('ErrorPopup')) return 'error';
      const infoPopup = findActive('InformationPopup');
      if (infoPopup) {
        const kind = infoPopupKind(infoPopup);
        if (kind === 'ended') return 'ended';
        if (kind === 'reward_warn') return 'reward_warn';
        const ipTxt = collectLabels(infoPopup, true).join(' ').replace(/\s+/g, ' ');
        if (/人数已满|人數已滿|人数满|人數滿|已满员|已滿員|满员|滿員|満員|定員に達/.test(ipTxt)) return 'full';
        if (/救援.*(已结束|已結束|終了)|バトル.*終了|参加.*(失败|失敗)|無法參加|参加できません/.test(ipTxt)) return 'join_fail';
        return 'info';
      }
      // 说明：点完 BattleResumePopup 的「重启」后，服务器会弹 InformationPopup
      // （“战斗已结束，将移动到结果一览”），此时旧弹窗节点仍在场景里；
      // 所以 InformationPopup 必须优先于 BattleResumePopup 判断，否则会一直重复点重启。
      if (findActive('BattleResumePopup')) return 'resume';
      if (findActive('BpRecoveryPopup')) return 'rp';
      // 编队页优先级高于出击确认弹窗：日服点完决定后弹窗节点偶尔还残留，界面已经是编队页
      if (findActive('QuestSortieDeckSelectWindow')) return 'team';
      if (findActive('EventRaidStageDetailPopup') || findActive('RaidStageDetailPopup')) return 'confirm';
      const allLs = collectLabels(s, true);
      const fullTxt = allLs.join(' ');
      // 日服/国际服团体战结束流程：参赛者一览 → 战斗结算(经验/个人得分) → 获得道具 → 返回救援列表
      // 参加者一览可能盖在旧结算节点上面，必须先判 result，
      // 否则会被底层仍激活的得分页「前往下一页」误判成 score。
      const compactTxt = fullTxt.replace(/\s+/g, '');
      if (findActive('RaidAchieveUserListPopup')) return 'result';
      // 只认可见标题本身即可：不再额外要求 findRaidParticipantPopup() 成功。
      // 某些语言/弹窗节点名不匹配时，旧逻辑会掉到底层仍激活的得分页节点，
      // 被 NextButton1/「前往下一页」误判成 score，结果对着参加者一览空点。
      if (/团体战参加者一览|團體戰參加者一覽|参加者一覧|参战者一览|參戰者一覽/.test(compactTxt)) return 'result';
      const raidEnd = findActive('RaidBattleEndResult') ||
                      findActive('EventRaidBattleEndResult') ||
                      findActive('RaidBattleResult');
      if (raidEnd) {
        // 日服两个 Group 节点会同时 active，不能只看 Group.activeInHierarchy；
        // 用当前真正激活的下一步按钮判断停留在哪一页，动画中则按 loading 等它出现。
        const g2btn = findChildPath(raidEnd, 'Group2/Buttons/NextButton2') ||
                      findChildPath(raidEnd, 'Group2/Buttons/CloseButton2');
        const g1btn = findChildPath(raidEnd, 'Group1/Buttons/NextButton1');
        const g3 = findChildPath(raidEnd, 'Group3');
        if (g2btn && g2btn.activeInHierarchy) return 'loot';
        if (g3 && g3.activeInHierarchy) return 'score';
        if (g1btn && g1btn.activeInHierarchy) return 'score';
        return 'loading';
      }
      // 战利品页底部按钮是「前往团体战」/「前往團體戰」（没有“一览”），
      // 按钮文字可能拆成多个 Label 或带 >> 后缀，统一用去空白文本匹配；
      // 排除「前往团体战救援」（活动召唤窗口底部按钮）和召唤按钮。
      if (/前往团体战(?!召唤|召喚|救援)|前往團體戰(?!召喚|召唤|救援)|前往团体战一览|前往團體戰一覽|団体戦へ(?!召喚|救援)/.test(compactTxt)) return 'loot';
      if (/前往下一页|前往下一頁|次のページ/.test(compactTxt)) return 'score';
      // 团体战召唤BOSS列表优先于底层救援列表：国际服从救援列表进入召唤窗口时，
      // RaidAppearWindow 可能仍保持激活，不能把召唤页误判成 list。
      if (findActive('RaidSummonWindow') || findActive('EventRaidEventSummonWindow') ||
          findActive('EventRaidSummonWindow')) return 'summon';
      const raid = findActive('RaidAppearWindow');
      if (raid) {
        const listLayer = findChildPath(raid, 'RaidAppearListLayer');
        if (listLayer && listLayer.activeInHierarchy) return 'list';
      }
      if (findActive('QuestSortieDeckSelectWindow')) return 'team';
      if (allLs.some(x => /^\s*救\s*援\s*$/.test(String(x)))) return 'battle';
      if (/恢复\s*RP|回復\s*RP|恢复\s*RP|AP恢复|AP回復/.test(fullTxt)) return 'rp';
      // 战斗场景可能正在加载/播演出，HUD（救援、FULL AUTO等）会暂时消失；
      // 只要 BattleRoot / inGameRoot 仍处于激活态，就按战斗中处理，不能误判为掉线。
      if (findActive('BattleRoot') || findActive('inGameRoot')) return 'battle';
      if (/Loading\.\.\./i.test(fullTxt)) return 'loading';
      if (findActive('HomeRoot')) return 'home';
      return 'other';
    },
    battleProbe: function(withLabels, doSkip) {
      // 战斗/结算监听用的一次性快照：一轮只做一次页面状态读取，
      // 把跳过 WIN、当前界面、团灭确认、救援弹窗和可见标签合并返回，
      // 避免每轮多次跨桥调用拖慢救援和催加载。
      const skip = doSkip ? questSkipResultTap() : 'none';
      const st = this.screen();
      const out = {screen: st, skip: skip, labels: []};
      if (withLabels) {
        try { out.labels = collectLabels(scene(), true).slice(-160); } catch (e) { out.labels = []; }
      }
      if (st === 'battle') {
        try { out.continue = this.continueConfirmState(); } catch (e) { out.continue = {open: false}; }
        try { out.rescue = this.rescueRequestState(); } catch (e) { out.rescue = {open: false}; }
      }
      return out;
    },
    questNormalProbe: function(doSkip) {
      // 关卡连战主循环一次性快照：催加载跳过 + 当前页面状态。
      const skip = doSkip ? questSkipResultTap() : 'none';
      return {screen: this.questNormalScreen(), skip: skip};
    },
    questProbe: function(withLabels, doSkip) {
      // 无限池低难度自发（极速模式）一次性快照：催加载/跳过 + 界面状态 + 可见标签。
      const skip = doSkip ? questSkipResultTap() : 'none';
      const st = this.questScreen();
      const out = {screen: st, skip: skip, labels: []};
      if (withLabels) {
        try { out.labels = collectLabels(scene(), true).slice(-160); } catch (e) { out.labels = []; }
      }
      return out;
    },
    getBP: function() {
      const c = headerComp();
      if (!c) return {err: 'no_comp'};
      return {value: readNum(c.bpValueLabel), max: readNum(c.bpMaxLabel)};
    },
    getAP: function() {
      const c = headerComp();
      if (!c) return {err: 'no_comp'};
      return {value: readNum(c.apValueLabel), max: readNum(c.apMaxLabel)};
    },
    tapAddAP: function() {
      const c = headerComp();
      if (!c || !c.apAddButton) return 'no_btn';
      const btn = c.apAddButton;
      try {
        const f = (btn.getTapEventFunc ? btn.getTapEventFunc() : btn._tapEventFunc);
        if (typeof f === 'function') { f(); return 'ok'; }
      } catch (e) {}
      if (btn.node) return tapAny(btn.node);
      return tapAny(btn);
    },
    clickAPItem: function(nameRegex) {
      // 只在 AP恢复 弹窗里点指定药水那一行的「使用」按钮；原神石行永不匹配。
      const pop = findActive('ApRecoveryPopup');
      if (!pop) return 'no_popup';
      const re = new RegExp(nameRegex, 'i');
      let item = null;
      walk(pop, n => {
        if (n.name !== 'ApRecoveryItem' || !n.activeInHierarchy) return false;
        const ts = collectLabels(n, true).map(x => x.trim());
        if (ts.some(x => /原神石|原神石/.test(x))) return false;
        if (ts.some(x => re.test(x))) { item = n; return true; }
        return false;
      });
      if (!item) return 'no_item';
      const btn = walk(item, n => {
        if (!n.activeInHierarchy) return false;
        if (n.name === 'UseButton') {
          const cb = compOf(n, 'CommonButton');
          if (cb && cb._N$interactable !== false) return true;
        }
        return false;
      });
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    apQtyInfo: function() {
      const pop = findActive('ApRecoveryCountSelectPopup');
      if (!pop) return {err: 'no_popup'};
      function txt(path, fallback) {
        const n = findChildPath(pop, path) || (fallback ? walk(pop, x => x.name === fallback ? x : null) : null);
        return n ? labelOf(n) : '';
      }
      const countNode = findChildPath(pop, 'ValueCount/Value');
      const nameNode = findChildPath(pop, 'LabelLayout/ItemName');
      const recNode = findChildPath(pop, 'LabelLayout copy/RecoveryValue');
      const apNode = walk(pop, n => n.name === 'AP' ? n : null);
      const before = apNode ? findChildPath(apNode, 'Layout/BeforeValue') : null;
      function intOf(n) {
        const s = n ? String(labelOf(n)).replace(/[^\d]/g, '') : '';
        return s ? Number(s) : null;
      }
      return {
        count: intOf(countNode),
        itemName: nameNode ? labelOf(nameNode) : '',
        rec: intOf(recNode),
        apBefore: intOf(before),
      };
    },
    setAPQty: function(desired) {
      // 只操作游戏自己的 重置 / + / MAX 按钮，把数量调到 desired（1 起）。
      const pop = findActive('ApRecoveryCountSelectPopup');
      if (!pop) return {ok: false, err: 'no_popup'};
      const want = Math.max(1, Math.floor(Number(desired) || 1));
      const countNode = findChildPath(pop, 'ValueCount/Value');
      function qty() {
        const s = String(labelOf(countNode) || '').replace(/[^\d]/g, '');
        return s ? Number(s) : 0;
      }
      const rb = findChildPath(pop, 'ValueCount/ResetButton');
      const ab = findChildPath(pop, 'ValueCount/AddButton');
      const mb = findChildPath(pop, 'ValueCount/MaxButton');
      let cur = qty();
      if (cur > want && rb) {
        const rr = tapAny(rb);
        if (rr !== 'ok') return {ok: false, err: 'reset:' + rr};
        cur = qty();
      }
      let guard = 0;
      while (cur < want && guard < 300) {
        if (!ab) return {ok: false, err: 'no_add', qty: cur};
        const r = tapAny(ab);
        if (r !== 'ok') return {ok: false, err: 'add:' + r, qty: cur};
        const nxt = qty();
        guard++;
        if (nxt === cur) break;      // 已到库存上限
        cur = nxt;
      }
      return {ok: cur === want, qty: cur, want: want, clamped: cur < want};
    },
    tapAPRecovery: function() {
      const pop = findActive('ApRecoveryCountSelectPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'Buttons/RecoveryButton') || findChildPath(pop, 'RecoveryButton');
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    cancelAPQty: function() {
      const pop = findActive('ApRecoveryCountSelectPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'Buttons/CancelButton') || findChildPath(pop, 'CancelButton');
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    closeAPPopup: function() {
      const pop = findActive('ApRecoveryPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'CloseButton');
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    // ===== 关卡连战（4倍/6倍）专用：编队页 / 出击确认弹窗 / 战斗结算 =====
    questNormalScreen: function() {
      const s = scene();
      if (!s) return 'loading';
      if (findActive('BpRecoveryPopup')) return 'rp';
      const info = findActive('InformationPopup');
      if (info) {
        const ipTxt = collectLabels(info, true).join(' ').replace(/\s+/g, ' ');
        if (isQuestLimitText(ipTxt)) return 'limit';
        if (isRewardWarnText(ipTxt)) return 'reward_warn';
        return 'info';
      }
      if (findActive('ApRecoveryCountSelectPopup')) return 'ap_qty';
      if (findActive('ApRecoveryPopup')) return 'ap_popup';
      if (findActive('QuestStageConfirmPopup')) return 'confirm';
      if (findActive('QuestSortieDeckSelectWindow')) return 'team';
      const res = findActive('EventQuestBattleEndResult');
      if (res) {
        const retry = walk(res, n => n.name === 'RetryButton2' && n.activeInHierarchy &&
                                      !!compOf(n, 'CommonButton'));
        if (retry) {
          const cb = compOf(retry, 'CommonButton');
          return (cb && cb._N$interactable === false) ? 'result_wait' : 'result_loot';
        }
        const next = walk(res, n => (n.name === 'NextButton1' || n.name === 'NextButton3') &&
                                     n.activeInHierarchy && !!compOf(n, 'CommonButton'));
        if (next) {
          const cb = compOf(next, 'CommonButton');
          return (cb && cb._N$interactable === false) ? 'result_wait' : 'result_next';
        }
        return 'result_wait';
      }
      const ls = collectLabels(s, true);
      const txt = ls.join(' ');
      if (/人数已满|人數已滿|人数满|人數滿|已满员|已滿員|满员|滿員|満員/.test(txt)) return 'full';
      if (/Loading\.\.\./i.test(txt)) return 'loading';
      if (ls.some(x => /^\s*救援\s*$/.test(x)) ||
          (/全员/.test(txt) && /好友/.test(txt)) || /ID复制/.test(txt) ||
          /救援委托|救援依頼/.test(txt) ||
          (ls.some(x => /FULL\s*AUTO|AUTO\s*OFF/i.test(String(x).replace(/\s+/g, ' '))) &&
           /[×xX]\s*[2-6]/.test(txt))) return 'battle';
      return 'other';
    },
    questBoostInfo: function() {
      const root = questRootWindow();
      if (!root) return {ok: false, err: 'no_window'};
      const it = questBoostPick(root);
      if (!it) return {ok: false, err: 'no_boost', scope: String(root.name || '')};
      const comp = it.comp;
      let count = null, limit = null, stamina = null, ap = null;
      try { count = (typeof comp.getCount === 'function') ? comp.getCount() : comp._currentCount; } catch (e) {}
      try { limit = (typeof comp._getLimitCount === 'function') ? comp._getLimitCount() : comp._limitCount; } catch (e) {}
      try { stamina = Math.ceil(Number(comp._getStamina()) || 0); } catch (e) {}
      try {
        const hc = headerComp();
        if (hc) ap = readNum(hc.apValueLabel);
      } catch (e) {}
      const costs = [];
      const top = Math.max(5, Number(limit) || 0);
      for (let i = 0; i <= Math.min(5, top); i++) {
        try { costs.push(Number(comp._calcApCost(i))); } catch (e) { costs.push(null); }
      }
      let countLabel = '';
      try { countLabel = comp.countLabel ? String(comp.countLabel.string || '') : ''; } catch (e) {}
      return {
        ok: true, scope: String(root.name || ''),
        count: count, mult: (count == null ? null : count + 1),
        limit: limit, maxMult: (limit == null ? null : limit + 1),
        stamina: stamina, ap: ap, costs: costs,
        auto: questAutoState(root),
        interact: (comp._N$interactable !== false),
        label: countLabel
      };
    },
    questBoostTap: function() {
      const root = questRootWindow();
      if (!root) return 'no_window';
      const it = questBoostPick(root);
      if (!it) return 'no_boost';
      return questBoostTapNode(it);
    },
    questToggleAuto: function() {
      const root = questRootWindow();
      if (!root) return 'no_window';
      return questBtnTap(root, 'AutoChoicesButton');
    },
    questResultNext: function() {
      const res = findActive('EventQuestBattleEndResult');
      if (!res) return 'no_popup';
      // 结算弹窗有两页「前往下一页」：NextButton1（战斗结算/任务）→ NextButton3（通关奖励）
      let r = questBtnTap(res, 'NextButton1');
      if (r === 'no_btn') r = questBtnTap(res, 'NextButton3');
      return r;
    },
    questResultRetry: function() {
      const res = findActive('EventQuestBattleEndResult');
      if (!res) return 'no_popup';
      return questBtnTap(res, 'RetryButton2');
    },
    questConfirmSortie: function() {
      const pop = findActive('QuestStageConfirmPopup');
      if (!pop) return 'no_popup';
      return questBtnTap(pop, 'SortieButton');
    },
    tapLootToRaid: function(preferHomeRaid) {
      // 获得道具页的返回按钮：文字可能拆成多个 Label，或带 >> 后缀，
      // 因此按按钮子树拼接后的文字匹配，再点按钮节点本身。
      // preferHomeRaid=true：常驻团体战，只认「前往团体战一览」；
      // false：无限池，只认「前往团体战」（日服「団体戦へ」归这一侧）。
      const s = scene();
      if (!s) return 'no_scene';
      let hit = null;
      walk(s, n => {
        if (!n.activeInHierarchy) return false;
        if (!compOf(n, 'CommonButton') && !compOf(n, 'LabelButton')) return false;
        const whole = collectLabels(n, true).join('').replace(/\s+/g, '');
        if (/召唤|召喚/.test(whole)) return false;
        const re = preferHomeRaid
          ? /^(?:前往团体战一览|前往團體戰一覽)(?:>>|››|»)?$/
          : /^(?:前往团体战|前往團體戰|団体戦へ)(?:>>|››|»)?$/;
        if (re.test(whole)) {
          hit = n;
          return true;
        }
        return false;
      });
      if (!hit) return 'no_hit';
      const cb = compOf(hit, 'CommonButton') || compOf(hit, 'LabelButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(hit);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : r;
    },
    questScreen: function() {
      const s = scene();
      if (!s) return 'loading';
      if (findActive('BpRecoveryPopup')) return 'rp';
      const ls = collectLabels(s, true);
      const txt = ls.join(' ');
      const compact = txt.replace(/\s+/g, '');
      if (/人数已满|人數已滿|人数满|人數滿|已满员|已滿員|满员|滿員|満員/.test(txt)) return 'full';
      // 次数不足弹窗也是 InformationPopup，必须先于通用 info 判断，否则会被当成普通提示。
      if (isQuestLimitText(txt)) return 'limit';
      if (findActive('InformationPopup')) {
        const ip = findActive('InformationPopup');
        return infoPopupKind(ip) === 'reward_warn' ? 'reward_warn' : 'info';
      }
      if (findActive('BattleResumePopup')) return 'resume';
      if (findActive('ApRecoveryCountSelectPopup') || /持有AP/.test(txt)) return 'ap_qty';
      if (findActive('ApRecoveryPopup') ||
          /请选择用于回复的道具|請選擇用於回復的道具|回復に使うアイテム/.test(txt)) return 'ap_popup';
      // 出击确认弹窗必须优先于下面的按钮文字识别：活动召唤窗口背景里
      // 仍有「前往团体战救援 >>」按钮，去掉空白后会包含「前往团体战」，
      // 若先匹配 loot，就会把已经弹出的「出击确认」误判成获得道具页，
      // 然后反复点不存在的「再战 / 前往团体战」直到超时。
      if (findActive('EventRaidStageDetailPopup') || findActive('RaidStageDetailPopup') ||
          (/出击确认|出擊確認|出撃確認/.test(txt) && /决定|決定/.test(txt))) return 'confirm';
      // 标题/按钮可能被拆成多个 Label，必须去空白后再匹配；
      // 参加者一览必须先于底层结算页的「前往下一页」，否则会对着弹窗空点。
      if (findActive('RaidAchieveUserListPopup') ||
          /团体战参加者一览|團體戰參加者一覽|参加者一覧|参战者一览|參戰者一覽/.test(compact)) return 'result';
      // 召唤窗口也必须先于文字判断：窗口底部的「前往团体战救援 >>」
      // 不是获得道具页的「前往团体战 >>」。
      if (findActive('EventRaidEventSummonWindow') || findActive('EventRaidSummonWindow') ||
          findActive('RaidSummonWindow')) return 'summon';
      const raid = findActive('RaidAppearWindow');
      if (raid) {
        const listLayer = findChildPath(raid, 'RaidAppearListLayer');
        if (listLayer && listLayer.activeInHierarchy) return 'list';
      }
      if (/前往团体战(?!召唤|召喚|救援)|前往團體戰(?!召喚|召唤|救援)|前往团体战一览|前往團體戰一覽|団体戦へ(?!召喚|救援)/.test(compact)) return 'loot';
      if (/前往下一页|前往下一頁|次のページ/.test(compact)) return 'rank';
      if (findActive('QuestSortieDeckSelectWindow') ||
          (ls.some(x => /^\s*出击\s*$/.test(x)) && ls.some(x => /FULL\s*AUTO|AUTO\s*OFF/i.test(x)))) return 'team';
      if (ls.some(x => /^\s*救援\s*$/.test(x)) ||
          (/全员/.test(txt) && /好友/.test(txt)) || /ID复制/.test(txt) ||
          /救援委托|救援依頼/.test(txt) ||
          (ls.some(x => /FULL\s*AUTO|AUTO\s*OFF/i.test(x)) && /[×xX]\s*[234]/.test(txt))) return 'battle';
      if (findActive('BattleRoot') || findActive('inGameRoot')) return 'battle';
      if (/Loading\.\.\./i.test(txt)) return 'loading';
      return 'other';
    },
    tapSummonEntry: function() {
      // 团体战救援列表右上角「前往团体战召唤 >>」
      // 注意：游戏把按钮文字拆成了「前往」「团体战召唤」「>>」三个 Label，
      // 不能按整段文字匹配，优先直接点 RaidSearchButton/QuestButton 节点。
      const raid = findActive('RaidAppearWindow');
      if (!raid) return 'no_raid';
      let hit = findChildPath(raid, 'RaidSearchButton/QuestButton');
      if (!hit) {
        hit = walk(raid, n => n.name === 'QuestButton' && n.activeInHierarchy &&
                              !!compOf(n, 'CommonButton') ? n : null);
      }
      if (!hit) {
        // 旧结构/其他语言兜底：把按钮区所有文字拼起来匹配，再找它外面的按钮节点
        const joined = collectLabels(raid, true).join('').replace(/\s+/g, '');
        if (!/前往团体战召唤|前往團體戰召喚|団体戦.*召喚|レイド.*召喚/.test(joined)) return 'no_hit';
        hit = walk(raid, n => {
          if (!n.activeInHierarchy) return false;
          const t = String(labelOf(n) || '').replace(/\s+/g, '');
          if (!t || !/前往|团体战召唤|團體戰召喚|召喚/.test(t)) return false;
          let p = n;
          for (let k = 0; k < 12 && p; k++) {
            if (compOf(p, 'CommonButton') || compOf(p, 'LabelButton')) return p;
            p = p.parent;
          }
          return false;
        });
      }
      if (!hit) return 'no_hit';
      const cb = compOf(hit, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      if (tapCommon(hit)) return 'ok';
      const r = tapAny(hit);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    selectSummonExtra: function() {
      // 团体战召唤界面：点 EventRaidSummonListItem 里 spriteFrame=label_EXTRA 的行。
      const win = findActive('EventRaidEventSummonWindow');
      if (!win) return 'no_window';
      let target = null;
      walk(win, n => {
        if (n.name !== 'EventRaidSummonListItem' || !n.activeInHierarchy) return false;
        const ds = walk(n, x => x.name === 'DifficultySmallSprite' && x.activeInHierarchy);
        let sp = null;
        try { sp = ds ? ds.getComponent(cc.Sprite) : null; } catch (e) {}
        if (sp && sp.spriteFrame && sp.spriteFrame.name === 'label_EXTRA') { target = n; return true; }
        return false;
      });
      if (!target) return 'no_extra';
      const sel = walk(target, n => n.name === 'SelectPartsNode');
      if (sel && sel.activeInHierarchy) return 'already';
      const bg = walk(target, n => n.name === 'BackGround' && n.activeInHierarchy);
      if (!bg) return 'no_bg';
      const cb = compOf(bg, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(bg);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    tapSummon: function() {
      // 团体战召唤界面底部「召唤」按钮；只允许 EXTRA 已选中时触发。
      const win = findActive('EventRaidEventSummonWindow');
      if (!win) return 'no_window';
      let extraSel = false;
      walk(win, n => {
        if (n.name !== 'EventRaidSummonListItem' || !n.activeInHierarchy) return false;
        const ds = walk(n, x => x.name === 'DifficultySmallSprite' && x.activeInHierarchy);
        let sp = null;
        try { sp = ds ? ds.getComponent(cc.Sprite) : null; } catch (e) {}
        if (!(sp && sp.spriteFrame && sp.spriteFrame.name === 'label_EXTRA')) return false;
        const sel = walk(n, x => x.name === 'SelectPartsNode');
        if (sel && sel.activeInHierarchy) extraSel = true;
        return true;
      });
      if (!extraSel) return 'not_extra';
      let btn = findChildPath(win, 'EventRaidSummonOverviewLayer/SummonButton');
      if (!btn) btn = walk(win, n => n.name === 'SummonButton' && n.activeInHierarchy);
      if (!btn) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      if (tapCommon(btn)) return 'ok';
      const r = tapAny(btn);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    tapAddBP: function() {
      const c = headerComp();
      if (!c || !c.bpAddButton) return 'no_btn';
      const btn = c.bpAddButton;
      try {
        const f = (btn.getTapEventFunc ? btn.getTapEventFunc() : btn._tapEventFunc);
        if (typeof f === 'function') { f(); return 'ok'; }
      } catch (e) {}
      if (btn.node) return tapAny(btn.node);
      return tapAny(btn);
    },
    bpItems: function() {
      return bpReadItems();
    },
    clickBpItem: function(index, expectKind) {
      const items = bpItemNodes();
      const i = Number(index);
      if (!(i >= 0 && i < items.length)) return 'no_item';
      const it = items[i];
      const name = labelOf(findChildPath(it, 'ItemName')).trim();
      const kind = bpKindOf(name);
      if (kind === 'gem' || /原神石|げんしんせき|ジェム/.test(name)) return 'refuse_gem';
      if (expectKind && kind !== String(expectKind)) return 'kind_mismatch';
      const btn = findChildPath(it, 'UseButton');
      if (!btn || !btn.activeInHierarchy) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      if (tapCommon(btn)) return 'ok';
      const r = tapAny(btn);
      return (r === 'ok') ? 'ok' : ('fail:' + r);
    },
    bpQtyInfo: function() {
      const pop = findActive('BpRecoveryCountSelectPopup');
      if (!pop) return {err: 'no_popup'};
      function intOf(n) {
        if (!n) return null;
        const s = String(labelOf(n) || '').replace(/[^\d]/g, '');
        return s ? Number(s) : null;
      }
      const nameNode = findChildPath(pop, 'LabelLayout/ItemName');
      const itemName = nameNode ? String(labelOf(nameNode) || '').trim() : '';
      const apNode = walk(pop, n => n.name === 'AP' ? n : null);
      const costNode = walk(pop, n => n.name === 'costItem' ? n : null);
      const apBeforeNode = apNode ? walk(apNode, n => n.name === 'BeforeValue' ? n : null) : null;
      const apAfterNode = apNode ? walk(apNode, n => n.name === 'AfterValue' ? n : null) : null;
      const costAfterNode = costNode ? walk(costNode, n => n.name === 'AfterValue' ? n : null) : null;
      const addBtn = findChildPath(pop, 'ValueCount/AddButton');
      let addEnabled = false;
      if (addBtn && addBtn.activeInHierarchy) {
        const c = compOf(addBtn, 'LongTapIntervalButton') || compOf(addBtn, 'CommonButton');
        addEnabled = !c || c._N$interactable !== false;
      }
      return {
        itemName: itemName,
        kind: bpKindOf(itemName),
        count: intOf(findChildPath(pop, 'ValueCount/Value')),
        rec: intOf(findChildPath(pop, 'LabelLayout copy/RecoveryValue')),
        costPer: intOf(findChildPath(pop, 'LabelLayout/CostItemValue')),
        rpBefore: intOf(apBeforeNode),
        rpAfter: intOf(apAfterNode),
        countAfter: intOf(costAfterNode),
        addEnabled: addEnabled
      };
    },
    bpQtyAdd: function() { return bpQtyNodeAction('AddButton'); },
    bpQtySub: function() { return bpQtyNodeAction('SubButton'); },
    bpQtyReset: function() { return bpQtyNodeAction('ResetButton'); },
    bpQtyMax: function() { return bpQtyNodeAction('MaxButton'); },
    tapBPRecovery: function() {
      const pop = findActive('BpRecoveryCountSelectPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'Buttons/RecoveryButton') || walk(pop, n => n.name === 'RecoveryButton' && n.activeInHierarchy ? n : null);
      if (!btn) return 'no_btn';
      return bpQtyTapButton(btn);
    },
    cancelBPQty: function() {
      const pop = findActive('BpRecoveryCountSelectPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'Buttons/CancelButton') || walk(pop, n => n.name === 'CancelButton' && n.activeInHierarchy ? n : null);
      if (!btn) return 'no_btn';
      return bpQtyTapButton(btn);
    },
    closeBPPopup: function() {
      const pop = findActive('BpRecoveryPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'CloseButton') || walk(pop, n => n.name === 'CloseButton' && n.activeInHierarchy ? n : null);
      if (btn) return bpQtyTapButton(btn);
      const txt = walk(pop, n => {
        const s = String(labelOf(n) || '').trim();
        return /^(关闭|閉じる|とじる)$/.test(s) && n.activeInHierarchy ? n : null;
      });
      if (txt) return bpQtyTapButton(txt);
      return 'no_btn';
    },
    activeLabels: function(limit) {
      const arr = collectLabels(scene(), true);
      return limit ? arr.slice(-limit) : arr;
    },
    tapTitleScreen: function() {
      const btn = findActive('ScreenButton');
      if (!btn) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      if (tapCommon(btn)) return 'ok';
      return tapAny(btn);
    },
    homePresent: function() {
      return !!findActive('HomeRoot');
    },
    tapHomeRaid: function() {
      // 日服首页左下角「团体战」入口（红框）：RaidButton 上挂 FunctionLockButton
      const home = findActive('HomeRoot');
      if (!home) return 'no_home';
      let btn = findChildPath(home, 'HomeWindow/HomeTopLayer/MainButton/RaidButtonParent/RaidButton');
      if (!btn) {
        btn = walk(home, n => (n.activeInHierarchy && n.name === 'RaidButton' &&
          (!!compOf(n, 'FunctionLockButton') || !!compOf(n, 'CommonButton'))) ? n : null);
      }
      if (!btn) return 'no_btn';
      const flb = compOf(btn, 'FunctionLockButton');
      if (flb && flb._N$interactable === false) return 'disabled';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(btn);
      return r === 'ok' ? 'ok' : r;
    },
    errorPopup: function() {
      const pop = findActive('ErrorPopup');
      if (!pop) return '';
      try { return collectLabels(pop, true).join(' ').replace(/\s+/g, ' ').trim(); } catch (e) { return ''; }
    },
    dismissErrorPopup: function() {
      const pop = findActive('ErrorPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'CloseButton') || walk(pop, n => n.name === 'CloseButton' && n.activeInHierarchy ? n : null);
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    resumePopup: function() {
      const pop = findActive('BattleResumePopup');
      if (!pop) return '';
      try { return collectLabels(pop, true).join(' ').replace(/\s+/g, ' ').trim(); } catch (e) { return ''; }
    },
    tapResumeBattle: function() {
      const pop = findActive('BattleResumePopup');
      if (!pop) return 'no_popup';
      // 用和 click_text 完全相同的文本按钮查找：只点当前可见的「重 启」。
      const hit = findTextButton('^\\s*重\\s*启\\s*$');
      if (!hit) return 'no_btn';
      const cb = compOf(hit, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(hit);
      return (r && String(r).indexOf('fail') === 0) ? r : 'ok';
    },
    dismissResumePopup: function() {
      const pop = findActive('BattleResumePopup');
      if (!pop) return 'no_popup';
      let btn = findChildPath(pop, 'closeButton') || findChildPath(pop, 'CloseButton');
      if (!btn) btn = walk(pop, n => {
        if (!n.activeInHierarchy) return false;
        const t = String(labelOf(n) || '').replace(/\s+/g, '');
        return /^(取消|キャンセル)$/.test(t) ? n : false;
      });
      if (!btn) return 'no_btn';
      const r = tapAny(btn);
      return (r === 'ok' || String(r).indexOf('label:') === 0 || String(r).indexOf('emit:') === 0) ? 'ok' : r;
    },
    lastServerAt: function() {
      return window.__hlfLastServerAt ? Number(window.__hlfLastServerAt) / 1000 : 0;
    },
    serverIdle: function() {
      return window.__hlfLastServerAt ? (Date.now() - Number(window.__hlfLastServerAt)) / 1000 : -1;
    },
    markServerActivity: function() {
      window.__hlfLastServerAt = Date.now();
      return 'ok';
    },
    tapReload: function() {
      const raid = findActive('RaidAppearWindow');
      if (!raid) return 'no_raid';
      const btn = findChildPath(raid, 'RaidAppearListLayer/reloadButton');
      if (!btn) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      if ((window.__hlfListInFlight || 0) > 0) return 'busy';
      const seqBefore = Number(window.__hlfListSeq || 0);
      let ok = false;
      if (tapCommon(btn)) ok = true;
      else if (tapAny(btn) === 'ok') ok = true;
      if (!ok) return 'fail';
      window.__hlfLastReload = { seqBefore: seqBefore, at: Date.now() };
      return 'ok:' + seqBefore;
    },
    lastListCapture: function(minSeq) {
      const caps = window.__hlfCaptures || [];
      const minId = Number(minSeq || 0);
      let best = null;
      let bestId = -1;
      for (let i = 0; i < caps.length; i++) {
        const c = caps[i] || {};
        if (!/raid\/getList/i.test(c.url || '')) continue;
        const id = Number(c.reqId || 0);
        if (id <= minId) continue;
        if (id > bestId || (id === bestId && Number(c.at || 0) >= Number((best && best.at) || 0))) {
          bestId = id;
          best = {
            url: c.url || '', method: c.method || 'GET', status: c.status || 0,
            body: c.body || '', at: Number(c.at || 0),
            reqId: id, startedAt: Number(c.startedAt || 0)
          };
        }
      }
      return best;
    },
    listStatus: function() {
      return {
        seq: Number(window.__hlfListSeq || 0),
        inFlight: Number(window.__hlfListInFlight || 0)
      };
    },
    bestCandidate: function(maxCount) {
      const raid = findActive('RaidAppearWindow');
      if (!raid) return {err: 'no_raid'};
      const layout = findChildPath(raid, 'RaidAppearListLayer/ScrollList/Mask/Layout');
      const items = (layout && layout.children) || [];
      const rooms = [];
      let best = null;
      for (const it of items) {
        const c = (compOf(it, 'EventRaidRescueListItem') || compOf(it, 'RaidRescueListItem'));
        if (!c || !c._data) continue;
        const d = c._data;
        if (d.isEnableJoin === false || d.isRetired || d.isEntry) continue;
        const n = Number(d.entryCount);
        if (!isFinite(n) || n <= 0) continue;
        const room = {
          entryCount: n,
          raidCd: String(d.raidCd || ''),
          send: String(d.sendUserName || ''),
          appear: String(d.appearUserName || ''),
        };
        rooms.push(room);
        if (n < Number(maxCount) && (!best || n < best.entryCount)) best = room;
      }
      return {
        found: !!best,
        best: best,
        counts: rooms.map(x => x.entryCount),
        min: rooms.length ? Math.min.apply(null, rooms.map(x => x.entryCount)) : null,
      };
    },
    selectAndTapJoin: async function(raidCd, expectedCount) {
      const raid = findActive('RaidAppearWindow');
      if (!raid) return 'no_raid';
      const layout = findChildPath(raid, 'RaidAppearListLayer/ScrollList/Mask/Layout');
      const items = (layout && layout.children) || [];
      let target = null;
      for (const it of items) {
        if (!it || !it.activeInHierarchy) continue;
        const c = (compOf(it, 'EventRaidRescueListItem') || compOf(it, 'RaidRescueListItem'));
        if (c && c._data && String(c._data.raidCd || '') === String(raidCd)) {
          if (expectedCount !== undefined && expectedCount !== null) {
            const n = Number(c._data.entryCount);
            if (!isFinite(n) || n !== Number(expectedCount)) return 'stale';
          }
          target = (c && c.button ? c : (compOf(it, 'RaidRescueListItem') || compOf(it, 'EventRaidRescueListItem')));
          break;
        }
      }
      if (!target) return 'no_item';
      if (target.button && typeof target.button.getTapEventFunc === 'function') {
        target.button.getTapEventFunc()();
      } else {
        return 'no_item_button';
      }
      await sleep(120);
      const joinBtn = findChildPath(raid, 'RaidAppearOverviewLayer/DetailContent/Join/JoinButton');
      if (!joinBtn) return 'no_join_button';
      const cb = compOf(joinBtn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'join_disabled';
      if (tapCommon(joinBtn)) return 'ok';
      return tapAny(joinBtn);
    },
    tapOwnJoinedRoom: async function() {
      // 掉线重连后回到救援列表时，自己仍在战斗中的房间会标「参戦中」，
      // 数据里通常是 isEntry=true（普通选房会被排除）。此时应点它并点「参战」回到原战斗，
      // 而不是刷新列表去找新房。
      const raid = findActive('RaidAppearWindow');
      if (!raid) return 'no_raid';
      const layout = findChildPath(raid, 'RaidAppearListLayer/ScrollList/Mask/Layout');
      if (!layout || !layout.children) return 'no_list';
      let target = null;
      for (const it of layout.children) {
        if (!it || !it.activeInHierarchy) continue;
        const c = compOf(it, 'EventRaidRescueListItem') || compOf(it, 'RaidRescueListItem');
        const d = c && c._data;
        let own = !!(d && d.isEntry);
        if (!own) {
          try {
            const txt = collectLabels(it, true).join('').replace(/\s+/g, '');
            if (/参戦中|参战中|參戰中|參加中|参加中/.test(txt)) own = true;
          } catch (e) {}
        }
        if (!own) continue;
        target = (c && c.button) ? c : (compOf(it, 'RaidRescueListItem') || compOf(it, 'EventRaidRescueListItem'));
        if (target) break;
      }
      if (!target) return 'no_entry';
      if (target.button && typeof target.button.getTapEventFunc === 'function') {
        target.button.getTapEventFunc()();
      } else {
        return 'no_item_button';
      }
      await sleep(150);
      const joinBtn = findChildPath(raid, 'RaidAppearOverviewLayer/DetailContent/Join/JoinButton');
      if (!joinBtn) return 'no_join_button';
      const cb = compOf(joinBtn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'join_disabled';
      if (tapCommon(joinBtn)) return 'ok';
      return tapAny(joinBtn);
    },
    tapConfirm: function() {
      const pop = findActive('EventRaidStageDetailPopup') || findActive('RaidStageDetailPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'SortieButton');
      if (!btn) return 'no_sortie';
      if (tapCommon(btn)) return 'ok';
      return tapAny(btn);
    },
    teamSortie: async function() {
      const win = findActive('QuestSortieDeckSelectWindow');
      if (!win) return 'no_team';
      let autoClicked = false;
      const autoBtn = walk(win, n => n.name === 'AutoChoicesButton');
      if (autoBtn) {
        const labels = [];
        walk(autoBtn, n => {
          const t = labelOf(n);
          if (t && n.activeInHierarchy) labels.push(t);
          return false;
        });
        const autoOff = labels.some(t => /AUTO\s*OFF/i.test(t.replace(/\s+/g, ' ')));
        if (autoOff) {
          if (tapCommon(autoBtn)) {
            autoClicked = true;
            await sleep(260);
          }
        }
      }
      const sortie = walk(win, n => n.name === 'SortieButton' && !!compOf(n, 'CommonButton'));
      if (!sortie) return 'no_sortie';
      const cb = compOf(sortie, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'sortie_disabled';
      if (!tapCommon(sortie)) return 'no_tap';
      return autoClicked ? 'ok,auto_on' : 'ok';
    },
    leaveSummonToRaidList: function() {
      const w = findActive('EventRaidEventSummonWindow') || findActive('EventRaidSummonWindow') ||
                findActive('RaidSummonWindow');
      if (!w) return 'no_window';
      const btn = findChildPath(w, 'RaidAppearingButton/QuestButton') ||
                  walk(w, n => n.activeInHierarchy && n.name === 'QuestButton' && !!compOf(n, 'CommonButton'));
      if (!btn) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(btn);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    closeStageDetail: function() {
      const pop = findActive('EventRaidStageDetailPopup') || findActive('RaidStageDetailPopup') ||
                  findActive('QuestStageConfirmPopup');
      if (!pop) return 'no_popup';
      let btn = null;
      walk(pop, n => {
        if (!n.activeInHierarchy) return false;
        const t = String(labelOf(n) || '').replace(/\s+/g, '');
        if (!/^(取消|关闭|返回|キャンセル|とじる)$/.test(t)) return false;
        let q = n;
        for (let k = 0; k < 8 && q; k++) {
          if (compOf(q, 'CommonButton')) { btn = q; return true; }
          q = q.parent;
        }
        return false;
      });
      if (!btn) btn = findChildPath(pop, 'CloseButton') || findChildPath(pop, 'CancelButton') || findChildPath(pop, 'BtnClose');
      if (!btn) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(btn);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    raidFilterState: function() {
      const p = findActive('EventRaidFilterPopup');
      const out = {open: !!p, diff: {}};
      if (!p) return out;
      for (const k of ['Easy', 'Normal', 'Hard', 'Extra', 'ExtraPlus', 'Hell', 'ULTRA']) {
        const n = findChildPath(p, 'Filter/difficulty/' + k) ||
                  walk(p, x => x.name === k && (x.activeInHierarchy || k === 'Easy'));
        const tb = n ? compOf(n, 'ToggleButton') : null;
        out.diff[k] = tb ? !!tb._isOnToggle : null;
      }
      return out;
    },
    raidRooms: function() {
      function normDiff(raw) {
        const s = String(raw || '').toUpperCase();
        if (s.indexOf('ULTRA') >= 0) return 'ULTRA';
        if (s.indexOf('EXTRA_PLUS') >= 0 || s.indexOf('EXTRAPLUS') >= 0 || s.indexOf('EXTRA+') >= 0) return 'EXTRA_PLUS';
        const m = s.match(/(EASY|NORMAL|HARD|HELL|EXTRA)/);
        return m ? m[1] : '';
      }
      const raid = findActive('RaidAppearWindow');
      if (!raid) return [];
      const layout = findChildPath(raid, 'RaidAppearListLayer/ScrollList/Mask/Layout');
      if (!layout || !layout.children) return [];
      const out = [];
      for (const it of layout.children) {
        if (!it || !it.activeInHierarchy) continue;
        const comp = (compOf(it, 'EventRaidRescueListItem') || compOf(it, 'RaidRescueListItem')) || compOf(it, 'RaidRescueListItem');
        const d = comp && comp._data;
        if (!d) continue;
        let diff = '';
        const diffNode = walk(it, n => (n.name === 'DifficultySmallSprite' || n.name === 'difficultyImage') && n.activeInHierarchy);
        if (diffNode) {
          let sp = null;
          try { sp = diffNode.getComponent(cc.Sprite); } catch (e) {}
          if (!sp) {
            const sn = walk(diffNode, n => n.activeInHierarchy && n.getComponent && n.getComponent(cc.Sprite));
            if (sn) { try { sp = sn.getComponent(cc.Sprite); } catch (e) {} }
          }
          try { diff = normDiff(sp && sp.spriteFrame && sp.spriteFrame.name); } catch (e) {}
        }
        let cost = null;
        const costNode = findChildPath(it, 'CostAp/Value') ||
                         walk(it, n => n.name === 'battlePointLabel' && n.activeInHierarchy);
        if (costNode) {
          const raw = String(labelOf(costNode) || '').replace(/\D/g, '');
          if (raw !== '') cost = parseInt(raw, 10);
        }
        const rc = (d.raidCd === null || d.raidCd === undefined) ? '' : String(d.raidCd);
        let hpPct = null, curHp = null, maxHp = null;
        try {
          const cur = Number(d.currentHp);
          const mx = Number(d.maxHp);
          if (isFinite(cur) && isFinite(mx) && mx > 0) {
            curHp = cur;
            maxHp = mx;
            hpPct = Math.max(0, Math.min(100, cur / mx * 100));
          }
        } catch (e) {}
        out.push({
          raidCd: rc,
          entryCount: Number(d.entryCount || 0),
          difficulty: diff,
          cost: cost,
          enabled: d.isEnableJoin !== false && !d.isEntry,
          isFriend: !!d.isFriendRescue,
          isGuild: !!d.isGuildRescue,
          hpPct: hpPct,
          currentHp: curHp,
          maxHp: maxHp
        });
      }
      return out;
    },
    setRaidFilter: async function(cfg) {
      cfg = cfg || {};
      const allowed = {
        easy: 'Easy', normal: 'Normal', hard: 'Hard', extra: 'Extra',
        extraplus: 'ExtraPlus', extra_plus: 'ExtraPlus', hell: 'Hell', ultra: 'ULTRA'
      };
      const wantDiff = {};
      for (const raw of (cfg.difficulties || [])) {
        const k = allowed[String(raw || '').toLowerCase()];
        if (!k) return 'bad_difficulty:' + raw;
        wantDiff[k] = true;
      }
      if (!Object.keys(wantDiff).length) return 'no_difficulty';
      const allBosses = cfg.allBosses !== false;
      const wantBoss = {};
      for (const raw of (cfg.bossIds || [])) wantBoss[String(raw)] = true;
      function popup() { return findActive('EventRaidFilterPopup'); }
      function tapToggle(tb) {
        if (!tb) return 'no_comp';
        if (tb._N$interactable === false) return 'disabled';
        try {
          if (typeof tb._tapEventFunc === 'function') { tb._tapEventFunc(); return 'ok'; }
        } catch (e) {}
        try {
          if (typeof tb.getTapEventFunc === 'function') {
            const f = tb.getTapEventFunc();
            if (typeof f === 'function') { f(); return 'ok'; }
          }
        } catch (e) {}
        return 'fail';
      }
      let p = popup();
      if (!p) {
        const raid = findActive('RaidAppearWindow');
        if (!raid) return 'no_raid';
        const sortBtn = findChildPath(raid, 'TabGroup/AppearingRaidTab/TabOn/SortComponent/SortButton') ||
                        walk(raid, n => n.activeInHierarchy && n.name === 'SortButton' && !!compOf(n, 'CommonButton'));
        if (!sortBtn) return 'no_sort_btn';
        const sb = compOf(sortBtn, 'CommonButton');
        if (sb && sb._N$interactable === false) return 'sort_disabled';
        const sr = tapAny(sortBtn);
        if (sr && String(sr).indexOf('fail') === 0) return 'sort_tap_fail';
        const tOpen = Date.now();
        while (Date.now() - tOpen < 2500) {
          if (popup()) break;
          await sleep(50);
        }
        p = popup();
        if (!p) return 'no_popup';
      }
      const pc = compOf(p, 'RaidAppearFilterPopup');
      if (!pc) return 'no_popup_comp';

      // 难度：只保留配置里勾选的开关；Easy 在普通团体战里隐藏但仍参与配置，默认一并关掉。
      const diffKeys = ['Easy', 'Normal', 'Hard', 'Extra', 'ExtraPlus', 'Hell', 'ULTRA'];
      const diffToggles = pc.difficultyToggles || [];
      function diffToggle(k) {
        let tb = null;
        for (const x of diffToggles) {
          if (x && x.node && x.node.name === k) { tb = x; break; }
        }
        if (!tb) {
          const n = findChildPath(p, 'Filter/difficulty/' + k) ||
                    walk(p, x => x.name === k && (x.activeInHierarchy || k === 'Easy'));
          tb = n ? compOf(n, 'ToggleButton') : null;
        }
        return tb;
      }
      for (const k of diffKeys) {
        const tb = diffToggle(k);
        if (!tb) return 'no_diff_' + k;
        const want = !!wantDiff[k];
        let cur = !!tb._isOnToggle;
        if (cur !== want) {
          let tr = tapToggle(tb);
          if (tr !== 'ok') return 'toggle_' + k + ':' + tr;
          await sleep(55);
          cur = !!tb._isOnToggle;
          if (cur !== want) {
            tr = tapToggle(tb);
            if (tr !== 'ok') return 'toggle2_' + k + ':' + tr;
            await sleep(65);
            cur = !!tb._isOnToggle;
          }
          if (cur !== want) return 'verify_' + k + ':' + (want ? 'on' : 'off');
        }
      }

      // BOSS：全部选中时所有图标都点亮；否则只点亮 bossIds 中指定的图标。
      const btoggles = pc._enemyToggles || [];
      const bIds = pc._enemyIds || [];
      for (let i = 0; i < btoggles.length; i++) {
        const c = btoggles[i];
        if (!c) continue;
        const want = allBosses ? true : !!wantBoss[String(bIds[i])];
        let cur = !!c._isOnToggle;
        if (cur !== want) {
          let tr = tapToggle(c);
          if (tr !== 'ok') return 'boss_toggle_' + i + ':' + tr;
          await sleep(55);
          cur = !!c._isOnToggle;
          if (cur !== want) {
            tr = tapToggle(c);
            if (tr !== 'ok') return 'boss_toggle2_' + i + ':' + tr;
            await sleep(65);
            cur = !!c._isOnToggle;
          }
          if (cur !== want) return 'boss_verify_' + i + ':' + (want ? 'on' : 'off');
        }
      }

      // 提交前核对 UI 实际状态与配置
      const onDiffs = [];
      for (const k of diffKeys) {
        const tb = diffToggle(k);
        if (!tb) return 'lost_diff_' + k;
        if (!!tb._isOnToggle) onDiffs.push(k);
      }
      if (onDiffs.length !== Object.keys(wantDiff).length) return 'final_diff_count:' + onDiffs.join(',');
      for (const k of Object.keys(wantDiff)) {
        if (onDiffs.indexOf(k) < 0) return 'final_diff_missing:' + k;
      }
      let onBosses = 0;
      for (let i = 0; i < btoggles.length; i++) {
        const c = btoggles[i];
        if (!c) continue;
        const want = allBosses ? true : !!wantBoss[String(bIds[i])];
        if (!!c._isOnToggle !== want) return 'final_boss_state:' + i;
        if (want) onBosses++;
      }
      let cfgNow = null;
      try { cfgNow = pc._createFilterConfigFromUI(); } catch (e) {}
      if (cfgNow) {
        if ((cfgNow.difficulties || []).length !== onDiffs.length) return 'config_diff_mismatch';
        const expectExcluded = allBosses ? 0 : Math.max(0, btoggles.length - onBosses);
        if ((cfgNow.enemyIds || []).length !== expectExcluded) return 'config_boss_mismatch';
      }

      // 点确认：优先取文本为「修改/確定」的按钮，其次 ChangeButton
      let ch = null;
      walk(p, n => {
        if (!n.activeInHierarchy) return false;
        const t = String(labelOf(n) || '').replace(/\s+/g, '');
        if (!/^(修改|確定|确定)$/.test(t)) return false;
        let q = n;
        for (let i = 0; i < 8 && q; i++) {
          if (compOf(q, 'CommonButton')) { ch = q; return true; }
          q = q.parent;
        }
        return false;
      });
      if (!ch) ch = findChildPath(p, 'ChangeButton');
      if (!ch) return 'no_change_btn';
      const cr = tapAny(ch);
      if (cr && String(cr).indexOf('fail') === 0) return 'change_tap_fail';
      const t0 = Date.now();
      while (Date.now() - t0 < 2500) {
        if (!popup()) return 'ok';
        await sleep(60);
      }
      return 'popup_still_open';
    },
    setRaidFilterExtra: async function() {
      function popup() { return findActive('EventRaidFilterPopup'); }
      function diffNode(p, k) {
        return findChildPath(p, 'Filter/difficulty/' + k) ||
               walk(p, x => x.name === k && x.activeInHierarchy);
      }
      function toggleOf(n) { return n ? compOf(n, 'ToggleButton') : null; }
      function tapToggle(tb) {
        if (!tb) return 'no_comp';
        if (tb._N$interactable === false) return 'disabled';
        try {
          if (typeof tb._tapEventFunc === 'function') { tb._tapEventFunc(); return 'ok'; }
        } catch (e) {}
        try {
          if (typeof tb.getTapEventFunc === 'function') {
            const f = tb.getTapEventFunc();
            if (typeof f === 'function') { f(); return 'ok'; }
          }
        } catch (e) {}
        return 'fail';
      }
      let p = popup();
      if (!p) {
        const raid = findActive('RaidAppearWindow');
        if (!raid) return 'no_raid';
        const sortBtn = findChildPath(raid, 'TabGroup/AppearingRaidTab/TabOn/SortComponent/SortButton') ||
                        walk(raid, n => n.activeInHierarchy && n.name === 'SortButton' && !!compOf(n, 'CommonButton'));
        if (!sortBtn) return 'no_sort_btn';
        const cb = compOf(sortBtn, 'CommonButton');
        if (cb && cb._N$interactable === false) return 'sort_disabled';
        const sr = tapAny(sortBtn);
        if (sr && String(sr).indexOf('fail') === 0) return 'sort_tap_fail';
        const tOpen = Date.now();
        while (Date.now() - tOpen < 2500) {
          if (popup()) break;
          await sleep(50);
        }
        p = popup();
        if (!p) return 'no_popup';
      }
      // 先把 Extra 打开，再关掉其他难度；EXTRA+ 是独立开关，必须保持关闭。
      const keys = ['Extra', 'ExtraPlus', 'Hell', 'Hard', 'Normal', 'Easy'];
      for (const k of keys) {
        const n = diffNode(p, k);
        if (!n) return 'no_diff_' + k;
        const tb = toggleOf(n);
        if (!tb) return 'no_toggle_' + k;
        const want = (k === 'Extra');
        let cur = !!tb._isOnToggle;
        if (cur !== want) {
          let tr = tapToggle(tb);
          if (tr !== 'ok') return 'toggle_' + k + ':' + tr;
          await sleep(55);
          cur = !!tb._isOnToggle;
          if (cur !== want) {
            tr = tapToggle(tb);
            if (tr !== 'ok') return 'toggle2_' + k + ':' + tr;
            await sleep(65);
            cur = !!tb._isOnToggle;
          }
          if (cur !== want) return 'verify_' + k + ':' + (want ? 'on' : 'off');
        }
      }
      for (const k of ['Easy', 'Normal', 'Hard', 'Extra', 'ExtraPlus', 'Hell']) {
        const tb = toggleOf(diffNode(p, k));
        if (!tb) return 'lost_' + k;
        const on = !!tb._isOnToggle;
        if (k === 'Extra' ? !on : on) return 'state_' + k;
      }
      // 点「修改」；沿用 click_text 的文本查找，比直接拿 popup.okButton 稳。
      function changeBtn(root) {
        let hit = null;
        walk(root, n => {
          if (!n.activeInHierarchy) return false;
          const t = String(labelOf(n) || '').replace(/\s+/g, '');
          if (!/^(修改|確定|确定)$/.test(t)) return false;
          let q = n;
          for (let i = 0; i < 8 && q; i++) {
            if (compOf(q, 'CommonButton')) { hit = q; return true; }
            q = q.parent;
          }
          return false;
        });
        return hit;
      }
      let ch = changeBtn(p) || findChildPath(p, 'ChangeButton');
      if (!ch) return 'no_change_btn';
      let cr = tapAny(ch);
      if (cr && String(cr).indexOf('fail') === 0) {
        const hit2 = findTextButton('^\\s*修\\s*改\\s*$');
        if (hit2) tapAny(hit2);
      }
      let t0 = Date.now();
      while (Date.now() - t0 < 1800) {
        if (!popup()) return 'ok';
        await sleep(60);
      }
      // 再补点一次（有些情况下第一次点击被动画吞掉）
      const hit = findTextButton('^\\s*修\\s*改\\s*$');
      if (hit) {
        tapAny(hit);
        t0 = Date.now();
        while (Date.now() - t0 < 1500) {
          if (!popup()) return 'ok';
          await sleep(60);
        }
      }
      return 'popup_still_open';
    },
    dismissEnded: function() {
      const pop = findActive('InformationPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'CloseButton');
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    rewardWarnState: function() {
      const pop = findActive('InformationPopup');
      if (!pop) return '';
      return infoPopupKind(pop) === 'reward_warn' ? 'reward_warn' : '';
    },
    dismissRewardWarn: function() {
      const pop = findActive('InformationPopup');
      if (!pop) return 'no_popup';
      if (infoPopupKind(pop) !== 'reward_warn') return 'not_reward_warn';
      const btn = findChildPath(pop, 'CloseButton') || findChildPath(pop, 'OKButton');
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    dismissInformation: function() {
      // 关闭当前任意 InformationPopup（房间满/进房失败/未知提示由上层先判断）
      const pop = findActive('InformationPopup');
      if (!pop) return 'no_popup';
      const btn = findChildPath(pop, 'CloseButton') || findChildPath(pop, 'OKButton');
      if (!btn) return 'no_btn';
      return tapAny(btn);
    },
    continueConfirmState: function() {
      const pop = findActive('RaidBattleContinueConfirmPopup');
      if (!pop) return {open: false};
      let btn = null;
      walk(pop, n => {
        if (!n || !n.activeInHierarchy) return false;
        if (n.name === 'rescueButton' && compOf(n, 'CommonButton')) { btn = n; return true; }
        return false;
      });
      const cb = btn ? compOf(btn, 'CommonButton') : null;
      return {
        open: true,
        rescueButton: !!btn,
        rescueInteractable: !!(cb && cb._N$interactable !== false),
        labels: collectLabels(pop, true).slice(0, 16)
      };
    },
    tapContinueRescue: function() {
      // 团灭确认弹窗里的红色「救 援」按钮（RaidBattleContinueConfirmPopup/rescueButton）。
      // 注意不能去点底层战斗界面的普通救援按钮或旧救援请求弹窗。
      const pop = findActive('RaidBattleContinueConfirmPopup');
      if (!pop) return 'no_popup';
      let btn = null;
      walk(pop, n => {
        if (!n || !n.activeInHierarchy) return false;
        if (n.name === 'rescueButton' && compOf(n, 'CommonButton')) { btn = n; return true; }
        return false;
      });
      if (!btn) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(btn);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    rescueRequestState: function() {
      const pop = findActive('RaidBattleRescueRequestPopup');
      if (!pop) return {open: false};
      let btn = null;
      walk(pop, n => {
        if (!n || !n.activeInHierarchy) return false;
        if (n.name === 'RequestButton') { btn = n; return true; }
        return false;
      });
      const cb = btn ? compOf(btn, 'CommonButton') : null;
      const labs = collectLabels(pop, true);
      return {
        open: true,
        requestButton: !!btn,
        requestInteractable: !!(cb && cb._N$interactable !== false),
        labels: labs.slice(0, 24)
      };
    },
    tapRescueRequestSend: function() {
      const pop = findActive('RaidBattleRescueRequestPopup');
      if (!pop) return 'no_popup';
      let btn = null;
      walk(pop, n => {
        if (!n || !n.activeInHierarchy) return false;
        if (n.name === 'RequestButton') { btn = n; return true; }
        return false;
      });
      if (!btn) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(btn);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    clickText: function(regex, limit) {
      const hit = findTextButton(regex);
      if (!hit) return 'no_hit';
      const cb = compOf(hit, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      const r = tapAny(hit);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
    textState: function(regex) {
      const hit = findTextButton(regex);
      if (!hit) return 'none';
      const cb = compOf(hit, 'CommonButton');
      if (cb && cb._N$interactable === false) return 'disabled';
      return 'enabled';
    },
    hasText: function(regex) {
      const re = new RegExp(regex, 'i');
      const arr = collectLabels(scene(), true);
      return arr.some(t => re.test(String(t).replace(/\s+/g, ' ')));
    },
    debugText: function(regex) {
      const re = new RegExp(regex, 'i');
      const out = [];
      function pathOf(n) {
        const parts = [];
        let p = n;
        while (p) { parts.unshift(p.name || '?'); p = p.parent; }
        return parts.join('/').slice(-160);
      }
      walk(scene(), n => {
        if (!n.activeInHierarchy) return false;
        const t = labelOf(n);
        if (!t || !re.test(t.replace(/\s+/g, ' '))) return false;
        let btn = null, btnClass = '', interact = null;
        let p = n;
        for (let k = 0; k < 12 && p; k++) {
          const cb = compOf(p, 'CommonButton');
          if (cb) { btn = p; btnClass = 'CommonButton'; interact = cb._N$interactable; break; }
          const lb = compOf(p, 'LabelButton');
          if (lb) { btn = p; btnClass = 'LabelButton'; break; }
          p = p.parent;
        }
        if (btn) {
          let ev = '';
          try {
            const cb = compOf(btn, 'CommonButton');
            ev = cb ? typeof cb.getTapEventFunc : '';
          } catch (e) {}
          out.push({text: String(t).slice(0, 60), path: pathOf(n), btn: pathOf(btn),
                    cls: btnClass, interact: interact, ev: ev});
        }
        return false;
      });
      return out;
    },
    activeDialogs: function() {
      // 15 分钟无响应时检查真正带按钮的活跃弹窗，避免把战斗飘字等特效节点当弹窗。
      const s = scene();
      if (!s) return [];
      const out = [];
      const skip = {QuestSortieDeckSelectWindow: 1, RaidAppearWindow: 1};
      function hasButton(root) {
        return !!walk(root, n => {
          if (!n.activeInHierarchy) return false;
          return !!(compOf(n, 'CommonButton') || compOf(n, 'LabelButton') ||
                    compOf(n, 'LongTapIntervalButton'));
        });
      }
      (function scan(n) {
        if (!n || !n.activeInHierarchy) return;
        const nm = String(n.name || '');
        if (!skip[nm] && /(Popup|Dialog|Modal|Window)$/i.test(nm) && hasButton(n)) {
          let labels = [];
          try { labels = collectLabels(n, true).map(x => String(x || '').trim()).filter(Boolean).slice(0, 12); } catch (e) {}
          out.push({name: nm, labels: labels});
          return;
        }
        if (n.children) for (let i = 0; i < n.children.length; i++) scan(n.children[i]);
      })(s);
      return out.slice(0, 20);
    },
    raidTabState: function(name) {
      return raidTabState(name);
    },
    tapRaidTab: function(name) {
      return tapRaidTabByName(name);
    },
    unconfirmedInfo: function() {
      const win = findActive('RaidAppearWindow');
      if (!win) return {win: false};
      const ov = findChildPath(win, 'RaidAppearOverviewLayer');
      let detail = false, notc = false, hist = false, confirm = false, interact = null;
      if (ov) {
        const dc = findChildPath(ov, 'DetailContent');
        const nc = findChildPath(ov, 'NotContent');
        const hc = findChildPath(ov, 'HistoryContent');
        notc = !!(nc && nc.activeInHierarchy);
        hist = !!(hc && hc.activeInHierarchy);
        detail = !!(dc && dc.activeInHierarchy);
        const btn = findChildPath(ov, 'DetailContent/Receive/ConfirmButton');
        confirm = !!(btn && btn.activeInHierarchy);
        if (confirm && btn) {
          const cb = compOf(btn, 'CommonButton');
          interact = cb ? cb._N$interactable : null;
        }
      }
      let items = 0;
      const ll = findChildPath(win, 'RaidAppearListLayer/ScrollList/Mask/Layout');
      if (ll) (ll.children || []).forEach(x => {
        if (x && x.name === 'EventRaidHistoryListItem' && x.activeInHierarchy) items++;
      });
      return {
        win: true,
        unconfirmedOn: raidTabState('UnconfirmedRaidTab') === 'on',
        appearingOn: raidTabState('AppearingRaidTab') === 'on',
        detail: detail, notc: notc, hist: hist, items: items,
        confirm: confirm, interact: interact
      };
    },
    tapUnconfirmedConfirm: function() {
      const win = findActive('RaidAppearWindow');
      if (!win) return 'no_win';
      const btn = findChildPath(win, 'RaidAppearOverviewLayer/DetailContent/Receive/ConfirmButton');
      if (!btn || !btn.activeInHierarchy) return 'no_btn';
      const cb = compOf(btn, 'CommonButton');
      if (!cb) return 'no_comp';
      if (cb._N$interactable === false) return 'disabled';
      const r = tapAny(btn);
      return (r && String(r).indexOf('fail') === 0) ? 'fail' : 'ok';
    },
  };
  if (!window.__hlfNetHooked) {
    window.__hlfNetHooked = true;
    if (!window.__hlfLastServerAt) window.__hlfLastServerAt = Date.now();
    const markNet = function() {
      try { window.__hlfLastServerAt = Date.now(); } catch (e) {}
    };
    try {
      const oSend = XMLHttpRequest.prototype.send;
      XMLHttpRequest.prototype.send = function() {
        try { this.addEventListener('loadend', markNet, {once: true}); } catch (e) {}
        return oSend.apply(this, arguments);
      };
    } catch (e) {}
    try {
      const oFetch = window.fetch;
      if (oFetch) {
        window.fetch = function() {
          const p = oFetch.apply(this, arguments);
          try {
            Promise.resolve(p).then(function(r) { markNet(); return r; },
                                  function(err) { throw err; });
          } catch (e) {}
          return p;
        };
      }
    } catch (e) {}
    try {
      const OWS = window.WebSocket;
      if (OWS) {
        const WrappedWS = function(url, protocols) {
          const ws = (protocols === undefined) ? new OWS(url) : new OWS(url, protocols);
          try {
            ws.addEventListener('open', markNet);
            ws.addEventListener('message', markNet);
          } catch (e) {}
          return ws;
        };
        WrappedWS.prototype = OWS.prototype;
        try { WrappedWS.CONNECTING = OWS.CONNECTING; WrappedWS.OPEN = OWS.OPEN;
              WrappedWS.CLOSING = OWS.CLOSING; WrappedWS.CLOSED = OWS.CLOSED; } catch (e) {}
        window.WebSocket = WrappedWS;
      }
    } catch (e) {}
  }
  window.__hlfUI = api;
  return 'helpers_ok';
})()
