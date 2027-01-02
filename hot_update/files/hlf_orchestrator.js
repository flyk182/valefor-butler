(function () {
  if (window.__hlfOrchestrator) return;
  window.__hlfOrchestrator = { version: '0.2.0' };

  const B = window.AndroidBridge || null;
  const UI = window.__hlfUI || null;
  const EXT = window.__hlfMobileExt || null;
  const sleep = ms => new Promise(r => setTimeout(r, ms));
  function engineReady() {
    try { return typeof cc !== 'undefined' && !!cc && !!cc.director && typeof cc.director.getScene === 'function'; }
    catch (e) { return false; }
  }

  function callNative(name, args) {
    try {
      const ab = window.AndroidBridge;
      if (ab && typeof ab[name] === 'function') {
        return ab[name].apply(ab, args || []);
      }
    } catch (e) {}
    try {
      if (window.parent && window.parent !== window) {
        window.parent.postMessage({ __hlfNativeCall: name, args: args || [] }, '*');
      }
    } catch (e) {}
    return null;
  }

  const BOSS_INFO = {
    '3000010': ['凯利凯翁', 'FireTab', 'ケーリュケイオン', 'Kerykeion'],
    '3000020': ['盖伯尔加', 'WaterTab', 'ゲイボルグ', 'Gae Bolg'],
    '3000030': ['格拉墨', 'WindTab', 'グラム', 'Gram'],
    '3000040': ['妙尔尼尔', 'ThunderTab', 'ミョルニル', 'Mjolnir'],
    '3000050': ['王者之剑', 'LightTab', 'エクスカリバー', 'Excalibur'],
    '3000060': ['阿达玛斯', 'DarkTab', 'アダマス', 'Adamas'],
    '3000770': ['哈萨纳克', 'ThunderTab', 'ハサナーク', 'Hasanark'],
    '3000220': ['利维亚', 'WaterTab', 'リヴァイア', 'Levia'],
    '3000230': ['罗威曼德', 'FireTab', 'ロヴィマンド', 'Rovimand'],
    '3000240': ['亚德米尔', 'DarkTab', 'アドミル', 'Admil'],
    '3000250': ['迪克昂', 'WindTab', 'ディクオン', 'Diquon'],
    '3000260': ['须左之里', 'LightTab', 'ススノリ', 'Susanori']
  };
  const DIFF_INFO = {
    Normal: ['label_NORMAL', 'NORMAL'],
    Hard: ['label_HARD', 'HARD'],
    Extra: ['label_EXTRA', 'EXTRA'],
    ExtraPlus: ['label_EXTRA+', 'EXTRA+'],
    Hell: ['label_HELL', 'HELL'],
    ULTRA: ['label_ULTRA', 'ULTRA']
  };
  const SCREEN_LABEL = {
    list: '团体战救援列表', result: '参赛者一览', score: '得分结算', loot: '战利品结算',
    ended: '提示：战斗已结束', reward_warn: '奖励条件提示', info: '提示弹窗', full: '人数已满',
    join_fail: '参战失败', confirm: '出击确认', team: '编队页', battle: '战斗中',
    loading: '加载中', summon: '团体战召唤', rp: '恢复RP弹窗', other: '其他界面',
    limit: '挑战次数不足', ap_popup: 'AP恢复弹窗', ap_qty: 'AP数量选择', rank: '评分结算',
    result_next: '关卡结算-前往下一页', result_loot: '关卡结算-再战', result_wait: '关卡结算过渡',
    title: '标题画面', home: '主页', error: '错误弹窗'
  };

  function log(msg, level) {
    const s = String(msg == null ? '' : msg);
    const lv = String(level || 'INFO');
    try { callNative('log', [lv, s]); } catch (e) {}
    try { console.log('[HLF]', lv, s); } catch (e) {}
  }
  function status(extra) {
    const obj = Object.assign({
      running: !!(state && state.running),
      mode: state ? state.mode : '',
      screen: state ? state.screen : '',
      rounds: state ? state.rounds : 0,
      statsTotal: mvpStats.total,
      statsMvp: mvpStats.mvp,
      statsSemi: mvpStats.semi,
      drinkEvent: drinkStats.event,
      drinkNormal: drinkStats.normal,
      version: window.__hlfOrchestrator.version
    }, extra || {});
    try { callNative('status', [JSON.stringify(obj)]); } catch (e) {}
  }
  function label(st) { return SCREEN_LABEL[st] || st; }

  let state = {
    running: false, mode: '', stop: false, screen: '', rounds: 0,
    config: null, startedAt: 0, lastNote: '', reconnecting: false, forceReconnect: false
  };
  const reconnectState = { active: false, lightStartedAt: 0, lastAttemptAt: 0, lastNoBtnLog: 0 };
  const mvpStats = { total: 0, mvp: 0, semi: 0 };
  const drinkStats = { event: 0, normal: 0 };
  const mvpSeen = {};

  function readMvpResult() {
    try {
      if (typeof cc === 'undefined' || !cc.director) return {ok:false, err:'no_cc'};
      var s = cc.director.getScene();
      if (!s) return {ok:false, err:'no_scene'};
      function cls(c){ try { return cc.js.getClassName(c); } catch(e) { return ''; } }
      function walkM(root, fn){
        var q = [root];
        while (q.length) {
          var n = q.shift();
          if (!n) continue;
          try { if (fn(n)) return n; } catch(e) {}
          if (n.children) for (var i = 0; i < n.children.length; i++) q.push(n.children[i]);
        }
        return null;
      }
      var endNode = walkM(s, function(n){
        return n.name === 'EventRaidBattleEndResult' || n.name === 'RaidBattleEndResult' ||
               n.name === 'RaidBattleResult';
      });
      if (!endNode) return {ok:false, err:'no_result'};
      var ec = null;
      var cs = endNode._components || [];
      for (var i = 0; i < cs.length; i++) {
        var cn = cls(cs[i]);
        if (cn === 'EventRaidBattleEndResult' || cn === 'RaidBattleEndResult' ||
            cn === 'RaidBattleResult') { ec = cs[i]; break; }
      }
      if (!ec) return {ok:false, err:'no_comp'};
      if (!ec._result) {
        var alt = walkM(s, function(n){
          var arr = n._components || [];
          for (var ai = 0; ai < arr.length; ai++) {
            var c = arr[ai];
            if (c && c._result && c._result.rewardUsers) { ec = c; return n; }
          }
          return null;
        });
        if (!alt || !ec._result) return {ok:false, err:'no_result'};
      }
      var res = ec._result;
      var user = res.user || {};
      var myCd = String(user.userCd || '');
      if (!myCd) return {ok:false, err:'no_self'};
      var rankings = (res.rewardUsers && res.rewardUsers.rankings) || [];
      if (!Array.isArray(rankings)) rankings = rankings.rankings || [];
      var my = null;
      for (var ri = 0; ri < rankings.length; ri++) {
        var u = rankings[ri] || {};
        if (String(u.userCd || '') === myCd) { my = u; break; }
      }
      if (!my) return {ok:false, err:'no_self'};
      var stageId = ec._stageId || res.stageId || '';
      var items = [];
      walkM(s, function(n){
        if (n.name === 'RaidAchieveUserListItem') items.push(n);
        return false;
      });
      var from = null, to = null;
      var marksFound = false, isMvp = false, isSemi = false;
      for (var ii = 0; ii < items.length; ii++) {
        var comps = items[ii]._components || [];
        for (var ci = 0; ci < comps.length; ci++) {
          var c = comps[ci];
          try {
            if (from === null && typeof c._getStageMaster === 'function') {
              var m = c._getStageMaster(stageId);
              if (m && typeof m.getFromSecondMvp === 'function') from = Number(m.getFromSecondMvp());
              if (m && typeof m.getToSecondMvp === 'function') to = Number(m.getToSecondMvp());
            }
          } catch(e) {}
          if (String(c._userCd || '') === myCd) {
            var marks = c.rankMarks || [];
            for (var mi = 0; mi < marks.length; mi++) {
              var mk = marks[mi];
              if (!mk) continue;
              if (mk.name === 'MvpMark') { marksFound = true; isMvp = !!mk.activeInHierarchy; }
              if (mk.name === 'SemiMvpMark') { marksFound = true; isSemi = !!mk.activeInHierarchy; }
            }
          }
        }
      }
      if (!marksFound && from !== null && to !== null) {
        var rank = Number(my.rank || 0);
        var point = Number(my.achievementPoint || 0);
        isMvp = rank > 0 && rank <= from - 1 && point > 0;
        isSemi = rank >= from && rank <= to && point > 0;
        marksFound = true;
      }
      if (!marksFound) {
        var ar = res.achieveRewards || {};
        isMvp = !!(ar.mvp && ar.mvp.length);
        isSemi = !!(ar.semiMvp && ar.semiMvp.length);
        marksFound = true;
      }
      var session = res.session || {};
      var key = String(session.sessionId || '');
      if (!key) key = String(session.raidCd || '');
      if (!key) key = myCd + ':' + String(stageId) + ':' + String(my.rank || '') + ':' + String(my.achievementPoint || '');
      return {ok:true, key:key, rank:my.rank || 0, point:my.achievementPoint || 0,
              isMvp:!!isMvp, isSemi:!!isSemi};
    } catch (e) {
      return {ok:false, err:String((e && e.message) || e)};
    }
  }

  async function captureMvpResult() {
    if (state.mode !== 'support' && state.mode !== 'selfhost') return;
    for (let attempt = 0; attempt < 2; attempt++) {
      let data = null;
      try { data = readMvpResult(); } catch (e) { data = {ok:false, err:stringifyErr(e)}; }
      if (data && data.ok) {
        const key = String(data.key || '');
        if (key && mvpSeen[key]) return;
        if (key) mvpSeen[key] = true;
        mvpStats.total++;
        if (data.isMvp) mvpStats.mvp++;
        if (data.isSemi) mvpStats.semi++;
        const tag = data.isMvp ? 'MVP' : (data.isSemi ? '准MVP' : '未上榜');
        log('MVP统计：本局 ' + tag + '（累计 ' + mvpStats.total + ' 场，MVP ' + mvpStats.mvp + '，准MVP ' + mvpStats.semi + '）');
        status();
        return;
      }
      if (attempt === 0 && data && (data.err === 'no_result' || data.err === 'no_scene' || data.err === 'no_cc')) {
        await sleep(120);
        continue;
      }
      return;
    }
  }

  function checkStop() {
    if (state.stop) throw new Error('__STOP__');
    if (state.reconnecting) throw new Error('__RECONNECT__');
  }
  function noteScreen(st) {
    if (!st) return;
    if (state.screen !== st) {
      state.screen = st;
      log('界面：' + label(st) + '（' + st + '）');
      status({ screen: st });
    }
  }
  function stringifyErr(e) { return String((e && e.message) || e || ''); }

  async function waitScreenChange(oldState, timeoutMs) {
    const t0 = Date.now();
    while (Date.now() - t0 < timeoutMs) {
      checkStop();
      try { UI.skipResultAnim(); } catch (e) {}
      const st = UI ? UI.screen() : '';
      if (st && st !== oldState) return st;
      await sleep(60);
    }
    return UI ? UI.screen() : '';
  }

  async function waitForScreenSet(targets, timeoutMs) {
    const t0 = Date.now();
    let last = '';
    while (Date.now() - t0 < timeoutMs) {
      checkStop();
      try { UI.skipResultAnim(); } catch (e) {}
      try { last = UI.screen(); } catch (e) { last = 'other'; }
      if (targets.indexOf(last) >= 0) return last;
      await sleep(70);
    }
    return last;
  }

  function classifyPopup(labels) {
    const txt = (labels || []).join(' ').replace(/\s+/g, ' ');
    if ((/AP/i.test(txt) && /(不足|足り|足ら)/.test(txt)) || /体力不足|体力が不足/.test(txt)) return 'ap';
    if ((/挑戦回数|挑战次数/.test(txt)) && /(不足|ない|ありません|0\/|上限)/.test(txt)) return 'limit';
    if (/回数が不足|回数不足/.test(txt)) return 'limit';
    return 'error';
  }

  async function battleLoop(rescue, modeLabel) {
    const t0 = Date.now();
    let rescueDone = !rescue;
    let lastNote = 0;
    let popupOpen = false;
    let lastRescueAction = 0;
    let winSkipLogged = false;
    const terminal = new Set(['result', 'score', 'loot', 'list', 'summon', 'ended', 'rp',
      'reward_warn', 'full', 'join_fail', 'info', 'confirm']);
    while (Date.now() - t0 < 900000) {
      checkStop();
      let pr = {};
      try { pr = (UI.battleProbe ? UI.battleProbe(true, true) : {}) || {}; } catch (e) { pr = {}; }
      const st = pr.screen || 'other';
      noteScreen(st);
      if (pr.skip === 'skip' && !winSkipLogged) {
        winSkipLogged = true;
        log('战斗胜利 WIN 画面 → 已触发屏幕跳过催加载');
      }
      if (st !== 'battle') {
        if (terminal.has(st)) return st;
        if (Date.now() - lastNote > 15000) {
          lastNote = Date.now();
          log(`${modeLabel}：战斗中等待界面变化（${Math.floor((Date.now() - t0) / 1000)}s）`);
        }
        await sleep(60);
        continue;
      }
      if (rescue && !rescueDone) {
        const cc = pr.continue || {};
        if (cc.open) {
          const now = Date.now();
          if (now - lastRescueAction >= 1200) {
            lastRescueAction = now;
            const r = UI.tapContinueRescue ? UI.tapContinueRescue() : 'no_helpers';
            if (r === 'ok') {
              log('队伍全灭 → 已点击团灭确认框里的红色「救援」');
              rescueDone = false;
              popupOpen = false;
            }
          }
          await sleep(80);
          continue;
        }
        const rs = pr.rescue || {};
        const labels = pr.labels || [];
        const js = labels.join(' ');
        const popup = !!rs.open || (/全员/.test(js) && /好友/.test(js)) || /ID复制/.test(js) || /救援委托|救援依頼/.test(js);
        if (popup) {
          if (!popupOpen) {
            popupOpen = true;
            log('救援弹窗已打开');
          }
          const now = Date.now();
          if (now - lastRescueAction >= 500) {
            lastRescueAction = now;
            let r = 'err';
            try {
              r = rs.open ? UI.tapRescueRequestSend() : UI.clickText('^\\s*救援委托\\s*$|^\\s*救援依頼\\s*$');
            } catch (e) { r = 'err:' + stringifyErr(e); }
            if (r === 'ok') {
              const waitUntil = Date.now() + 1500;
              let closed = false;
              while (Date.now() < waitUntil) {
                checkStop();
                let p2 = {};
                try { p2 = UI.battleProbe(true, false) || {}; } catch (e) { p2 = {}; }
                const rs2 = p2.rescue || {};
                const ls2 = (p2.labels || []).join(' ');
                const pop2 = !!rs2.open || (/全员/.test(ls2) && /好友/.test(ls2)) || /ID复制/.test(ls2) || /救援委托|救援依頼/.test(ls2);
                if (!pop2) { closed = true; break; }
                await sleep(50);
              }
              if (closed) {
                rescueDone = true;
                popupOpen = false;
                log('已点「救援委托」发送支援，弹窗已关闭');
              } else {
                log('已点「救援委托」但弹窗还没关闭，稍后重试', 'WARN');
              }
            } else if (r === 'disabled') {
              log('救援依頼按钮暂不可点（可能在冷却），等待恢复', 'WARN');
            }
          }
        } else if (labels.some(x => /^\s*救\s*援\s*$/.test(String(x)))) {
          const now = Date.now();
          if (now - lastRescueAction >= 350) {
            lastRescueAction = now;
            let r = 'err';
            try { r = UI.clickText('^\\s*救\\s*援\\s*$'); } catch (e) { r = 'err'; }
            if (r === 'disabled') {
              rescueDone = true;
              log('战斗中：「救援」已发过（按钮变灰）');
            } else if (r === 'ok') {
              log('战斗中：已点「救援」');
            }
          }
        }
      }
      await sleep(40);
    }
    throw new Error(modeLabel + '：战斗超过 15 分钟没有响应');
  }

  async function dismissSimple(st) {
    if (st === 'ended') { try { UI.dismissEnded(); } catch (e) {} return; }
    if (st === 'reward_warn') { try { UI.dismissRewardWarn(); } catch (e) {} return; }
    if (st === 'error') {
      if (reconnectApplies()) {
        let txt = '';
        try { txt = UI.errorPopup() || ''; } catch (e) {}
        if (txt && !isBenignError(txt)) return; // 交给掉线重连守护处理
      }
      try { UI.dismissErrorPopup(); } catch (e) {}
      return;
    }
    if (st === 'info' || st === 'full' || st === 'join_fail') {
      if (reconnectApplies()) {
        let dt = '';
        try { dt = readReconnectDialogs().map(d => d.text).join(' '); } catch (e) {}
        if (looksLightDisconnect(dt) || looksHeavyDisconnect(dt)) return; // 掉线弹窗交给守护处理，避免误点关闭
      }
      try {
        const r = UI.dismissInformation();
        if (r === 'no_popup' || r === 'no_btn' || String(r).indexOf('fail') === 0) {
          UI.clickText('^\\s*确\\s*认\\s*$|^\\s*確\\s*認\\s*$|^\\s*O\\s*K\\s*$|^\\s*好\\s*$');
        }
      } catch (e) {}
      return;
    }
    if (st === 'confirm') {
      try {
        const r = UI.closeStageDetail();
        if (r === 'no_popup' || r === 'no_btn' || String(r).indexOf('fail') === 0) {
          UI.clickText('^\\s*取\\s*消\\s*$|^\\s*关\\s*闭\\s*$|^\\s*返\\s*回\\s*$|^\\s*もどる\\s*$|^\\s*戻る\\s*$');
        }
      } catch (e) {}
      return;
    }
  }

  function normReconnectText(s) {
    return String(s == null ? '' : s).replace(/[\s\u3000]+/g, ' ').trim();
  }

  function reconnectBridgeEnabled() {
    try {
      const ab = window.AndroidBridge;
      if (ab && typeof ab.isReconnectEnabled === 'function') return !!ab.isReconnectEnabled();
    } catch (e) {}
    return false;
  }

  function reconnectApplies() {
    if (!UI || !state.running) return false;
    const m = state.mode;
    if (!(m === 'support' || m === 'selfhost' || m === 'pool_support' || m === 'pool_selfhost')) return false;
    return !!state.forceReconnect || reconnectBridgeEnabled();
  }

  function isBenignError(txt) {
    const t = normReconnectText(txt);
    if (!t) return false;
    if (/(AP|体力|スタミナ|挑战次数|挑戦回数|回数)/i.test(t) && /(不足|足り|ありません|ない|上限)/.test(t)) return true;
    if (/(人数已满|满员|満員|上限に達)/.test(t)) return true;
    return false;
  }

  function looksLightDisconnect(txt) {
    const t = normReconnectText(txt);
    if (!t) return false;
    if (/(重新开始|重新開啟|重新開始|再起動|リトライ|もう一度)/.test(t)
        && /(网路|網路|网络|通信|接続|サーバー|タイムアウト|セッション|エラー|错误|錯誤)/.test(t)) return true;
    return /(网路发生错误|網路發生錯誤|网络发生错误|网络错误|网络连接错误|網路連接錯誤|ネットワークエラー|通信エラー|通信に失敗|接続エラー|サーバーに接続|服务器连接失败)/.test(t);
  }

  function looksHeavyDisconnect(txt) {
    const t = normReconnectText(txt);
    if (!t) return false;
    return /(认证失败|認証失敗|認證失敗|系统错误|系統錯誤|システムエラー|资料不一致|資料不一致|データ不整合|连线环境|連線環境|通信環境|连线已中断|連線已中斷|连线中断|連線中斷|接続が切れ|接続が切断|通信が切断|時刻切れ|タイムアウト|セッション切れ|サーバーエラー|服务器错误|伺服器錯誤|予期せぬエラー|unexpected error)/i.test(t);
  }

  function clickRestartButton() {
    const RX = '^[\\s\\u3000]*重[\\s\\u3000]*新[\\s\\u3000]*开[\\s\\u3000]*始[\\s\\u3000]*$'
      + '|^[\\s\\u3000]*重[\\s\\u3000]*新[\\s\\u3000]*開[\\s\\u3000]*始[\\s\\u3000]*$'
      + '|^[\\s\\u3000]*再[\\s\\u3000]*起[\\s\\u3000]*動[\\s\\u3000]*$'
      + '|^[\\s\\u3000]*リ[\\s\\u3000]*ト[\\s\\u3000]*ラ[\\s\\u3000]*イ[\\s\\u3000]*$'
      + '|^[\\s\\u3000]*も[\\s\\u3000]*う[\\s\\u3000]*一[\\s\\u3000]*度[\\s\\u3000]*試[\\s\\u3000]*す[\\s\\u3000]*$';
    try { return String(UI.clickText(RX) || 'no_hit'); } catch (e) { return 'err'; }
  }

  function readReconnectDialogs() {
    let texts = [];
    try {
      const ds = UI.activeDialogs() || [];
      for (let i = 0; i < ds.length; i++) {
        const labels = (ds[i] && ds[i].labels) || [];
        const one = normReconnectText(labels.join(' '));
        if (one) texts.push({ name: String(ds[i].name || ''), text: one });
      }
    } catch (e) {}
    return texts;
  }

  async function triggerHeavyReconnect(reason) {
    if (state.reconnecting) return;
    state.reconnecting = true;
    reconnectState.active = false;
    const clean = normReconnectText(reason || '检测到重度掉线').slice(0, 100);
    log('掉线重连：' + clean + ' → 刷新页面并自动继续当前任务', 'WARN');
    // 立即通知原生层置位并刷新，避免模式循环先上报 running=false 导致原生层来不及接管
    try {
      callNative('reconnectReload', [clean]);
    } catch (e) {
      state.reconnecting = false;
      log('掉线重连：请求刷新失败：' + stringifyErr(e), 'ERR');
    }
  }

  async function reconnectWatchdog() {
    let announced = false;
    let tick = 0;
    while (state.running && !state.reconnecting) {
      if (state.stop) break;
      try {
        if (!reconnectApplies()) {
          reconnectState.active = false;
          await sleep(1000);
          continue;
        }
        if (!announced) {
          announced = true;
          log('掉线重连：守护已开启（团体战/共斗、无限池/降临战）');
        }
        tick++;
        let errText = '';
        try { errText = normReconnectText(UI.errorPopup() || ''); } catch (e) {}
        let dialogTexts = [];
        if (!errText || tick % 2 === 0) {
          dialogTexts = readReconnectDialogs();
        }
        const dialogJoined = normReconnectText(dialogTexts.map(d => d.text).join(' '));
        const allText = normReconnectText(errText + ' ' + dialogJoined);

        // 轻度掉线：只点「重新开始」，等待最多 60 秒
        if (looksLightDisconnect(allText)) {
          const now = Date.now();
          if (!reconnectState.active) {
            reconnectState.active = true;
            reconnectState.lightStartedAt = now;
            reconnectState.lastAttemptAt = 0;
            reconnectState.lastNoBtnLog = 0;
            log('掉线重连：检测到轻度掉线（网络错误）→ 尝试点击「重新开始」', 'WARN');
          }
          if (now - reconnectState.lightStartedAt > 60000) {
            reconnectState.active = false;
            await triggerHeavyReconnect('轻度掉线超过 60 秒未恢复');
            return;
          }
          if (now - reconnectState.lastAttemptAt >= 2500) {
            reconnectState.lastAttemptAt = now;
            const r = clickRestartButton();
            if (r === 'ok') {
              log('掉线重连：已点击「重新开始」，等待恢复…');
            } else if (now - reconnectState.lastNoBtnLog >= 12000) {
              reconnectState.lastNoBtnLog = now;
              log('掉线重连：当前弹窗未找到可点的「重新开始」节点，继续等待；60 秒未恢复将改为刷新页面', 'WARN');
            }
          }
          await sleep(500);
          continue;
        }

        // 重度掉线：错误弹窗（非 AP/次数等普通提示）或命中掉线文案
        let heavyReason = '';
        if (looksHeavyDisconnect(allText)) heavyReason = errText || dialogJoined;
        else if (errText && !isBenignError(errText)) heavyReason = errText;
        if (heavyReason) {
          await triggerHeavyReconnect(heavyReason);
          return;
        }

        // 轻度弹窗消失：恢复正常流程
        if (reconnectState.active) {
          const stillBad = !!errText || dialogTexts.some(d => looksLightDisconnect(d.text) || looksHeavyDisconnect(d.text));
          if (!stillBad) {
            reconnectState.active = false;
            log('掉线重连：轻度掉线已恢复，继续当前任务', 'OK');
          }
        }

        // 服务器超过 5 分钟没有任何响应，按重度掉线处理
        if (tick % 4 === 0) {
          let idle = -1;
          try { idle = UI.serverIdle ? UI.serverIdle() : -1; } catch (e) { idle = -1; }
          if (idle > 300 && !errText) {
            await triggerHeavyReconnect('服务器超过 5 分钟无响应');
            return;
          }
        }
      } catch (e) {
        log('掉线重连：守护检查异常：' + stringifyErr(e), 'WARN');
      }
      await sleep(500);
    }
  }

  async function handleResultToRaidList(timeoutMs, preferHomeRaid) {
    preferHomeRaid = !!preferHomeRaid;
    const deadline = Date.now() + (timeoutMs || 180000);
    let lastLoadingSkip = 0;
    let resultSkipLogged = false;
    while (Date.now() < deadline) {
      checkStop();
      // 团体战结算页（得分/道具翻牌）的 screenButton 跳过回调在 score/loot 状态也要触发，
      // 不能只在 loading/other 才催加载，否则结算动画会一直等。
      let sk = 'none';
      try { sk = UI.skipResultAnim(); } catch (e) {}
      if (sk === 'skip' && !resultSkipLogged) {
        resultSkipLogged = true;
        log('团体战结算页 → 已触发屏幕跳过催加载');
      }
      let st = UI.screen();
      noteScreen(st);
      if (st === 'list') return true;
      if (st === 'summon') return false;
      if (st === 'result') {
        await captureMvpResult();
        let r = 'err';
        try { r = UI.tapRaidResultClose(); } catch (e) { r = 'err'; }
        if (r !== 'ok') {
          try { UI.clickText('^\\s*確\\s*認\\s*$|^\\s*确\\s*认\\s*$'); } catch (e) {}
        }
        await waitScreenChange('result', 4000);
        continue;
      }
      if (st === 'score') {
        let e = { open: false };
        try { e = UI.raidEndState() || { open: false }; } catch (ee) {}
        if (e.open) {
          let r = 'err';
          try { r = UI.tapRaidEndNext(); } catch (ee) { r = 'err'; }
          if (String(r).indexOf('not_ready') === 0) {
            try { UI.skipResultAnim(); } catch (ee) {}
            await sleep(120);
          } else {
            await sleep(180);
          }
        } else {
          let r = 'err';
          try { r = UI.clickText('前往下一页|前往下一頁|次のページ'); } catch (ee) { r = 'err'; }
          await sleep(180);
        }
        continue;
      }
      if (st === 'loot') {
        let e = { open: false };
        try { e = UI.raidEndState() || { open: false }; } catch (ee) {}
        if (e.open) {
          let r = 'err';
          try { r = UI.tapRaidEndNext(); } catch (ee) { r = 'err'; }
          if (String(r).indexOf('not_ready') === 0) {
            try { UI.skipResultAnim(); } catch (ee) {}
            await sleep(120);
          } else {
            await sleep(250);
          }
        } else {
          let r = 'no_hit';
          try {
            r = UI.tapLootToRaid(preferHomeRaid);
            if (!preferHomeRaid && r !== 'ok') {
              // 无限池模式优先「前往团体战」；若当前实际是常驻结算页，再回退「前往团体战一览」。
              const r2 = UI.tapLootToRaid(true);
              if (r2 === 'ok') r = 'ok';
            }
          } catch (ee) { r = 'err'; }
          if (r !== 'ok') {
            const homeRe = '^\\s*前\\s*往\\s*团\\s*体\\s*战\\s*一\\s*览\\s*(?:>>|››|»)?\\s*$|' +
                           '^\\s*前\\s*往\\s*團\\s*體\\s*戰\\s*一\\s*覽\\s*(?:>>|››|»)?\\s*$';
            const poolRe = '^\\s*前\\s*往\\s*团\\s*体\\s*战\\s*(?:>>|››|»)?\\s*$|' +
                           '^\\s*前\\s*往\\s*團\\s*體\\s*戰\\s*(?:>>|››|»)?\\s*$|' +
                           '^\\s*団\\s*体\\s*戦\\s*へ';
            try {
              const cr = UI.clickText(preferHomeRaid ? homeRe : poolRe);
              if (!preferHomeRaid && cr !== 'ok') {
                try { UI.clickText(homeRe); } catch (ee) {}
              }
            } catch (ee) {}
          }
          await sleep(220);
        }
        continue;
      }
      if (st === 'ended' || st === 'reward_warn' || st === 'info' || st === 'full' || st === 'join_fail' || st === 'error' || st === 'confirm') {
        await dismissSimple(st);
        await sleep(220);
        continue;
      }
      if (st === 'loading' || st === 'other' || st === 'battle') {
        const now = Date.now();
        if (now - lastLoadingSkip >= 220) {
          lastLoadingSkip = now;
          try { UI.skipResultAnim(); } catch (e) {}
        }
        await sleep(80);
        continue;
      }
      await sleep(150);
    }
    return false;
  }

  async function recoverToRaidList(reason, opts) {
    opts = opts || {};
    const teamIsReady = !!opts.teamIsReady;
    const preferHomeRaid = !!opts.preferHomeRaid;
    const deadline = Date.now() + 180000;
    let lastNote = '';
    log('界面归位（' + reason + '）→ 目标：团体战救援列表', 'WARN');
    while (Date.now() < deadline) {
      checkStop();
      try { UI.skipResultAnim(); } catch (e) {}
      if (EXT && EXT.summonState && EXT.summonState().open) {
        try { UI.leaveSummonToRaidList(); } catch (e) {}
        await sleep(800);
        continue;
      }
      let st = 'other';
      try { st = UI.screen(); } catch (e) { st = 'other'; }
      noteScreen(st);
      if (st === 'list') return 'list';
      if (st === 'resume') {
        let r = 'err';
        try { r = UI.tapResumeBattle(); } catch (e) { r = 'err:' + stringifyErr(e); }
        const rn = 'resume/重启:' + r;
        if (rn !== lastNote) {
          lastNote = rn;
          log('界面归位：检测到「有出击中的战斗，要重启战斗吗？」→ 点「重启」：' + r, 'WARN');
        }
        await sleep(600);
        continue;
      }
      if (st === 'battle') {
        log('界面归位途中已回到战斗 → 交回主流程继续当前战斗', 'OK');
        return 'battle';
      }
      if (st === 'team') {
        // 参战/确认弹窗转场较慢时，归位途中可能已经落到编队页。
        // 团体战支援里这说明房间已经进成功，不能退回列表丢掉房间，交回主流程直接点「出击」。
        if (teamIsReady) {
          log('界面归位途中已到编队页 → 交回主流程继续出击', 'OK');
          return 'team';
        }
        let r = 'err';
        try { r = UI.clickText('^\\s*もどる\\s*$|^\\s*戻る\\s*$|^\\s*返\\s*回\\s*$'); } catch (e) { r = 'err'; }
        const teamNote = 'team/返回:' + r;
        if (teamNote !== lastNote) {
          lastNote = teamNote;
          log('界面归位：编队页 → 点「返回」回团体战救援列表：' + r, 'WARN');
        }
        await sleep(700);
        continue;
      }
      if (st === 'result' || st === 'score' || st === 'loot' || st === 'ended' ||
          st === 'reward_warn' || st === 'info' || st === 'full' || st === 'join_fail' ||
          st === 'error' || st === 'confirm') {
        if (st === 'result' || st === 'score' || st === 'loot') {
          if (await handleResultToRaidList(60000, preferHomeRaid)) return true;
          continue;
        }
        await dismissSimple(st);
        await sleep(250);
        continue;
      }
      if (st === 'rp') {
        try {
          if (UI.closeBPPopup() === 'no_popup') UI.dismissInformation();
        } catch (e) {}
        await sleep(250);
        continue;
      }
      if (st === 'loading') { await sleep(250); continue; }
      try {
        if (UI.homePresent && UI.homePresent()) {
          const r = UI.tapHomeRaid();
          log('主页 → 点团体战入口：' + r);
          await sleep(1000);
          continue;
        }
      } catch (e) {}
      try {
        if (UI.tapTitleScreen && UI.tapTitleScreen() === 'ok') {
          log('标题画面 → 点画面进入');
          await sleep(1200);
          continue;
        }
      } catch (e) {}
      let dnames = [];
      try { dnames = (UI.activeDialogs() || []).map(d => String(d.name || '')); } catch (e) {}
      if (dnames.indexOf('InformationPopup') >= 0) {
        let skipInfo = false;
        if (reconnectApplies()) {
          try {
            const dt = readReconnectDialogs().map(d => d.text).join(' ');
            skipInfo = looksLightDisconnect(dt) || looksHeavyDisconnect(dt);
          } catch (e) {}
        }
        if (!skipInfo) { try { UI.dismissInformation(); } catch (e) {} }
        await sleep(250);
        continue;
      }
      if (dnames.indexOf('ErrorPopup') >= 0) {
        let skipDismiss = false;
        if (reconnectApplies()) {
          try { const t = UI.errorPopup() || ''; skipDismiss = !!t && !isBenignError(t); } catch (e) {}
        }
        if (!skipDismiss) { try { UI.dismissErrorPopup(); } catch (e) {} }
        await sleep(250);
        continue;
      }
      const note = st + '/' + dnames.join('/');
      if (note !== lastNote) {
        lastNote = note;
        log('归位等待中：当前 ' + note, 'WARN');
      }
      await sleep(350);
    }
    log('界面归位超时，未能回到团体战救援列表', 'WARN');
    return false;
  }

  // ---------------- 团体战自动喝 RP 药（只走桥接口，绝不点原神石） ----------------
  async function waitBpQtyInfo(timeoutMs) {
    const until = Date.now() + timeoutMs;
    while (Date.now() < until) {
      checkStop();
      let info = null;
      try { info = UI.bpQtyInfo ? UI.bpQtyInfo() : null; } catch (e) { info = null; }
      if (info && !info.err) return info;
      await sleep(110);
    }
    return null;
  }

  async function tryCloseBpPopup() {
    try { if (UI.bpItems && (UI.bpItems() || []).length) UI.closeBPPopup(); } catch (e) {}
    await sleep(350);
  }

  async function autoDrinkRp(scope, targetRp) {
    const mode = String(scope) === 'all' ? 'all' : 'event_only';
    let items = [];
    for (let t = 0; t < 5; t++) {
      try { items = (UI.bpItems && UI.bpItems()) || []; } catch (e) { items = []; }
      if (items.length) break;
      await sleep(300);
    }
    if (!items.length) {
      log('自动喝药：恢复RP弹窗里没读到药水列表，停止', 'WARN');
      try { UI.closeBPPopup(); } catch (e) {}
      await sleep(300);
      return false;
    }
    const usable = (items || []).filter(it => it && it.usable &&
      (it.kind === 'event' || it.kind === 'normal') &&
      (it.count == null || Number(it.count) > 0));
    let pick = null;
    if (usable.length) {
      if (mode === 'event_only') {
        pick = usable.find(it => it.kind === 'event') || null;
      } else {
        pick = usable.find(it => it.kind === 'event') || usable.find(it => it.kind === 'normal') || null;
      }
    }
    if (!pick) {
      log(mode === 'event_only'
        ? '自动喝药停止：只喝活动药，活动药已经用完了（不会喝普通药）'
        : '自动喝药停止：没有可用的活动药/普通药（绝不使用原神石）', 'WARN');
      try { UI.closeBPPopup(); } catch (e) {}
      await sleep(350);
      return false;
    }
    log('恢复RP弹窗 → 自动喝药：' + (pick.kind === 'event' ? '活动药' : '普通药') +
      '「' + (pick.name || '') + '」×' + (pick.count == null ? '?' : pick.count));
    let r = 'err';
    try { r = UI.clickBpItem(pick.index, pick.kind); } catch (e) { r = 'err:' + stringifyErr(e); }
    if (r !== 'ok') {
      log('自动喝药：点「使用」失败：' + r, 'WARN');
      return false;
    }
    const info = await waitBpQtyInfo(4000);
    if (!info) {
      log('自动喝药：没等到数量确认页，停止', 'WARN');
      return false;
    }
    if (info.kind === 'gem' || /原神石|げんしんせき|ジェム/.test(String(info.itemName || ''))) {
      try { UI.cancelBPQty(); } catch (e) {}
      log('自动喝药：数量确认页出现原神石，已取消并停止（安全保护）', 'STOP');
      return false;
    }
    if (info.kind !== 'event' && info.kind !== 'normal') {
      try { UI.cancelBPQty(); } catch (e) {}
      log('自动喝药：数量确认页出现非活动药/普通药（' + (info.itemName || '?') + '），已取消并停止', 'WARN');
      return false;
    }
    let qty = Number(info.count);
    let lastGreen = Number(info.rpAfter);
    const before = Number(info.rpBefore);
    if (!isFinite(qty) || !isFinite(lastGreen) || !isFinite(before)) {
      log('自动喝药：数量确认页关键数字不完整，已停止（不会瞎点回复）', 'WARN');
      return false;
    }
    const target = Math.max(20, Number(targetRp) || 100);
    let cur = info;
    let stuck = 0;
    for (let i = 0; i < 25; i++) {
      if (lastGreen >= target) break;
      let ar = 'err';
      try { ar = UI.bpQtyAdd(); } catch (e) { ar = 'err:' + stringifyErr(e); }
      if (ar === 'disabled') break;
      if (ar !== 'ok') {
        log('自动喝药：点「＋」失败：' + ar, 'WARN');
        return false;
      }
      let nxt = null;
      const chd = Date.now() + 2500;
      while (Date.now() < chd) {
        checkStop();
        await sleep(90);
        try { nxt = UI.bpQtyInfo(); } catch (e) { nxt = null; }
        if (nxt && !nxt.err && (Number(nxt.count) !== qty || Number(nxt.rpAfter) !== lastGreen)) break;
      }
      if (!nxt || nxt.err) {
        log('自动喝药：点了「＋」后读不到数量确认页，停止', 'WARN');
        return false;
      }
      const nq = Number(nxt.count);
      if (isFinite(nq) && nq <= qty) {
        stuck++;
        if (stuck >= 2) {
          cur = nxt;
          qty = nq;
          lastGreen = Number(nxt.rpAfter);
          break;
        }
      } else {
        stuck = 0;
      }
      cur = nxt;
      qty = Number(cur.count);
      lastGreen = Number(cur.rpAfter);
    }
    if (!isFinite(qty) || !isFinite(lastGreen)) {
      log('自动喝药：数量确认页数字不完整，停止', 'WARN');
      return false;
    }
    log('自动喝药：预计回复后 RP ' + lastGreen + '，数量 ' + qty + ' 瓶 → 点「回复」');
    let tr = 'err';
    try { tr = UI.tapBPRecovery(); } catch (e) { tr = 'err:' + stringifyErr(e); }
    if (tr !== 'ok') {
      log('自动喝药：点「回复」失败：' + tr, 'WARN');
      return false;
    }
    let closed = false;
    const cd = Date.now() + 10000;
    while (Date.now() < cd) {
      await sleep(130);
      try {
        const q = UI.bpQtyInfo ? UI.bpQtyInfo() : {err: 'no_popup'};
        if (!q || q.err === 'no_popup') { closed = true; break; }
      } catch (e) { closed = true; break; }
    }
    if (!closed) {
      log('自动喝药：点「回复」后数量确认页 10 秒没关闭，停止（避免重复吃药）', 'WARN');
      return false;
    }
    let reached = false;
    const rd = Date.now() + 6000;
    while (Date.now() < rd) {
      try {
        const bp = UI.getBP ? (UI.getBP() || {}) : {};
        if (bp.value != null && Number(bp.value) >= lastGreen) { reached = true; break; }
      } catch (e) {}
      await sleep(150);
    }
    if (!reached) {
      log('自动喝药：6 秒内顶部 RP 还没到预计值 ' + lastGreen + '，停止', 'WARN');
      return false;
    }
    log('自动喝药完成：' + (info.kind === 'event' ? '活动药' : '普通药') + ' ' + qty +
      ' 瓶，回复 ' + (lastGreen - before) + ' RP（当前 ' + lastGreen + '）', 'OK');
    if (info.kind === 'event') drinkStats.event += qty;
    else drinkStats.normal += qty;
    status();
    await sleep(650);
    await tryCloseBpPopup();
    return true;
  }

  // ---------------- 无限池/降临战公用 ----------------
  async function ensureExtraFilter(tag) {
    let last = '';
    for (let attempt = 1; attempt <= 3; attempt++) {
      checkStop();
      let r = 'err';
      try { r = await UI.setRaidFilterExtra(); } catch (e) { r = 'err:' + stringifyErr(e); }
      if (r === 'ok') {
        const until = Date.now() + 4500;
        while (Date.now() < until) {
          checkStop();
          let rooms = [];
          try { rooms = UI.raidRooms() || []; } catch (e) { rooms = []; }
          if (rooms.length && rooms.every(x => String(x.difficulty || '').toUpperCase() === 'EXTRA')) {
            log(tag + '：筛选已切换为仅 EXTRA（EXTRA+ 保持关闭）', 'OK');
            return true;
          }
          if (rooms.length && rooms.some(x => String(x.difficulty || '').toUpperCase() !== 'EXTRA')) {
            await sleep(140);
            continue;
          }
          await sleep(120);
        }
        let rooms2 = [];
        try { rooms2 = UI.raidRooms() || []; } catch (e) { rooms2 = []; }
        if (!rooms2.length || rooms2.every(x => String(x.difficulty || '').toUpperCase() === 'EXTRA')) {
          log(tag + '：筛选已切换为仅 EXTRA（当前列表暂无房间，等待刷新）', 'OK');
          return true;
        }
        last = '列表仍是旧难度';
      } else {
        last = String(r);
      }
      log(tag + '：切换 EXTRA 筛选第 ' + attempt + ' 次未完成（' + last + '），重试', 'WARN');
      try { UI.clickText('^\\s*取\\s*消\\s*$'); } catch (e) {}
      await sleep(350);
    }
    return false;
  }

  async function poolRefillRp(enabled, scope, low, high, force, needed) {
    if (!enabled) return { ok: false, off: true };
    const lowRp = Math.max(20, Number(low) || 20);
    const highRp = Math.max(lowRp, Number(high) || 100, Number(needed) || 0);
    let info = {};
    try { info = UI.getBP() || {}; } catch (e) { info = {}; }
    let val = info.value == null ? null : Number(info.value);
    let st = 'other';
    try { st = UI.screen(); } catch (e) { st = 'other'; }
    if (!force && st !== 'rp' && (val == null || val >= lowRp)) {
      return { ok: true, skipped: true, val: val };
    }
    if (st !== 'rp' && val != null && val >= highRp) {
      return { ok: true, skipped: true, val: val };
    }
    if (val != null && val < lowRp) {
      log('无限池支援：当前 RP ' + val + ' ＜ 下限 ' + lowRp + ' → 自动恢复 RP 到 ≥' + highRp);
    }
    for (let attempt = 1; attempt <= 4; attempt++) {
      checkStop();
      try { st = UI.screen(); } catch (e) { st = 'other'; }
      if (st !== 'rp') {
        if (val != null && val >= highRp) break;
        let r = 'err';
        try { r = UI.tapAddBP(); } catch (e) { r = 'err'; }
        if (r !== 'ok') {
          log('无限池支援：打开恢复RP弹窗失败（' + r + '）', 'WARN');
          return { ok: false, val: val };
        }
        let got = false;
        const until = Date.now() + 3000;
        while (Date.now() < until) {
          checkStop();
          await sleep(80);
          try { if (UI.screen() === 'rp') { got = true; break; } } catch (e) {}
        }
        if (!got) {
          log('无限池支援：没等到恢复RP弹窗', 'WARN');
          return { ok: false, val: val };
        }
      }
      await sleep(350);
      const before = val;
      let drank = false;
      try { drank = await autoDrinkRp(scope, highRp); } catch (e) { drank = false; }
      if (!drank) return { ok: false, drinkFailed: true, val: val };
      let nv = null;
      const wd = Date.now() + 5000;
      while (Date.now() < wd) {
        checkStop();
        await sleep(150);
        try {
          const b = UI.getBP() || {};
          if (b.value != null) nv = Number(b.value);
        } catch (e) {}
        let s2 = 'rp';
        try { s2 = UI.screen(); } catch (e) { s2 = 'rp'; }
        if (s2 !== 'rp' && nv != null && (before == null || nv > before)) break;
      }
      log('无限池支援：RP 恢复结果 ' + before + ' → ' + nv + '（当前 ' + label(UI.screen()) + '）');
      val = nv;
      if (val != null && val >= highRp) break;
      if (nv == null || before == null || nv <= before) break;
      try {
        if (UI.screen() === 'rp') {
          try { UI.closeBPPopup(); } catch (e) {}
          await sleep(250);
        }
      } catch (e) {}
    }
    return { ok: true, val: val };
  }

  function poolShortfallReason() {
    let labels = [];
    try { labels = UI.activeLabels(80) || []; } catch (e) { labels = []; }
    const txt = labels.join('').replace(/\s+/g, '');
    const m = txt.match(/挑战次数不足|挑戰次數不足|挑戦回数[^。！？]{0,12}不足|(?:召唤镜|召喚鏡|召唤鏡)[^。！？]{0,24}不足|不足[^。！？]{0,18}[，,]?(?:无法|無法)(?:再战|再戰|再次战斗|再次戰鬥)|不足[^。！？]{0,18}再戦(?:でき|はでき)/);
    if (!m) return '';
    return String(m[0] || '').replace(/[，,。\s]+$/g, '').slice(0, 60) || '道具不足，无法再战';
  }

  // ---------------- 团体战支援 ----------------
  async function runSupport(cfg) {
    const rawMaxPeople = Number(cfg.maxPeople == null ? 3 : cfg.maxPeople);
    const maxPeople = isFinite(rawMaxPeople) ? Math.max(1, Math.min(99, Math.floor(rawMaxPeople))) : 3;
    const threshold = maxPeople + 1;
    let hpLimit = null;
    if (cfg.minHpPct !== undefined && cfg.minHpPct !== null && cfg.minHpPct !== '') {
      const hv = Number(cfg.minHpPct);
      if (isFinite(hv)) hpLimit = Math.max(1, Math.min(100, hv));
    }
    const poolMode = !!cfg.poolSupport;
    const extraOnly = !!cfg.extraOnly;
    const fallbackExtra = poolMode && !!cfg.fallbackExtra && !extraOnly;
    const lowRp = Math.max(20, Number(cfg.lowRp) || 20);
    const highRp = Math.max(lowRp, Number(cfg.highRp) || 100);
    const manualFilter = poolMode ? true : !!cfg.manualFilter;
    const autoDrink = !!cfg.autoDrink;
    const drinkScope = String(cfg.drinkScope || 'event_only') === 'all' ? 'all' : 'event_only';
    let extraMode = extraOnly;
    let extraFilterDone = extraOnly;
    let extraRpStreak = 0;
    let noRoomSince = 0;
    let pendingCost = 0;
    let reconnectResumePending = !!cfg._resumeAfterReconnect;
    let reconnectResumeAttempts = 0;
    const tag = extraMode ? 'EXTRA支援' : (poolMode ? '无限池支援' : '团体战支援');
    const maxRounds = Math.max(0, Math.floor(Number(cfg.maxRounds) || 0));
    const reachedRoundLimit = function () {
      if (maxRounds > 0 && state.rounds >= maxRounds) {
        log(tag + '：达到本次场数上限 ' + maxRounds + ' 场，停止', 'OK');
        return true;
      }
      return false;
    };
    const switchToExtra = async function (reason) {
      if (extraMode) return true;
      if (!fallbackExtra) return false;
      log(tag + '：' + reason + ' → 切换为仅 EXTRA 筛选，改刷 0 消耗 EXTRA 支援', 'OK');
      state.forceReconnect = true;
      if (!(await recoverToRaidList(tag, { preferHomeRaid: false }))) throw new Error(tag + '：转 EXTRA 时无法回到团体战救援列表');
      if (!(await ensureExtraFilter(tag))) throw new Error(tag + '：无法把筛选切换为仅 EXTRA');
      extraMode = true;
      extraFilterDone = true;
      extraRpStreak = 0;
      noRoomSince = 0;
      return true;
    };
    const onRpPopup = async function () {
      if (poolMode && extraMode) {
        extraRpStreak++;
        log('EXTRA支援：0 消耗房间仍弹出恢复RP（第 ' + extraRpStreak + ' 次）→ 关闭后重试', 'WARN');
        try { UI.closeBPPopup(); } catch (e) {}
        if (extraRpStreak >= 3) throw new Error('EXTRA支援：连续出现恢复RP弹窗，已停止（避免误耗体力）');
        await sleep(350);
        return true;
      }
      if (!autoDrink) {
        if (poolMode && fallbackExtra && !extraMode) {
          try { UI.closeBPPopup(); } catch (e) {}
          await sleep(200);
          if (await switchToExtra('体力用完且未开启自动喝药')) return true;
        }
        log('遇到恢复 RP 弹窗；未开启自动喝药，停止', 'STOP');
        return false;
      }
      const targetRp = poolMode ? Math.max(highRp, pendingCost || 0) : 100;
      if (await autoDrinkRp(drinkScope, targetRp)) { if (poolMode) pendingCost = 0; return true; }
      if (poolMode && fallbackExtra && !extraMode) {
        try { UI.closeBPPopup(); } catch (e) {}
        await sleep(250);
        if (await switchToExtra('体力药已用完，无法继续补给 RP')) return true;
      }
      log('自动喝药未能继续 → 停止', 'STOP');
      return false;
    };
    const rawFilter = cfg.filter && typeof cfg.filter === 'object' ? cfg.filter : null;
    const diffs = manualFilter ? [] : ((rawFilter && Array.isArray(rawFilter.difficulties) && rawFilter.difficulties.length)
      ? rawFilter.difficulties
      : (Array.isArray(cfg.difficulties) && cfg.difficulties.length ? cfg.difficulties : ['Hell', 'ULTRA']));
    const diffUpper = diffs.map(x => String(x || '').toUpperCase());
    const allBosses = rawFilter ? !!rawFilter.allBosses : true;
    const bossIds = rawFilter && Array.isArray(rawFilter.bossIds) ? rawFilter.bossIds.map(String) : null;
    const bossNames = allBosses ? '全 BOSS' : (bossIds || []).map(id => (BOSS_INFO[id] && BOSS_INFO[id][0]) || id).join('/');
    if (poolMode) {
      log(tag + '：开始（' + (extraMode ? '仅 EXTRA 0 消耗' : '不修改游戏筛选，按当前筛选选房') +
        '，人数 ' + '≤' + maxPeople +
        (hpLimit != null ? ('，最低 BOSS 血量 ≥' + hpLimit + '%') : '') +
        '，自动喝RP药：' + (extraMode ? '关闭' : (autoDrink ? (drinkScope === 'all' ? '活动药+普通药' : '只喝活动药') : '关闭')) +
        (extraMode ? '' : ('，RP 下限 ' + lowRp + '，补到 ≥' + highRp + (fallbackExtra ? '，体力耗尽/药用完自动转 EXTRA 支援' : ''))) + '）');
    } else {
      log('团体战支援：开始（' + (manualFilter ? '玩家自行筛选' : '脚本筛选') +
        '，人数 ' + '≤' + maxPeople +
        (hpLimit != null ? ('，最低 BOSS 血量 ≥' + hpLimit + '%') : '') +
        '，自动喝RP药：' + (autoDrink ? (drinkScope === 'all' ? '活动药+普通药' : '只喝活动药') : '关闭') +
        (manualFilter ? '' : '，BOSS ' + (bossNames || '全 BOSS') + '，难度 ' + (diffs.join('/') || '不限')) + '）');
    }
    let filterDone = false;
    let filterFails = 0;
    state.rounds = Number(cfg._keepRounds) || 0;
    status();

    while (true) {
      checkStop();
      if (reachedRoundLimit()) return;
      let st = UI.screen();
      noteScreen(st);
      if (st === 'resume') {
        let rr = 'err';
        try { rr = UI.tapResumeBattle(); } catch (e) { rr = 'err:' + stringifyErr(e); }
        log('检测到「有出击中的战斗，要重启战斗吗？」→ 点「重启」：' + rr, 'WARN');
        await sleep(700);
        continue;
      }
      if (st === 'battle') {
        log('当前已在战斗中 → 继续等待本场战斗结束');
        const endStB = await battleLoop(true, tag);
        noteScreen(endStB);
        if (endStB === 'list' || await handleResultToRaidList(180000, !poolMode)) {
          state.rounds++;
          log(`完成第 ${state.rounds} 轮（已回到团体战救援列表）`, 'OK');
          status({ rounds: state.rounds });
          if (reachedRoundLimit()) return;
        }
        continue;
      }
      if (st === 'list' && reconnectResumePending) {
        let rr0 = 'err';
        try { rr0 = await UI.tapOwnJoinedRoom(); } catch (e) { rr0 = 'err:' + stringifyErr(e); }
        if (rr0 === 'no_entry') {
          reconnectResumePending = false;
          log('掉线重连：列表里没有自己的参战中房间 → 按正常流程刷新选房', 'WARN');
        } else if (rr0 === 'ok') {
          reconnectResumePending = false;
          log('掉线重连：发现自己的参战中房间 → 已点参战，返回原战斗', 'OK');
          await sleep(600);
          continue;
        } else {
          reconnectResumeAttempts++;
          if (reconnectResumeAttempts === 1 || reconnectResumeAttempts % 10 === 0) {
            log('掉线重连：点自己的参战中房间未成功（' + rr0 + '），继续重试', 'WARN');
          }
          if (reconnectResumeAttempts >= 40) {
            reconnectResumePending = false;
            log('掉线重连：多次未能回到原战斗 → 改为正常刷新选房', 'WARN');
          }
          await sleep(350);
          continue;
        }
      }
      if (st === 'team') {
        let sr0 = 'err';
        try { sr0 = await UI.teamSortie(); } catch (e) { sr0 = 'err:' + stringifyErr(e); }
        log('当前在编队页 → 点「出击」：' + sr0);
        if (String(sr0).indexOf('ok') === 0) {
          let afterTeam = 'team';
          const td = Date.now() + 3500;
          while (Date.now() < td) {
            checkStop();
            await sleep(100);
            try { afterTeam = UI.screen(); } catch (e) { afterTeam = 'team'; }
            if (afterTeam !== 'team') break;
          }
          if (afterTeam === 'team') { await sleep(250); continue; }
          if (afterTeam === 'rp') {
            if (await onRpPopup()) continue;
            return;
          }
          if (afterTeam === 'ended' || afterTeam === 'full' || afterTeam === 'join_fail' || afterTeam === 'reward_warn' || afterTeam === 'info' || afterTeam === 'error') {
            await dismissSimple(afterTeam); await sleep(250); continue;
          }
          let endSt0 = await battleLoop(true, '团体战支援');
          if (endSt0 === 'list' || await handleResultToRaidList(180000, !poolMode)) {
            state.rounds++;
            log(`完成第 ${state.rounds} 轮（已回到团体战救援列表）`, 'OK');
            status({ rounds: state.rounds });
            if (reachedRoundLimit()) return;
          }
          continue;
        }
        await sleep(300);
        continue;
      }
      if (st === 'confirm') {
        let cr0 = 'err';
        try { cr0 = UI.tapConfirm(); } catch (e) { cr0 = 'err'; }
        log('当前在出击确认弹窗 → 点「决定」：' + cr0);
        await sleep(500);
        continue;
      }
      if (st !== 'list') {
        if (st === 'result' || st === 'score' || st === 'loot' || st === 'ended' ||
            st === 'reward_warn' || st === 'info' || st === 'full' || st === 'join_fail' ||
            st === 'error' || st === 'confirm') {
          if (st === 'result' || st === 'score' || st === 'loot') {
            if (await handleResultToRaidList(180000, !poolMode)) continue;
          } else {
            await dismissSimple(st);
          }
          await sleep(250);
          continue;
        }
        if (st === 'summon') {
          try { UI.leaveSummonToRaidList(); } catch (e) {}
          await sleep(600);
          continue;
        }
        if (!(await recoverToRaidList('当前界面 ' + st, { teamIsReady: true, preferHomeRaid: !poolMode }))) {
          throw new Error('无法回到团体战救援列表');
        }
        continue;
      }

      if (poolMode && extraMode && !extraFilterDone) {
        if (!(await ensureExtraFilter(tag))) throw new Error(tag + '：无法把筛选切换为仅 EXTRA');
        extraFilterDone = true;
      }
      if (poolMode && !extraMode) {
        const rf = await poolRefillRp(autoDrink, drinkScope, lowRp, highRp, false);
        if (rf && rf.drinkFailed) {
          if (await switchToExtra('体力药已用完，无法继续补给 RP')) continue;
          throw new Error(tag + '：体力药已用完，无法继续补给 RP');
        }
        let curRp = null;
        try { const bp = UI.getBP() || {}; if (bp.value != null) curRp = Number(bp.value); } catch (e) {}
        if (autoDrink && rf && rf.ok && !rf.skipped && curRp != null && curRp < 20) {
          if (await switchToExtra('体力耗尽，当前 RP 已进不了任何房间')) continue;
        }
        // 自动喝药关闭时，只有真正进不了房（RP 不足一场）才自动转 EXTRA
      }

      if (!filterDone) {
        if (manualFilter) {
          filterDone = true;
          filterFails = 0;
          log(poolMode ? '无限池支援：不修改游戏筛选，按当前筛选选房' : '玩家自行筛选：脚本不修改游戏筛选，直接刷新选房', 'OK');
        } else {
          log('应用脚本筛选：BOSS ' + (bossNames || '全 BOSS') + '，难度 ' + diffs.join('/'));
          let res = 'err';
          try { res = await UI.setRaidFilter({ difficulties: diffs, allBosses: allBosses, bossIds: allBosses ? null : bossIds }); } catch (e) { res = 'err:' + stringifyErr(e); }
          if (res === 'ok') {
            filterDone = true;
            filterFails = 0;
            log('脚本筛选已应用，服务器已刷新团体战列表', 'OK');
            await sleep(450);
            continue;
          }
          filterFails++;
          log('脚本筛选应用失败：' + res + '（重试 ' + filterFails + '）', 'WARN');
          if (filterFails >= 12) throw new Error('脚本筛选应用失败：' + res);
          await sleep(500);
          continue;
        }
      }

      // 刷新并选房
      let rr = 'err';
      try { rr = UI.tapReload(); } catch (e) { rr = 'err'; }
      if (rr === 'busy' || rr === 'disabled') { await sleep(70); continue; }
      if (String(rr).indexOf('ok') !== 0) { await sleep(280); continue; }
      let seqBefore = 0;
      try { seqBefore = parseInt(String(rr).split(':')[1] || '0', 10) || 0; } catch (e) { seqBefore = 0; }
      let cap = null;
      const deadline = Date.now() + 3000;
      while (Date.now() < deadline) {
        checkStop();
        try { cap = UI.lastListCapture(seqBefore); } catch (e) { cap = null; }
        if (cap && Number(cap.status) > 0) break;
        await sleep(70);
      }
      if (!cap) { await sleep(140); continue; }
      await sleep(110);
      let rooms = [];
      try { rooms = UI.raidRooms() || []; } catch (e) { rooms = []; }
      let poolRpNow = null;
      if (poolMode) {
        try { const bp = UI.getBP() || {}; if (bp.value != null) poolRpNow = Number(bp.value); } catch (e) {}
      }
      const candidates = rooms.filter(x => {
        if (!x || !x.enabled) return false;
        const n = Number(x.entryCount);
        if (!isFinite(n) || n <= 0 || n >= threshold) return false;
        if (hpLimit != null && x.hpPct != null) {
          const hp = Number(x.hpPct);
          if (isFinite(hp) && hp < hpLimit) return false;
        }
        const d = String(x.difficulty || '').toUpperCase();
        if (poolMode && extraMode) return d === 'EXTRA';
        if (poolMode && !extraMode) {
          const cost = Number(x.cost);
          if (poolRpNow != null && isFinite(cost) && cost > 0 && poolRpNow < cost) return false;
          return true;
        }
        if (manualFilter || !diffUpper.length) return true;
        return !d || diffUpper.indexOf(d) >= 0;
      });
      if (!candidates.length) {
        if (poolMode && !extraMode) {
          if (!noRoomSince) noRoomSince = Date.now();
          let curRp = poolRpNow;
          let needed = 0;
          for (let ri = 0; ri < rooms.length; ri++) {
            const rm = rooms[ri];
            if (!rm || !rm.enabled) continue;
            if (poolMode && extraMode && String(rm.difficulty || '').toUpperCase() !== 'EXTRA') continue;
            const c = Number(rm.cost);
            if (isFinite(c) && c > 0 && (curRp == null || curRp < c)) {
              if (!needed || c < needed) needed = c;
            }
          }
          if (Date.now() - noRoomSince >= 2500 && needed > 0) {
            if (autoDrink) {
              const rf2 = await poolRefillRp(true, drinkScope, lowRp, highRp, true, needed);
              if (rf2 && rf2.drinkFailed) {
                if (await switchToExtra('体力药已用完，无法继续补给 RP')) continue;
                throw new Error(tag + '：体力药已用完，无法继续补给 RP');
              }
              if (rf2 && rf2.ok && !rf2.skipped) { noRoomSince = 0; continue; }
              try { const bp2 = UI.getBP() || {}; if (bp2.value != null) curRp = Number(bp2.value); } catch (e) {}
            } else if (fallbackExtra && curRp != null && curRp < needed) {
              if (await switchToExtra('当前 RP 已进不了任何房间')) continue;
            }
            if (fallbackExtra && curRp != null && curRp < needed) {
              if (await switchToExtra('体力耗尽，RP 仍不足以进入任何房间')) continue;
            }
          }
        } else {
          noRoomSince = 0;
        }
        await sleep(280);
        continue;
      }
      noRoomSince = 0;
      if (poolMode && extraMode) extraRpStreak = 0;
      candidates.sort((a, b) => Number(a.entryCount) - Number(b.entryCount) || (Number(a.cost) || 999) - (Number(b.cost) || 999));
      const best = candidates[0];
      pendingCost = poolMode ? (Number(best.cost) > 0 ? Number(best.cost) : 0) : 0;
      let join = 'no_item';
      const jd = Date.now() + 900;
      while (Date.now() < jd) {
        checkStop();
        try { join = await UI.selectAndTapJoin(best.raidCd, best.entryCount); } catch (e) { join = 'err:' + stringifyErr(e); }
        if (join !== 'stale' && join !== 'no_item') break;
        await sleep(60);
      }
      if (join !== 'ok') {
        log('选房/点参战失败：' + join + '（' + best.entryCount + ' 人 ' + (best.difficulty || '') + '）', 'WARN');
        await sleep(280);
        continue;
      }
      log(`发现 ${best.entryCount} 人房 ${best.difficulty || ''} 消耗 ${best.cost == null ? '?' : best.cost} RP` +
        (hpLimit != null ? `（血量 ${best.hpPct != null ? Number(best.hpPct).toFixed(1) + '%' : '?'}）` : '') + '，已点参战');

      let after = await waitForScreenSet(['confirm', 'team', 'summon', 'rp', 'ended', 'full', 'join_fail',
        'reward_warn', 'info', 'score', 'result', 'loot'], 12000);
      noteScreen(after);
      if (after === 'score' || after === 'result' || after === 'loot') {
        log('参战后仍停在结算界面（' + after + '）→ 处理旧结算层', 'WARN');
        continue;
      }
      if (after === 'summon') {
        try { UI.leaveSummonToRaidList(); } catch (e) {}
        await sleep(600);
        continue;
      }
      if (after === 'rp') {
        if (await onRpPopup()) continue;
        return;
      }
      if (after === 'ended' || after === 'full' || after === 'join_fail' || after === 'reward_warn' || after === 'info' || after === 'error') {
        await dismissSimple(after);
        await sleep(300);
        continue;
      }
      if (after === 'confirm') {
        let cr = 'err';
        try { cr = UI.tapConfirm(); } catch (e) { cr = 'err'; }
        log('出击确认：点「决定」→ ' + cr);
        after = await waitForScreenSet(['team', 'summon', 'rp', 'ended', 'full', 'join_fail',
          'reward_warn', 'score', 'result', 'loot'], 8000);
        noteScreen(after);
        if (after === 'score' || after === 'result' || after === 'loot') continue;
        if (after === 'ended' || after === 'full' || after === 'join_fail' || after === 'reward_warn' || after === 'info' || after === 'error') {
          await dismissSimple(after);
          await sleep(300);
          continue;
        }
      }
      if (after !== 'team') {
        log('点参战后没等到编队页（当前：' + after + '）', 'WARN');
        await sleep(300);
        continue;
      }
      let sr = 'err';
      try { sr = await UI.teamSortie(); } catch (e) { sr = 'err:' + stringifyErr(e); }
      if (String(sr).indexOf('ok') !== 0) {
        log('编队页点「出击」失败：' + sr, 'WARN');
        await sleep(350);
        continue;
      }
      log('已点「出击」，进入战斗加载');
      let afterSortie = 'team';
      const sd = Date.now() + 3500;
      while (Date.now() < sd) {
        checkStop();
        await sleep(100);
        try { afterSortie = UI.screen(); } catch (e) { afterSortie = 'other'; }
        if (afterSortie !== 'team') break;
      }
      if (afterSortie === 'rp') {
        if (await onRpPopup()) continue;
        return;
      }
      if (afterSortie === 'ended' || afterSortie === 'full' || afterSortie === 'join_fail' || afterSortie === 'reward_warn') {
        await dismissSimple(afterSortie);
        await sleep(300);
        continue;
      }
      if (afterSortie === 'team') {
        log('点了出击但 3.5 秒后仍在编队页', 'WARN');
        await sleep(300);
        continue;
      }
      let endSt = await battleLoop(true, tag);
      noteScreen(endSt);
      if (endSt === 'list') {
        state.rounds++;
        log(`完成第 ${state.rounds} 轮（已回到团体战救援列表）`, 'OK');
        status({ rounds: state.rounds });
        if (reachedRoundLimit()) return;
        continue;
      }
      if (await handleResultToRaidList(180000, !poolMode)) {
        state.rounds++;
        log(`完成第 ${state.rounds} 轮（已回到团体战救援列表）`, 'OK');
        status({ rounds: state.rounds });
        if (reachedRoundLimit()) return;
        continue;
      }
    }
  }

  // ---------------- 团体战自发 ----------------
  async function ensureSummonWindow(cfg, bossInfo, diffInfo) {
    const deadline = Date.now() + 90000;
    let lastNote = '';
    while (Date.now() < deadline) {
      checkStop();
      if (EXT.summonState && EXT.summonState().open) return true;
      let st = UI.screen();
      noteScreen(st);
      if (st === 'list') {
        const r = UI.tapSummonEntry();
        log('团体战救援列表 → 点「前往团体战召唤」：' + r);
        if (r === 'ok') {
          const waitUntil = Date.now() + 6000;
          while (Date.now() < waitUntil) {
            checkStop();
            if (EXT.summonState && EXT.summonState().open) return true;
            await sleep(90);
          }
        }
        await sleep(250);
        continue;
      }
      if (st === 'result' || st === 'score' || st === 'loot' || st === 'ended' || st === 'reward_warn' || st === 'info' || st === 'full' || st === 'join_fail' || st === 'error') {
        await handleResultToRaidList(60000, true);
        continue;
      }
      if (st === 'confirm') { await dismissSimple('confirm'); await sleep(250); continue; }
      if (st === 'resume') {
        let rr = 'err';
        try { rr = UI.tapResumeBattle(); } catch (e) { rr = 'err:' + stringifyErr(e); }
        log('团体战自发：检测到「有出击中的战斗，要重启战斗吗？」→ 点「重启」：' + rr, 'WARN');
        await sleep(700);
        continue;
      }
      if (st === 'team') {
        try { UI.clickText('^\\s*もどる\\s*$|^\\s*戻る\\s*$|^\\s*返\\s*回\\s*$'); } catch (e) {}
        await sleep(500);
        continue;
      }
      if (st === 'battle') {
        log('当前已在战斗中：等待本场战斗结束');
        await battleLoop(true, '团体战自发');
        continue;
      }
      try {
        if (UI.homePresent && UI.homePresent()) {
          const r = UI.tapHomeRaid();
          log('主页 → 点团体战入口：' + r);
          if (r === 'ok') {
            const waitUntil = Date.now() + 8000;
            while (Date.now() < waitUntil) {
              checkStop();
              if (UI.screen() === 'list' || (EXT.summonState && EXT.summonState().open)) break;
              await sleep(100);
            }
            continue;
          }
        }
      } catch (e) {}
      try {
        if (UI.tapTitleScreen && UI.tapTitleScreen() === 'ok') {
          log('标题画面 → 点画面进入');
          await sleep(1000);
          continue;
        }
      } catch (e) {}
      const note = st + '/' + ((UI.activeDialogs() || []).map(d => d.name).join('/'));
      if (note !== lastNote) {
        lastNote = note;
        log('等待可操作界面：' + note, 'WARN');
      }
      if (!(await recoverToRaidList('当前界面 ' + st, { preferHomeRaid: true }))) return false;
    }
    return false;
  }

  function titleMatches(title, aliases) {
    const t = String(title || '').trim().toLowerCase();
    if (!t) return false;
    return aliases.some(a => t.indexOf(String(a || '').trim().toLowerCase()) >= 0);
  }

  async function selectSelfhostTarget(bossInfo, diffInfo) {
    const tabName = bossInfo[1];
    const aliases = [bossInfo[0], bossInfo[2], bossInfo[3]].filter(Boolean);
    const diffSprite = diffInfo[0];
    const diffDisplay = diffInfo[1];
    for (let attempt = 0; attempt < 12; attempt++) {
      checkStop();
      let sw = EXT.summonState();
      if (!sw.open) return { status: 'retry' };
      if (sw.selectedTab !== tabName) {
        const r = EXT.summonTab(tabName);
        log('切换属性页签 → ' + tabName + '：' + r);
        const until = Date.now() + 4000;
        while (Date.now() < until) {
          checkStop();
          sw = EXT.summonState();
          if (sw.selectedTab === tabName) break;
          await sleep(100);
        }
        if (sw.selectedTab !== tabName) continue;
      }
      await sleep(150);
      sw = EXT.summonState();
      const items = sw.items || [];
      const matches = items.filter(it => titleMatches(it.title, aliases) && String(it.difficulty || '') === diffSprite);
      if (!matches.length) {
        if (!items.length) { log('召唤列表暂无条目（可能还在刷新），稍后重试', 'WARN'); await sleep(350); continue; }
        log('召唤列表里没有找到目标：' + bossInfo[0] + ' / ' + diffDisplay + '（可能挑战次数耗尽）', 'WARN');
        return { status: 'limit' };
      }
      if (matches.length > 1) {
        log('目标条目匹配到 ' + matches.length + ' 条，停止以免打错', 'WARN');
        return { status: 'error' };
      }
      let item = matches[0];
      const rawAp = String(item.ap || '').trim();
      const cost = /^\d+$/.test(rawAp) ? parseInt(rawAp, 10) : null;
      const remain = String(item.remain || '').trim();
      const total = String(item.total || '').trim();
      if (/^\d+$/.test(remain) && /^\d+$/.test(total) && parseInt(remain, 10) <= 0) {
        return { status: 'limit' };
      }
      let apval = null;
      try { apval = (UI.getAP() || {}).value; } catch (e) {}
      if (apval != null && cost != null && Number(apval) < cost) return { status: 'ap' };
      if (!item.selected) {
        const r = EXT.summonItem(item.title || bossInfo[2], diffSprite, rawAp || null);
        log('选择召唤条目：' + bossInfo[0] + ' / ' + diffDisplay + ' / AP ' + rawAp + ' → ' + r);
        if (String(r).indexOf('ok') !== 0) { await sleep(300); continue; }
        await sleep(350);
        const sw2 = EXT.summonState();
        const selected = (sw2.items || []).find(x => x.selected);
        if (!selected || !titleMatches(selected.title, aliases) || String(selected.difficulty || '') !== diffSprite) {
          log('选中结果与目标不一致，重新核对', 'WARN');
          continue;
        }
        item = selected;
      }
      log('已选中目标：' + bossInfo[0] + ' / ' + diffDisplay + ' / AP ' + rawAp);
      return { status: 'ok', item: item, cost: cost, diffDisplay: diffDisplay, aliases: aliases };
    }
    return { status: 'retry' };
  }

  async function handleResultUntilSummon() {
    const deadline = Date.now() + 180000;
    let lastLoadingSkip = 0;
    while (Date.now() < deadline) {
      checkStop();
      try { UI.skipResultAnim(); } catch (e) {}
      if (EXT.summonState && EXT.summonState().open) return true;
      let st = UI.screen();
      noteScreen(st);
      if (st === 'list' || st === 'summon') return true;
      if (st === 'result' || st === 'score' || st === 'loot') {
        if (await handleResultToRaidList(60000, true)) return true;
        continue;
      }
      if (st === 'ended' || st === 'reward_warn' || st === 'info' || st === 'full' || st === 'join_fail' || st === 'error' || st === 'confirm') {
        await dismissSimple(st);
        await sleep(220);
        continue;
      }
      if (st === 'loading' || st === 'other' || st === 'battle') {
        const now = Date.now();
        if (now - lastLoadingSkip >= 220) {
          lastLoadingSkip = now;
          try { UI.skipResultAnim(); } catch (e) {}
        }
        await sleep(80);
        continue;
      }
      await sleep(150);
    }
    return false;
  }

  async function runSelfhost(cfg) {
    const bossId = String(cfg.bossId || '3000010');
    const diffKey = String(cfg.difficulty || 'Hell');
    const bossInfo = BOSS_INFO[bossId];
    const diffInfo = DIFF_INFO[diffKey];
    if (!bossInfo || !diffInfo) throw new Error('团体战自发目标设置无效（BOSS/难度缺失）');
    log(`团体战自发：开始（${bossInfo[0]} / ${diffInfo[1]}）`);
    state.rounds = 0;
    status();
    let selfResumeAttempts = 0;

    while (true) {
      checkStop();
      let curSt = 'other';
      try { curSt = UI.screen(); } catch (e) { curSt = 'other'; }
      if (curSt === 'resume') {
        let rr = 'err';
        try { rr = UI.tapResumeBattle(); } catch (e) { rr = 'err:' + stringifyErr(e); }
        log('团体战自发：检测到「有出击中的战斗，要重启战斗吗？」→ 点「重启」：' + rr, 'WARN');
        await sleep(700);
        continue;
      }
      if (curSt === 'battle') {
        log('团体战自发：当前已在战斗中 → 继续等待本场战斗结束');
        const endStB = await battleLoop(true, '团体战自发');
        noteScreen(endStB);
        if (await handleResultUntilSummon()) {
          state.rounds++;
          log(`完成第 ${state.rounds} 轮（已返回召唤列表）`, 'OK');
          status({ rounds: state.rounds });
        }
        continue;
      }
      if (curSt === 'list' && cfg._resumeAfterReconnect) {
        let rr0 = 'err';
        try { rr0 = await UI.tapOwnJoinedRoom(); } catch (e) { rr0 = 'err:' + stringifyErr(e); }
        if (rr0 === 'no_entry') {
          cfg._resumeAfterReconnect = false;
          log('掉线重连：列表里没有自己的参战中房间 → 按正常流程进入召唤列表', 'WARN');
        } else if (rr0 === 'ok') {
          cfg._resumeAfterReconnect = false;
          log('掉线重连：发现自己的参战中房间 → 已点参战，返回原战斗', 'OK');
          await sleep(600);
          continue;
        } else {
          selfResumeAttempts++;
          if (selfResumeAttempts === 1 || selfResumeAttempts % 10 === 0) {
            log('掉线重连：点自己的参战中房间未成功（' + rr0 + '），继续重试', 'WARN');
          }
          if (selfResumeAttempts >= 40) {
            cfg._resumeAfterReconnect = false;
            log('掉线重连：多次未能回到原战斗 → 改为正常流程', 'WARN');
          }
          await sleep(350);
          continue;
        }
      }
      if (!(await ensureSummonWindow(cfg, bossInfo, diffInfo))) throw new Error('未能进入团体战召唤列表');
      let sel = await selectSelfhostTarget(bossInfo, diffInfo);
      if (sel.status === 'limit') { log('挑战次数不足/目标剩余为 0 → 任务完成', 'OK'); return; }
      if (sel.status === 'ap') { log('AP 不足 → 当前版本不自动吃药，停止', 'STOP'); return; }
      if (sel.status === 'error') throw new Error('团体战自发目标设置无效或匹配异常');
      if (sel.status !== 'ok') { await sleep(350); continue; }
      const item = sel.item;
      const cost = sel.cost;
      let r = EXT.tapSummonButton();
      log('点「召唤」：' + r);
      if (r === 'disabled') {
        const remain = String(item.remain || '');
        const total = String(item.total || '');
        if (/^\d+$/.test(remain) && /^\d+$/.test(total) && parseInt(remain, 10) <= 0) {
          log('挑战次数不足 → 任务完成', 'OK');
          return;
        }
        log('召唤按钮不可点（可能体力或挑战次数不足），停止', 'STOP');
        return;
      }
      if (r !== 'ok') { await sleep(350); continue; }

      let confirm = { open: false };
      const cd = Date.now() + 6000;
      while (Date.now() < cd) {
        checkStop();
        confirm = EXT.confirmState();
        if (confirm.open) break;
        await sleep(70);
      }
      if (!confirm.open) {
        const st = UI.screen();
        if (st === 'info' || st === 'error' || st === 'rp' || st === 'full' || st === 'join_fail') {
          let labs = [];
          try { labs = UI.activeLabels(80) || []; } catch (e) {}
          const kind = classifyPopup(labs);
          if (kind === 'limit') { log('挑战次数不足 → 任务完成', 'OK'); return; }
          if (kind === 'ap') { log('AP 不足 → 停止', 'STOP'); return; }
          log('点召唤后出现提示：' + labs.slice(0, 12).join(' '), 'WARN');
          return;
        }
        if (st === 'team' || st === 'battle') {
          // 已经进入下一步，按流程继续
        } else {
          log('点召唤后没等到出击确认弹窗', 'WARN');
          await sleep(300);
          continue;
        }
      } else {
        let bad = false;
        if (!titleMatches(confirm.title, sel.aliases)) bad = true;
        if (cost != null && /^\d+$/.test(String(confirm.ap || '')) && parseInt(confirm.ap, 10) !== cost) bad = true;
        if (confirm.difficulty && String(confirm.difficulty).trim().toUpperCase() !== diffInfo[1].toUpperCase()) bad = true;
        if (bad) {
          try { EXT.cancelConfirm(); } catch (e) {}
          log('出击确认与所选目标不一致 → 已取消，停止', 'STOP');
          return;
        }
        log(`出击确认：${bossInfo[0]} / 难度 ${confirm.difficulty || diffInfo[1]} / AP ${confirm.ap || item.ap}`);
        const r2 = EXT.tapConfirm();
        log('点「决定」：' + r2);
        if (r2 === 'disabled') { try { EXT.cancelConfirm(); } catch (e) {} return; }
        if (r2 !== 'ok') { log('确认按钮点击失败：' + r2, 'WARN'); await sleep(300); continue; }
      }

      // 等进入编队页/战斗或提示
      let nxt = 'timeout';
      const nd = Date.now() + 35000;
      while (Date.now() < nd) {
        checkStop();
        const st = UI.screen();
        if (st === 'team' || st === 'battle') { nxt = st; break; }
        if (st === 'info' || st === 'error' || st === 'rp' || st === 'full' || st === 'join_fail' || st === 'reward_warn') {
          let labs = [];
          try { labs = UI.activeLabels(80) || []; } catch (e) {}
          const kind = classifyPopup(labs);
          log('确认后出现提示（' + st + '）：' + labs.slice(0, 12).join(' '), 'WARN');
          if (kind === 'limit') { log('挑战次数不足 → 任务完成', 'OK'); return; }
          if (kind === 'ap') { log('AP 不足 → 停止', 'STOP'); return; }
          throw new Error('确认后出现异常提示：' + kind);
        }
        await sleep(70);
      }
      if (nxt === 'timeout') { log('点决定后没进入编队页/战斗', 'WARN'); await sleep(300); continue; }
      if (nxt === 'team') {
        let sr = 'err';
        try { sr = await UI.teamSortie(); } catch (e) { sr = 'err:' + stringifyErr(e); }
        log('编队页点「出击」：' + sr);
        if (String(sr).indexOf('ok') !== 0) { log('编队页出击操作未成功', 'WARN'); await sleep(350); continue; }
        let bs = '';
        const bd = Date.now() + 120000;
        let retriedSortie = false;
        while (Date.now() < bd) {
          checkStop();
          const st = UI.screen();
          if (st === 'battle') { bs = 'battle'; break; }
          if (st === 'team' && !retriedSortie && Date.now() - (bd - 120000) > 4000) {
            retriedSortie = true;
            let r2 = 'err';
            try { r2 = await UI.teamSortie(); } catch (e) { r2 = 'err'; }
            log('编队页仍在 → 补点「出击」：' + r2);
          }
          if (st === 'info' || st === 'error' || st === 'rp' || st === 'full' || st === 'join_fail' || st === 'reward_warn') {
            let labs = [];
            try { labs = UI.activeLabels(80) || []; } catch (e) {}
            const kind = classifyPopup(labs);
            log('出击后出现提示（' + st + '）：' + labs.slice(0, 12).join(' '), 'WARN');
            if (kind === 'limit') { log('挑战次数不足 → 任务完成', 'OK'); return; }
            if (kind === 'ap') { log('AP 不足 → 停止', 'STOP'); return; }
            throw new Error('出击后出现异常提示：' + kind);
          }
          await sleep(70);
        }
        if (bs !== 'battle') { log('等待进入战斗超时', 'WARN'); await sleep(300); continue; }
      }
      log('已进入战斗；开始快速轮询（发救援并跳过 WIN/奖励动画）');
      const endSt = await battleLoop(true, '团体战自发');
      noteScreen(endSt);
      if (!(await handleResultUntilSummon())) {
        log('结算后未能回到召唤 BOSS 列表', 'WARN');
        continue;
      }
      state.rounds++;
      log(`完成第 ${state.rounds} 轮（已返回召唤列表）`, 'OK');
      status({ rounds: state.rounds });
    }
  }

  // ---------------- 无限池/降临战 · 无限池自发 ----------------
  async function poolWaitState(expects, timeoutMs) {
    const want = Array.isArray(expects) ? expects : [expects];
    const t0 = Date.now();
    let last = 'other';
    while (Date.now() - t0 < (timeoutMs || 15000)) {
      checkStop();
      try {
        const pr = UI.questProbe(false, true) || {};
        last = pr.screen || UI.questScreen();
      } catch (e) { last = 'other'; }
      if (want.indexOf(last) >= 0) return last;
      if (last === 'full' || last === 'info') return last;
      await sleep(60);
    }
    return last;
  }

  async function poolClickUntil(regex, name, fromState, expects, timeoutMs, clickFn) {
    const want = expects || [];
    const t0 = Date.now();
    let clickedAt = 0;
    let lastClick = 0;
    let last = fromState;
    while (Date.now() - t0 < (timeoutMs || 20000)) {
      checkStop();
      let pr = {};
      try { pr = UI.questProbe(false, true) || {}; } catch (e) { pr = {}; }
      if (pr.skip === 'skip') { /* 只触发游戏跳过回调，继续等界面变化 */ }
      try { last = pr.screen || UI.questScreen(); } catch (e) { last = 'other'; }
      noteScreen(last);
      if (want.indexOf(last) >= 0) return last;
      if (last === 'full' || last === 'info') return last;
      const now = Date.now();
      const needClick = clickedAt === 0 || (last === fromState && now - lastClick >= 1200);
      if (needClick) {
        let r = 'err';
        try {
          if (clickFn) r = clickFn();
          else r = UI.clickText(regex);
        } catch (e) { r = 'err:' + stringifyErr(e); }
        if (r === 'ok') {
          if (!clickedAt) log('无限池自发：点「' + name + '」成功');
          clickedAt = now;
          lastClick = now;
        } else if (r === 'disabled') {
          await sleep(90);
          continue;
        }
      }
      await sleep(55);
    }
    log('无限池自发：点「' + name + '」后等待超时（当前 ' + label(last) + '）', 'WARN');
    return last;
  }

  async function poolTeamSortie() {
    const t0 = Date.now();
    let lastLog = 0;
    while (Date.now() - t0 < 15000) {
      checkStop();
      let st = 'other';
      try { st = UI.questScreen(); } catch (e) { st = 'other'; }
      if (st !== 'team') return st;
      let r = 'err';
      try { r = await UI.teamSortie(); } catch (e) { r = 'err:' + stringifyErr(e); }
      if (String(r).indexOf('ok') === 0) {
        log('无限池自发：编队页点「出击」（' + r + '）');
        const nxt = await poolWaitState(['confirm', 'battle', 'result', 'rank', 'loot', 'limit',
          'ap_popup', 'ap_qty', 'full', 'info', 'rp', 'reward_warn'], 10000);
        if (nxt === 'team') {
          throw new Error('无限池自发：点了出击后仍停在编队页（可能被提示弹窗挡住），已停止以免反复点出战');
        }
        return nxt;
      }
      if (r === 'no_team') return st;
      if (Date.now() - lastLog > 5000) {
        lastLog = Date.now();
        log('无限池自发：编队页没点成（' + r + '），继续等按钮', 'WARN');
      }
      await sleep(90);
    }
    try { return UI.questScreen(); } catch (e) { return 'other'; }
  }

  async function poolOpenSummon() {
    const t0 = Date.now();
    let clickedAt = 0;
    let lastWarn = 0;
    while (Date.now() - t0 < 20000) {
      checkStop();
      let st = 'other';
      try { st = UI.questScreen(); } catch (e) { st = 'other'; }
      if (st !== 'list') return st;
      const now = Date.now();
      if (clickedAt === 0 || now - clickedAt >= 2000) {
        let r = 'err';
        try { r = UI.tapSummonEntry(); } catch (e) { r = 'err:' + stringifyErr(e); }
        if (r === 'ok') {
          if (!clickedAt) log('无限池自发：点「前往团体战召唤」成功');
          clickedAt = now;
        } else if (r !== 'disabled' && now - lastWarn >= 5000) {
          lastWarn = now;
          log('无限池自发：没点到「前往团体战召唤」（' + r + '），继续等', 'WARN');
        }
      }
      await sleep(70);
    }
    throw new Error('无限池自发：在团体战救援列表点「前往团体战召唤」后一直没进入召唤界面');
  }

  async function poolSummonExtra() {
    const t0 = Date.now();
    let selected = false;
    let clicked = false;
    let clickAt = 0;
    let disabledSince = 0;
    let lastWarn = 0;
    while (Date.now() - t0 < 25000) {
      checkStop();
      let st = 'other';
      try { st = UI.questScreen(); } catch (e) { st = 'other'; }
      if (st !== 'summon') return st;
      const now = Date.now();
      if (!clicked) {
        if (!selected) {
          let r = 'err';
          try { r = UI.selectSummonExtra(); } catch (e) { r = 'err:' + stringifyErr(e); }
          if (r === 'ok' || r === 'already') {
            selected = true;
            if (r === 'ok') log('无限池自发：已选中 EXTRA 难度');
            await sleep(120);
          } else if (r !== 'disabled' && now - lastWarn >= 2000) {
            lastWarn = now;
            log('无限池自发：选择 EXTRA 难度失败（' + r + '），重试中', 'WARN');
          }
        } else {
          let r = 'err';
          try { r = UI.tapSummon(); } catch (e) { r = 'err:' + stringifyErr(e); }
          if (r === 'ok') {
            clicked = true;
            clickAt = now;
            disabledSince = 0;
            log('无限池自发：点「召唤」成功，等服务器返回…');
          } else if (r === 'not_extra') {
            selected = false;
            disabledSince = 0;
          } else if (r === 'disabled') {
            if (!disabledSince) disabledSince = now;
            else if (now - disabledSince >= 2000) return 'no_material';
          } else {
            disabledSince = 0;
            if (now - lastWarn >= 2000) {
              lastWarn = now;
              log('无限池自发：点「召唤」失败（' + r + '），重试中', 'WARN');
            }
          }
        }
      } else if (now - clickAt > 12000) {
        throw new Error('无限池自发：点「召唤」后 12 秒服务器还没返回（没出现出击确认），已停止以免重复召唤');
      }
      await sleep(70);
    }
    throw new Error('无限池自发：团体战召唤界面处理超时');
  }

  async function poolSelfhostBattle(rescue) {
    const t0 = Date.now();
    const wantRescue = !!rescue;
    let rescueDone = !wantRescue;
    let rescueClickedAt = 0;
    let rescueLogged = false;
    let rescueWarnAt = 0;
    let giveupLogged = false;
    let lastSendTry = 0;
    let sendWarned = false;
    let lastNote = 0;
    let winSkipLogged = false;
    const terminal = ['result', 'rank', 'loot', 'limit', 'confirm', 'ap_popup', 'ap_qty',
      'full', 'info', 'rp', 'reward_warn'];
    const isPopup = function (labels) {
      const js = (labels || []).join(' ');
      return (/全员/.test(js) && /好友/.test(js)) || /ID复制/.test(js) || /救援委托|救援依頼/.test(js);
    };
    while (Date.now() - t0 < 900000) {
      checkStop();
      let pr = {};
      try { pr = UI.questProbe(true, true) || {}; } catch (e) { pr = {}; }
      const st = pr.screen || 'other';
      noteScreen(st);
      if (pr.skip === 'skip' && !winSkipLogged) {
        winSkipLogged = true;
        log('无限池自发：战斗胜利 WIN 画面 → 已触发屏幕跳过（仍等界面变化）');
      }
      if (terminal.indexOf(st) >= 0) return st;
      if (st === 'battle') {
        const now = Date.now();
        const labels = pr.labels || [];
        const popupOpen = isPopup(labels);
        if (!rescueDone) {
          if (popupOpen) {
            if (now - lastSendTry >= 120) {
              lastSendTry = now;
              let r = 'err';
              try { r = UI.clickText('^\\s*救\\s*援\\s*委\\s*托\\s*$|^\\s*救\\s*援\\s*依\\s*頼\\s*$'); } catch (e) { r = 'err'; }
              if (r === 'ok') {
                rescueDone = true;
                log('无限池自发：已点「救援委托」发出救援（进入战斗 ' + ((Date.now() - t0) / 1000).toFixed(2) + 's）');
                await sleep(80);
              } else if (r === 'disabled') {
                rescueDone = true;
                log('无限池自发：救援委托按钮已不可点（按已发过处理）');
              } else if (!sendWarned && now - t0 > 5000) {
                sendWarned = true;
                log('无限池自发：救援弹窗已打开，但「救援委托」暂时没点到（' + r + '），继续重试', 'WARN');
              }
            }
          } else {
            if (rescueClickedAt === 0 || now - rescueClickedAt >= 300) {
              rescueClickedAt = now;
              let r = 'err';
              try { r = UI.clickText('^\\s*救\\s*援\\s*$'); } catch (e) { r = 'err'; }
              if (r === 'ok') {
                if (!rescueLogged) {
                  rescueLogged = true;
                  log('无限池自发：已点「救援」（进入战斗 ' + ((Date.now() - t0) / 1000).toFixed(2) + 's）');
                }
              } else if (r === 'disabled') {
                rescueDone = true;
                log('无限池自发：救援按钮已不可点（按已发过处理）');
              } else if (now - rescueWarnAt >= 5000 && now - t0 > 3000) {
                rescueWarnAt = now;
                log('无限池自发：还没点到「救援」（' + r + '），继续重试', 'WARN');
              }
            }
            if (now - t0 > 10000 && !giveupLogged) {
              giveupLogged = true;
              log('无限池自发：10 秒内没点到「救援」，继续等战斗结束（不影响本场战斗）', 'WARN');
            }
          }
        }
      } else if (st !== 'loading' && Date.now() - lastNote >= 15000) {
        lastNote = Date.now();
        log('无限池自发：等待战斗/结算（已 ' + Math.floor((Date.now() - t0) / 1000) + 's，当前 ' + label(st) + '）');
      }
      await sleep(60);
    }
    throw new Error('无限池自发：战斗超过 15 分钟没有响应');
  }

  async function runPoolSelfhost(cfg) {
    const fallbackExtra = cfg.fallbackExtra !== false;
    log('无限池自发：开始（节点/接口，不使用截图检索；发救援沿用战斗节点流程）');
    log('无限池自发：支持从团体战救援列表自动召唤 EXTRA，也支持从编队页继续再战');
    if (fallbackExtra) log('无限池自发：次数用完/召唤素材耗尽/体力不足时，自动转去刷 0 消耗 EXTRA 支援');
    else log('无限池自发：未开启 EXTRA 支援兜底，资源耗尽后按原规则停止');
    const handleShortfall = async function (reason) {
      if (fallbackExtra) {
        log('无限池自发：出现「' + reason + '」→ 自动转去刷 0 消耗 EXTRA 支援', 'OK');
        state.forceReconnect = true;
        const tag = 'EXTRA支援';
        const keep = state.rounds;
        if (!(await recoverToRaidList(tag, { preferHomeRaid: false }))) throw new Error(tag + '：转 EXTRA 时无法回到团体战救援列表');
        if (!(await ensureExtraFilter(tag))) throw new Error(tag + '：无法把筛选切换为仅 EXTRA（当前活动没有可用的 EXTRA 难度筛选）');
        await runSupport({
          poolSupport: true, extraOnly: true, maxPeople: Math.max(1, Number(cfg.maxPeople) || 2),
          manualFilter: true, autoDrink: false, drinkScope: 'event_only', fallbackExtra: false,
          _keepRounds: keep
        });
        return;
      }
      log('无限池自发：出现「' + reason + '」，无法再战 → 循环结束', 'OK');
    };
    let lastState = '';
    let otherSince = 0;
    let infoSince = 0;
    let cycles = 0;
    let poolResumePending = !!cfg._resumeAfterReconnect;
    let poolResumeAttempts = 0;
    state.rounds = 0;
    status();
    while (true) {
      checkStop();
      let pr = {};
      try { pr = UI.questProbe(false, true) || {}; } catch (e) { pr = {}; }
      let st = pr.screen || 'other';
      try { if (!st || st === 'other') st = UI.questScreen(); } catch (e) {}
      noteScreen(st);
      if (st !== lastState) {
        log('无限池自发：当前界面 ' + label(st));
        lastState = st;
        otherSince = 0;
        infoSince = 0;
      }
      if (st === 'resume') {
        let rr = 'err';
        try { rr = UI.tapResumeBattle(); } catch (e) { rr = 'err:' + stringifyErr(e); }
        log('无限池自发：检测到「有出击中的战斗，要重启战斗吗？」→ 点「重启」：' + rr, 'WARN');
        await sleep(700);
        continue;
      }
      if (st === 'list' && poolResumePending) {
        let rr0 = 'err';
        try { rr0 = await UI.tapOwnJoinedRoom(); } catch (e) { rr0 = 'err:' + stringifyErr(e); }
        if (rr0 === 'no_entry') {
          poolResumePending = false;
          log('掉线重连：列表里没有自己的参战中房间 → 按正常流程进行', 'WARN');
        } else if (rr0 === 'ok') {
          poolResumePending = false;
          log('掉线重连：发现自己的参战中房间 → 已点参战，返回原战斗', 'OK');
          await sleep(600);
          continue;
        } else {
          poolResumeAttempts++;
          if (poolResumeAttempts === 1 || poolResumeAttempts % 10 === 0) {
            log('掉线重连：点自己的参战中房间未成功（' + rr0 + '），继续重试', 'WARN');
          }
          if (poolResumeAttempts >= 40) {
            poolResumePending = false;
            log('掉线重连：多次未能回到原战斗 → 改为正常流程', 'WARN');
          }
          await sleep(350);
          continue;
        }
      }
      if (st === 'limit') {
        const reason = poolShortfallReason() || '挑战次数不足';
        await handleShortfall(reason);
        return;
      }
      if (st === 'ap_popup' || st === 'ap_qty') {
        await handleShortfall('AP 体力不足');
        return;
      }
      if (st === 'rp') {
        await handleShortfall('RP 体力不足');
        return;
      }
      if (st === 'reward_warn') {
        let rw = 'no_popup';
        try { rw = UI.dismissRewardWarn(); } catch (e) { rw = 'err'; }
        log('无限池自发：出现团体战奖励条件提示 → 点 OK：' + rw);
        await sleep(220);
        continue;
      }
      if (st === 'full') {
        try { UI.dismissInformation(); } catch (e) {}
        throw new Error('无限池自发：房间人数已满，已停止');
      }
      if (st === 'info') {
        if (reconnectApplies()) {
          if (!infoSince) infoSince = Date.now();
          if (Date.now() - infoSince < 12000) { await sleep(150); continue; }
        }
        let labs = [];
        try { labs = UI.activeLabels(30) || []; } catch (e) {}
        log('无限池自发：出现提示弹窗：' + (labs.slice(-10).join(' / ') || 'info'), 'WARN');
        throw new Error('无限池自发：出现提示弹窗，已停止；请处理游戏内提示后再开始');
      }
      if (st === 'list') {
        otherSince = 0;
        const nxt = await poolOpenSummon();
        if (nxt === 'full' || nxt === 'info') continue;
        continue;
      }
      if (st === 'summon') {
        otherSince = 0;
        const sr = await poolSummonExtra();
        if (sr === 'no_material') {
          await handleShortfall('召唤素材不足（EXTRA 已选中但「召唤」按钮不可点）');
          return;
        }
        continue;
      }
      if (st === 'team') {
        otherSince = 0;
        await poolTeamSortie();
        continue;
      }
      if (st === 'confirm') {
        otherSince = 0;
        await poolClickUntil('^\\s*决\\s*定\\s*$|^\\s*決\\s*定\\s*$', '出击确认·决定', 'confirm',
          ['battle', 'team', 'result', 'rank', 'loot', 'limit', 'ap_popup', 'ap_qty', 'full', 'info', 'rp', 'reward_warn'], 20000);
        continue;
      }
      if (st === 'battle') {
        otherSince = 0;
        await poolSelfhostBattle(true);
        continue;
      }
      if (st === 'result') {
        otherSince = 0;
        await captureMvpResult();
        cycles++;
        state.rounds = cycles;
        log('第 ' + cycles + ' 轮打完', 'OK');
        status({ rounds: cycles });
        await poolClickUntil('^\\s*确\\s*认\\s*$|^\\s*確\\s*認\\s*$', '参加者一览·确认', 'result',
          ['rank', 'loot', 'limit', 'confirm', 'ap_popup', 'ap_qty'], 20000);
        continue;
      }
      if (st === 'rank') {
        otherSince = 0;
        await poolClickUntil('^\\s*前\\s*往\\s*下\\s*一\\s*页\\s*$|^\\s*前\\s*往\\s*下\\s*一\\s*頁\\s*$|^\\s*次\\s*の\\s*ペ\\s*ー\\s*ジ\\s*$',
          '结算页·前往下一页', 'rank', ['loot', 'limit', 'result'], 20000);
        continue;
      }
      if (st === 'loot') {
        otherSince = 0;
        let shortfall = poolShortfallReason();
        if (shortfall) {
          await handleShortfall(shortfall);
          return;
        }
        const againRe = '^\\s*再\\s*战\\s*$|^\\s*再\\s*戰\\s*$|^\\s*再\\s*戦\\s*$|^\\s*も\\s*う\\s*一\\s*度\\s*$';
        let canAgain = false;
        try { canAgain = UI.textState(againRe) === 'enabled'; } catch (e) { canAgain = false; }
        if (canAgain) {
          const nxt = await poolClickUntil(againRe, '获得道具·再战', 'loot',
            ['confirm', 'limit', 'result', 'rank', 'ap_popup', 'ap_qty', 'battle', 'team', 'full', 'info', 'rp'], 20000);
          if (nxt === 'loot') {
            shortfall = poolShortfallReason();
            if (shortfall) {
              await handleShortfall(shortfall);
              return;
            }
          }
        } else {
          log('无限池自发：获得道具页没有「再战」→ 点「前往团体战」回列表，准备再次召唤 EXTRA');
          await poolClickUntil(
            '^\\s*前\\s*往\\s*团\\s*体\\s*战\\s*(?:>>|››|»)?\\s*$|^\\s*前\\s*往\\s*團\\s*體\\s*戰\\s*(?:>>|››|»)?\\s*$|^\\s*団\\s*体\\s*戦\\s*へ',
            '获得道具·前往团体战', 'loot',
            ['list', 'summon', 'team', 'confirm', 'limit', 'result', 'rank', 'ap_popup', 'ap_qty', 'battle', 'full', 'info', 'rp'],
            20000, UI.tapLootToRaid ? function () { return UI.tapLootToRaid(false); } : null);
        }
        continue;
      }
      if (st === 'loading') {
        await sleep(55);
        continue;
      }
      if (!otherSince) otherSince = Date.now();
      if (st === 'info' && reconnectApplies() && !infoSince) infoSince = Date.now();
      if (reconnectApplies() && (st === 'info' || st === 'other')) {
        const grace = st === 'info' ? 12000 : 12000;
        if (Date.now() - otherSince > grace) {
          log('无限池自发：当前界面「' + label(st) + '」不在正常流程 → 交回掉线重连归位', 'WARN');
          throw new Error('__RECONNECT__');
        }
      } else if (Date.now() - otherSince > 30000) {
        throw new Error('无限池自发：当前界面认不出来，请先把游戏停在团体战救援列表（能看到「前往团体战召唤」）或编队页（能看到 FULL AUTO 和「出击」）再开始');
      }
      await sleep(80);
    }
  }

  // ---------------- 关卡连战 · 极速模式 ----------------
  async function ensureQuestBoost(initialState) {
    let taps = 0;
    let lastLogged = '';
    for (let i = 0; i < 80; i++) {
      checkStop();
      let st = UI.questNormalScreen();
      if (st !== initialState && st !== 'ap_popup' && st !== 'ap_qty') return st;
      if (st === 'ap_popup' || st === 'ap_qty') {
        log('关卡连战：体力不足出现 AP 弹窗 → 不使用体力药，停止', 'OK');
        return 'stop';
      }
      let info = {};
      try { info = UI.questBoostInfo() || {}; } catch (e) { info = {}; }
      if (!info.ok) { await sleep(120); continue; }
      let maxMult = info.maxMult;
      if (maxMult != null) maxMult = Math.max(1, Math.min(6, Number(maxMult)));
      let costs = info.costs || [];
      let ap = info.ap;
      if (ap == null) { try { ap = (UI.getAP() || {}).value; } catch (e) {} }
      let target = maxMult != null ? maxMult : 4;
      if (target > 6) target = 6;
      if (ap != null && costs.length) {
        let affordable = null;
        const top = Math.min(6, costs.length, target);
        for (let m = top; m >= 1; m--) {
          const c = costs[m - 1];
          if (c != null && Number(c) <= Number(ap)) { affordable = m; break; }
        }
        if (affordable == null) {
          log(`关卡连战：体力不足，连 ×1 都不够（需要 ${costs[0]} AP，当前 ${Math.floor(Number(ap))} AP）→ 停止`, 'OK');
          return 'stop';
        }
        if (affordable < target) {
          const key = 'down:' + target + ':' + affordable;
          if (lastLogged !== key) {
            lastLogged = key;
            log(`关卡连战：当前 ${Math.floor(Number(ap))} AP 不足以支撑 ×${target} → 自动按当前最高可打倍率 ×${affordable} 继续（不使用体力药）`);
          }
          target = affordable;
        }
      }
      if (info.auto === 'off') {
        try { UI.questToggleAuto(); } catch (e) {}
        log('关卡连战：FULL AUTO 是关的 → 点一下打开');
        await sleep(350);
        continue;
      }
      const cur = info.count;
      if (cur == null) { await sleep(120); continue; }
      const wantCount = target - 1;
      const cost = costs[wantCount] != null ? costs[wantCount] : null;
      if (cost != null && ap != null && Number(cost) > Number(ap)) {
        log(`关卡连战：体力不足（×${target} 需要 ${cost} AP，当前 ${ap} AP）→ 停止`, 'OK');
        return 'stop';
      }
      if (cur === wantCount) {
        log(`关卡连战：FULL AUTO、AP 加乘 ×${target} 已就位（本关最高 ×${maxMult == null ? '?' : maxMult}）`);
        return true;
      }
      if (info.interact === false) {
        log('关卡连战：AP 加乘按钮不可用，停止', 'STOP');
        return 'stop';
      }
      taps++;
      if (taps > 24) {
        log('关卡连战：AP 倍率调整次数过多，没能调到 ×' + target, 'STOP');
        return 'stop';
      }
      let r = 'err';
      try { r = UI.questBoostTap(); } catch (e) { r = 'err'; }
      if (r !== 'ok') { log('关卡连战：点 AP 加乘按钮失败（' + r + '）', 'WARN'); await sleep(200); continue; }
      const waitUntil = Date.now() + 1200;
      while (Date.now() < waitUntil) {
        checkStop();
        await sleep(80);
        const st2 = UI.questNormalScreen();
        if (st2 === 'ap_popup' || st2 === 'ap_qty') break;
        if (st2 !== initialState) return st2;
        let info2 = {};
        try { info2 = UI.questBoostInfo() || {}; } catch (e) {}
        if (info2.count === wantCount) break;
      }
    }
    log('关卡连战：调整 AP 倍率超时，停止', 'STOP');
    return 'stop';
  }

  async function waitQuestChange(oldState, timeoutMs) {
    const deadline = Date.now() + timeoutMs;
    while (Date.now() < deadline) {
      checkStop();
      let pr = {};
      try { pr = UI.questNormalProbe(true) || {}; } catch (e) { pr = {}; }
      const st = pr.screen || UI.questNormalScreen();
      if (st !== oldState) return st;
      await sleep(70);
    }
    let last = 'other';
    try { last = UI.questNormalProbe(true).screen || UI.questNormalScreen(); } catch (e) {}
    return last;
  }

  async function runQuest(cfg) {
    log('关卡连战：开始（桥接口极速模式，自动选择当前最高倍率，不使用体力药）');
    state.rounds = 0;
    let lastState = '';
    let counted = true;
    let otherSince = 0;
    let battleSince = 0;
    let loadingSince = 0;
    let resultWaitSince = 0;
    let lastWinSkip = 0;
    status();

    while (true) {
      checkStop();
      let pr = {};
      try { pr = (UI.questNormalProbe ? UI.questNormalProbe(true) : {}) || {}; } catch (e) { pr = {}; }
      let st = pr.screen || 'other';
      noteScreen(st);
      if (st !== lastState) {
        lastState = st;
        otherSince = 0;
        if (st === 'battle') { counted = false; battleSince = Date.now(); loadingSince = 0; }
        else battleSince = 0;
        if (st === 'loading') loadingSince = Date.now(); else loadingSince = 0;
        if (st === 'result_wait') resultWaitSince = Date.now(); else resultWaitSince = 0;
        status({ screen: st });
      }
      if (st === 'limit') {
        log('关卡连战：出现「挑战次数不足，无法再次战斗」→ 任务完成', 'OK');
        return;
      }
      if (st === 'reward_warn') {
        otherSince = 0;
        try { UI.dismissRewardWarn(); } catch (e) {}
        log('关卡连战：出现奖励条件提示 → 已点 OK');
        await sleep(220);
        continue;
      }
      if (st === 'ap_popup' || st === 'ap_qty' || st === 'rp') {
        otherSince = 0;
        log('关卡连战：出现 AP 恢复弹窗（体力不足）→ 不使用体力药，任务完成', 'OK');
        return;
      }
      if (st === 'full') {
        otherSince = 0;
        throw new Error('关卡连战：出现人数已满提示，已停止');
      }
      if (st === 'info' || st === 'other') {
        const now = Date.now();
        if (!otherSince) otherSince = now;
        const waitNeed = st === 'info' ? 4000 : 8000;
        if (now - otherSince >= waitNeed) {
          log('关卡连战：当前页面（' + st + '）持续 ' + Math.floor((now - otherSince) / 1000) + ' 秒不在正常流程', 'WARN');
        }
        if (st === 'info' && now - otherSince >= 20000) {
          try { UI.dismissInformation(); } catch (e) {}
          throw new Error('关卡连战：出现提示弹窗且持续 20 秒，已停止');
        }
        if (st === 'other' && now - otherSince > 45000) {
          throw new Error('关卡连战：当前界面认不出来（' + st + '）；请先把游戏停在编队页或出击确认弹窗再开始');
        }
        await sleep(100);
        continue;
      }
      if (st === 'team') {
        otherSince = 0;
        const r = await ensureQuestBoost('team');
        if (r !== true) {
          if (r === 'stop') return;
          continue;
        }
        if (UI.questNormalScreen() !== 'team') continue;
        let sr = 'err';
        try { sr = await UI.teamSortie(); } catch (e) { sr = 'err:' + stringifyErr(e); }
        if (String(sr).indexOf('ok') === 0) {
          log('关卡连战：编队页点「出击」');
          const nxt = await waitQuestChange('team', 12000);
          if (nxt === 'team') { log('关卡连战：点了出击后仍停在编队页，稍后重试', 'WARN'); await sleep(400); }
        } else if (sr === 'sortie_disabled') {
          log('关卡连战：编队页「出击」按钮暂时不可点，等待…', 'WARN');
          await sleep(300);
        } else if (sr !== 'no_team') {
          log('关卡连战：编队页点「出击」失败（' + sr + '）', 'WARN');
          await sleep(250);
        }
        continue;
      }
      if (st === 'confirm') {
        otherSince = 0;
        const r = await ensureQuestBoost('confirm');
        if (r !== true) {
          if (r === 'stop') return;
          continue;
        }
        if (UI.questNormalScreen() !== 'confirm') continue;
        let sr = 'err';
        try { sr = UI.questConfirmSortie(); } catch (e) { sr = 'err'; }
        if (sr === 'ok') {
          log('关卡连战：出击确认弹窗点「出击」');
          const nxt = await waitQuestChange('confirm', 12000);
          if (nxt === 'confirm') { log('关卡连战：点了出击后仍停在确认弹窗，稍后重试', 'WARN'); await sleep(400); }
        } else if (sr === 'disabled') {
          const st2 = UI.questNormalScreen();
          if (st2 === 'ap_popup' || st2 === 'ap_qty') continue;
          log('关卡连战：确认弹窗「出击」按钮暂时不可点，等待…', 'WARN');
          await sleep(300);
        } else if (sr !== 'no_popup') {
          log('关卡连战：确认弹窗点「出击」失败（' + sr + '）', 'WARN');
          await sleep(250);
        }
        continue;
      }
      if (st === 'battle') {
        otherSince = 0;
        if (!battleSince) battleSince = Date.now();
        if (Date.now() - battleSince > 900000) {
          throw new Error('关卡连战：战斗超过 15 分钟没有响应');
        }
        if (pr.skip === 'skip' && Date.now() - lastWinSkip > 1000) {
          lastWinSkip = Date.now();
          log('关卡连战：战斗胜利 WIN 画面 → 已触发屏幕跳过');
        }
        await sleep(50);
        continue;
      }
      if (st === 'result_next') {
        otherSince = 0;
        if (!counted) {
          state.rounds++;
          counted = true;
          log('第 ' + state.rounds + ' 轮打完');
          status({ rounds: state.rounds });
        }
        let rr = 'err';
        try { rr = UI.questResultNext(); } catch (e) { rr = 'err'; }
        if (rr === 'ok') { log('关卡连战：结算页点「前往下一页」'); await sleep(350); }
        else if (rr === 'disabled') await sleep(200);
        else await sleep(200);
        continue;
      }
      if (st === 'result_loot') {
        otherSince = 0;
        if (!counted) {
          state.rounds++;
          counted = true;
          log('第 ' + state.rounds + ' 轮打完');
          status({ rounds: state.rounds });
        }
        let rr = 'err';
        try { rr = UI.questResultRetry(); } catch (e) { rr = 'err'; }
        if (rr === 'ok') {
          log('关卡连战：获得道具页点「再战」');
          await waitQuestChange('result_loot', 10000);
        } else if (rr === 'disabled') await sleep(200);
        else await sleep(200);
        continue;
      }
      if (st === 'result_wait') {
        if (!resultWaitSince) resultWaitSince = Date.now();
        if (Date.now() - resultWaitSince > 30000) {
          throw new Error('关卡连战：结算弹窗等待超过 30 秒，已停止');
        }
        if (pr.skip === 'skip') log('关卡连战：结算过渡 → 已触发屏幕跳过结算动画');
        await sleep(50);
        continue;
      }
      if (st === 'loading') {
        if (!loadingSince) loadingSince = Date.now();
        if (Date.now() - loadingSince > 120000) {
          throw new Error('关卡连战：加载超过 120 秒还没恢复，判定为掉线');
        }
        await sleep(80);
        continue;
      }
      if (!otherSince) otherSince = Date.now();
      if (Date.now() - otherSince > 45000) {
        throw new Error('关卡连战：当前界面认不出来（' + st + '）；请先把游戏停在编队页或出击确认弹窗再开始');
      }
      await sleep(100);
    }
  }

  // ---------------- 能力锻造（国际服简体） ----------------
  function rrCC() {
    function search(win) {
      try {
        if (win.cc && win.cc.director) return win.cc;
        const frames = win.document.querySelectorAll('iframe');
        for (let i = 0; i < frames.length; i++) {
          const found = search(frames[i].contentWindow);
          if (found) return found;
        }
      } catch (e) {}
      return null;
    }
    return search(window);
  }
  function rrPath(node) {
    const parts = [];
    let cur = node;
    while (cur) { parts.unshift(cur.name || ''); cur = cur.parent; }
    return parts.join('/');
  }
  function rrWalk(node, fn) {
    if (!node || !node.activeInHierarchy) return false;
    if (fn(node)) return true;
    const children = node.children;
    if (children) {
      for (let i = 0; i < children.length; i++) {
        if (rrWalk(children[i], fn)) return true;
      }
    }
    return false;
  }
  function rrFindComp(cc, scene, cls) {
    let found = null;
    rrWalk(scene, function (n) {
      const comps = n._components || [];
      for (let i = 0; i < comps.length; i++) {
        let cl = '';
        try { cl = cc.js.getClassName(comps[i]) || ''; } catch (e) {}
        if (cl === cls) { found = comps[i]; return true; }
      }
      return false;
    });
    return found;
  }
  function rrBtnState(b) {
    if (!b) return null;
    const node = b.node || null;
    return {
      name: node ? (node.name || '') : '',
      active: !!(node && node.activeInHierarchy),
      interactable: b.interactable !== false,
      enable: b._enable !== false,
      has_tap: typeof b._tapEventFunc === 'function',
      path: node ? rrPath(node) : ''
    };
  }
  function rrClickBtn(b, label) {
    if (!b) return { ok: false, error: label + '_not_found' };
    const node = b.node || null;
    if (!node || !node.activeInHierarchy) return { ok: false, error: label + '_inactive' };
    if (b.interactable === false) return { ok: false, error: label + '_not_interactable' };
    if (b._enable === false) return { ok: false, error: label + '_disabled' };
    if (typeof b._tapEventFunc !== 'function') return { ok: false, error: label + '_no_tap' };
    try { b._tapEventFunc(); return { ok: true, label: label }; }
    catch (e) { return { ok: false, error: label + '_tap_exception:' + stringifyErr(e) }; }
  }
  function rrNodeText(cc, n) {
    let out = '';
    if (!n) return '';
    try {
      if (n.getComponent) {
        const lb = n.getComponent(cc.Label);
        if (lb && lb.string !== undefined && lb.string !== null) return String(lb.string);
      }
    } catch (e) {}
    rrWalk(n, function (x) {
      if (out) return true;
      try {
        const l2 = x.getComponent ? x.getComponent(cc.Label) : null;
        if (l2 && l2.string !== undefined && l2.string !== null && String(l2.string) !== '') {
          out = String(l2.string); return true;
        }
      } catch (e) {}
      return false;
    });
    return out;
  }
  function rrLabels(cc) {
    const scene = cc.director.getScene();
    if (!scene) return [];
    const out = [];
    rrWalk(scene, function (n) {
      let text = '';
      try {
        const lb = n.getComponent ? n.getComponent(cc.Label) : null;
        if (lb && lb.string !== undefined && lb.string !== null) text = String(lb.string);
        if (!text) {
          const rt = (cc.RichText && n.getComponent) ? n.getComponent(cc.RichText) : null;
          if (rt && rt.string !== undefined && rt.string !== null) text = String(rt.string);
        }
      } catch (e) {}
      if (text !== '') out.push({ text: text, path: rrPath(n), name: n.name || '' });
      return false;
    });
    return out;
  }
  function rrFortifyState() {
    try {
      const cc = rrCC();
      if (!cc) return { ok: false, error: 'cc_not_found' };
      const scene = cc.director.getScene();
      if (!scene) return { ok: false, error: 'no_scene' };
      const win = rrFindComp(cc, scene, 'UnitAccessoryFortifyResult');
      const pop = rrFindComp(cc, scene, 'UnitAccessoryRedoConfirmPopup');
      return {
        ok: true,
        has_result: !!win,
        animation_state: win ? win._animationState : null,
        select_states: win ? win._selectStates : null,
        reroll: rrBtnState(win ? win.rerollButton : null),
        reroll_grayout: !!(win && win.rerollGrayOutNode && win.rerollGrayOutNode.activeInHierarchy),
        decide: rrBtnState(win ? win.decideButton : null),
        has_popup: !!pop,
        popup_decide: rrBtnState(pop ? pop.decideButton : null),
        popup_close: rrBtnState(pop ? pop.closeButton : null)
      };
    } catch (e) { return { ok: false, error: stringifyErr(e) }; }
  }
  function rrClickUI(kind) {
    try {
      const cc = rrCC();
      if (!cc) return { ok: false, error: 'cc_not_found' };
      const scene = cc.director.getScene();
      if (!scene) return { ok: false, error: 'no_scene' };
      if (kind === 'redo') {
        const win = rrFindComp(cc, scene, 'UnitAccessoryFortifyResult');
        if (!win) return { ok: false, error: 'result_screen_not_found' };
        return rrClickBtn(win.rerollButton, 'redo');
      }
      if (kind === 'confirm') {
        const pop = rrFindComp(cc, scene, 'UnitAccessoryRedoConfirmPopup');
        if (!pop) return { ok: false, error: 'popup_not_found' };
        return rrClickBtn(pop.decideButton, 'confirm');
      }
      if (kind === 'cancel') {
        const pop2 = rrFindComp(cc, scene, 'UnitAccessoryRedoConfirmPopup');
        if (!pop2) return { ok: false, error: 'popup_not_found' };
        return rrClickBtn(pop2.closeButton, 'cancel');
      }
      const names = {
        redo: ['RedoButton', 'UnitAccessoryFortifyResult'],
        confirm: ['DecisionButton', 'UnitAccessoryRedoConfirmPopup'],
        cancel: ['CancelButton', 'UnitAccessoryRedoConfirmPopup']
      };
      const spec = names[kind] || [kind, ''];
      const buttonName = spec[0], pathNeedle = spec[1];
      let tcomp = null;
      rrWalk(scene, function (n) {
        if ((n.name || '') !== buttonName) return false;
        if (pathNeedle && rrPath(n).indexOf(pathNeedle) === -1) return false;
        const comps = n._components || [];
        for (let i = 0; i < comps.length; i++) {
          if (typeof comps[i]._tapEventFunc === 'function') { tcomp = comps[i]; return true; }
        }
        return false;
      });
      if (!tcomp) return { ok: false, error: 'not_found' };
      return rrClickBtn(tcomp, kind + '_fallback');
    } catch (e) { return { ok: false, error: stringifyErr(e) }; }
  }
  function rrForgeState() {
    try {
      const cc = rrCC();
      if (!cc) return { ok: false, error: 'cc_not_found' };
      const scene = cc.director.getScene();
      if (!scene) return { ok: false, error: 'no_scene' };
      const win = rrFindComp(cc, scene, 'UnitAccessoryFortifyResult');
      const pop = rrFindComp(cc, scene, 'UnitAccessoryRedoConfirmPopup');
      const openPop = rrFindComp(cc, scene, 'SlotOpenConfirmPopup');
      const layerC = rrFindComp(cc, scene, 'UnitCharacterForgingContentsLayer');
      const layerS = rrFindComp(cc, scene, 'UnitSummonForgingContentsLayer');
      const layer = layerS || layerC;
      const objType = layerC ? '魂友' : (layerS ? '神器' : '');
      const matC = rrFindComp(cc, scene, 'UnitDetailCharacterFortifyMaterialContent');
      const matS = rrFindComp(cc, scene, 'UnitDetailSummonFortifyMaterialContent');
      const mat = matS || matC;
      const slots = [];
      if (layer && layer._slots) {
        for (let i = 0; i < layer._slots.length; i++) {
          const s = layer._slots[i];
          slots.push({
            locked: !!(s.LockNode && s.LockNode.activeInHierarchy),
            selected: !!(s.selectNode && s.selectNode.activeInHierarchy),
            unlock_active: !!(s.unlockButton && s.unlockButton.node && s.unlockButton.node.activeInHierarchy),
            ability: rrNodeText(cc, s.abilityName)
          });
        }
      }
      const selItems = [];
      if (layer && layer._selectItems) {
        for (let j = 0; j < layer._selectItems.length; j++) {
          const it = layer._selectItems[j];
          selItems.push(it ? { itemType: it.itemType, itemId: it.itemId } : null);
        }
      }
      return {
        ok: true,
        screen: win ? 'result' : (layer ? 'forge' : 'none'),
        object_type: objType,
        has_result: !!win,
        animation_state: win ? win._animationState : null,
        select_states: win ? win._selectStates : null,
        reroll: rrBtnState(win ? win.rerollButton : null),
        reroll_grayout: !!(win && win.rerollGrayOutNode && win.rerollGrayOutNode.activeInHierarchy),
        decide: rrBtnState(win ? win.decideButton : null),
        has_popup: !!pop,
        popup_decide: rrBtnState(pop ? pop.decideButton : null),
        popup_close: rrBtnState(pop ? pop.closeButton : null),
        popup_slot_open: !!openPop,
        popup_slot_execute: rrBtnState(openPop ? openPop.executeButton : null),
        popup_slot_close: rrBtnState(openPop ? openPop.closeButton : null),
        slot_num: layer ? layer._selectSlotNum : null,
        slots: slots,
        selected_items: selItems,
        fortify: rrBtnState(mat ? mat.fortifyButton : null)
      };
    } catch (e) { return { ok: false, error: stringifyErr(e) }; }
  }
  function rrForgeAction(kind, payload) {
    try {
      const p = Object.assign({ kind: kind }, payload || {});
      const cc = rrCC();
      if (!cc) return { ok: false, error: 'cc_not_found' };
      const scene = cc.director.getScene();
      if (!scene) return { ok: false, error: 'no_scene' };
      function getForgeLayer() {
        return rrFindComp(cc, scene, 'UnitSummonForgingContentsLayer') || rrFindComp(cc, scene, 'UnitCharacterForgingContentsLayer');
      }
      function getForgeMat() {
        return rrFindComp(cc, scene, 'UnitDetailSummonFortifyMaterialContent') || rrFindComp(cc, scene, 'UnitDetailCharacterFortifyMaterialContent');
      }
      const k = p.kind;
      if (k === 'select_slot') {
        const layer = getForgeLayer();
        if (!layer) return { ok: false, error: 'forge_layer_not_found' };
        const slot = parseInt(p.slot, 10) || 0;
        const s = layer._slots && layer._slots[slot - 1];
        if (!s) return { ok: false, error: 'slot_not_found' };
        if (s.LockNode && s.LockNode.activeInHierarchy) return { ok: false, error: 'slot_locked' };
        const r = rrClickBtn(s.forgingButton, 'slot_button');
        if (!r.ok) return r;
        return { ok: true, slot_num: layer._selectSlotNum };
      }
      if (k === 'select_material') {
        const layer2 = getForgeLayer();
        if (!layer2) return { ok: false, error: 'forge_layer_not_found' };
        const catMap = { '攻击': 'atkItemParentNode', '防御': 'defItemParentNode', '体力': 'supItemParentNode', '其他': 'otherItemParentNode' };
        const tierMap = { '金书': 2, '银书': 1, '铜书': 0, '金': 2, '银': 1, '铜': 0 };
        const pk = catMap[p.category];
        const ti = tierMap[p.tier];
        if (!pk || ti === undefined) return { ok: false, error: 'bad_material_config' };
        const parent = layer2[pk];
        if (!parent || !parent.children || parent.children.length <= ti) return { ok: false, error: 'material_parent_missing' };
        let ic = null;
        rrWalk(parent.children[ti], function (n) {
          const arr = n._components || [];
          for (let i = 0; i < arr.length; i++) {
            if (cc.js.getClassName(arr[i]) === 'ItemIcon') { ic = arr[i]; return true; }
          }
          return false;
        });
        if (!ic) return { ok: false, error: 'item_icon_not_found' };
        if (typeof ic._iconTapEvent !== 'function') return { ok: false, error: 'item_icon_no_tap' };
        ic._iconTapEvent();
        const sl = layer2._selectSlotNum || 1;
        const sel = layer2._selectItems && layer2._selectItems[sl - 1];
        if (!sel) return { ok: false, error: 'material_not_selected' };
        return { ok: true, slot_num: sl, item: sel, itemId: sel.itemId };
      }
      if (k === 'fortify') {
        const layer3 = getForgeLayer();
        const mat = getForgeMat();
        if (!layer3 || !mat) return { ok: false, error: 'forge_ui_not_found' };
        const sl3 = layer3._selectSlotNum || 1;
        const sel3 = layer3._selectItems && layer3._selectItems[sl3 - 1];
        if (!sel3) return { ok: false, error: 'material_not_selected' };
        return rrClickBtn(mat.fortifyButton, 'fortify');
      }
      if (k === 'select_after') {
        const winA = rrFindComp(cc, scene, 'UnitAccessoryFortifyResult');
        if (!winA) return { ok: false, error: 'result_screen_not_found' };
        let btnA = null;
        rrWalk(winA.node, function (n) {
          const pathA = rrPath(n);
          if (pathA.indexOf('StatusSelectGroup/AfterStatus/') >= 0 && (n.name || '') === 'SelectButton') {
            const ca = n._components || [];
            for (let ia = 0; ia < ca.length; ia++) {
              if (typeof ca[ia]._tapEventFunc === 'function') { btnA = ca[ia]; return true; }
            }
          }
          return false;
        });
        if (!btnA) return { ok: false, error: 'select_after_not_found' };
        return rrClickBtn(btnA, 'select_after');
      }
      if (k === 'decide_result') {
        const win = rrFindComp(cc, scene, 'UnitAccessoryFortifyResult');
        if (!win) return { ok: false, error: 'result_screen_not_found' };
        return rrClickBtn(win.decideButton, 'result_decide');
      }
      if (k === 'unlock_slot') {
        const layer4 = getForgeLayer();
        if (!layer4) return { ok: false, error: 'forge_layer_not_found' };
        const slot4 = parseInt(p.slot, 10) || 0;
        const s4 = layer4._slots && layer4._slots[slot4 - 1];
        if (!s4) return { ok: false, error: 'slot_not_found' };
        if (!s4.LockNode || !s4.LockNode.activeInHierarchy) return { ok: true, already_unlocked: true };
        return rrClickBtn(s4.unlockButton, 'slot_unlock');
      }
      if (k === 'confirm_unlock') {
        const popU = rrFindComp(cc, scene, 'SlotOpenConfirmPopup');
        if (!popU) return { ok: false, error: 'slot_open_popup_not_found' };
        return rrClickBtn(popU.executeButton, 'slot_open_execute');
      }
      if (k === 'close_unlock') {
        const popC = rrFindComp(cc, scene, 'SlotOpenConfirmPopup');
        if (!popC) return { ok: false, error: 'slot_open_popup_not_found' };
        return rrClickBtn(popC.closeButton, 'slot_open_close');
      }
      return { ok: false, error: 'unknown_action' };
    } catch (e) { return { ok: false, error: stringifyErr(e) }; }
  }
  function rrButtonReady(btn) {
    if (!btn) return false;
    return !!(btn.active && btn.has_tap && btn.interactable !== false && btn.enable !== false);
  }
  function rrExtractAfterStatus(labels) {
    let statusName = null;
    let valueNum = null;
    let hasPercent = false;
    for (let i = 0; i < labels.length; i++) {
      const lab = labels[i];
      const path = String(lab.path || '');
      const text = String(lab.text || '').trim();
      if (path.indexOf('AfterStatus') === -1 || !text) continue;
      if (path.indexOf('StatusLabel/Status/') >= 0) {
        if (statusName === null) statusName = text;
        continue;
      }
      if (path.indexOf('/ValueNum/Num') >= 0) {
        if (valueNum === null && /^-?\d+$/.test(text)) valueNum = parseInt(text, 10);
        continue;
      }
      if (path.indexOf('/ValueNum/Label') >= 0 && (text.indexOf('%') >= 0 || text.indexOf('％') >= 0)) hasPercent = true;
    }
    if (statusName === null && valueNum === null) return null;
    return { status_name: statusName, value: valueNum, has_percent: hasPercent };
  }
  function rrNormalizeStatusName(name) {
    if (!name) return name;
    let s = String(name).replace(/ /g, '').replace(/　/g, '');
    s = s.replace(/三/g, '水').replace(/六/g, '土');
    s = s.replace(/神绊技能提升/g, '神绊技能伤害提升');
    return s;
  }
  function rrParseTarget(text) {
    const s = String(text || '').trim();
    const m = s.match(/^(.*?)\s*\+\s*(-?\d+)\s*([%％]?)$/);
    if (!m) return null;
    return { ability: m[1].trim(), value: parseInt(m[2], 10), has_percent: !!m[3] };
  }
  function rrMatchesTarget(result, target) {
    if (!result || !target) return false;
    const actualName = rrNormalizeStatusName(result.status_name || '');
    const wantName = rrNormalizeStatusName(target.ability || '');
    if (!actualName || actualName !== wantName) return false;
    const actualVal = parseInt(result.value, 10);
    const wantVal = parseInt(target.value, 10);
    if (!isFinite(actualVal) || !isFinite(wantVal) || actualVal < wantVal) return false;
    return !!(result.has_percent) === !!target.has_percent;
  }
  async function rrWaitAfterScreen(timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 15000);
    while (Date.now() < deadline) {
      checkStop();
      const cc = rrCC();
      if (cc) {
        const labels = rrLabels(cc);
        for (let i = 0; i < labels.length; i++) {
          if (String(labels[i].text || '').indexOf('抽取后') >= 0) return true;
        }
      }
      await sleep(200);
    }
    return false;
  }
  async function rrWaitResultReady(timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 20000);
    let lastState = null;
    while (Date.now() < deadline) {
      checkStop();
      const st = rrFortifyState();
      if (st && st.ok && st.has_result) {
        lastState = st;
        if (st.animation_state === 2) {
          const cc = rrCC();
          const res = cc ? rrExtractAfterStatus(rrLabels(cc)) : null;
          if (res) {
            if (st.reroll_grayout) return { ok: true, result: res, state: st, can_redo: false, reason: 'grayout' };
            if (rrButtonReady(st.reroll)) return { ok: true, result: res, state: st, can_redo: true };
          }
        }
      }
      await sleep(200);
    }
    return { ok: false, reason: 'timeout', state: lastState };
  }
  async function rrWaitPopup(timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 4000);
    while (Date.now() < deadline) {
      checkStop();
      const st = rrFortifyState();
      if (st && st.ok && st.has_popup && rrButtonReady(st.popup_decide)) return st;
      await sleep(120);
    }
    return null;
  }
  async function rrWaitPopupClosed(timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 3000);
    while (Date.now() < deadline) {
      checkStop();
      const st = rrFortifyState();
      if (st && st.ok && !st.has_popup) return true;
      await sleep(150);
    }
    return false;
  }
  async function rrWaitForgeScreen(timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 10000);
    while (Date.now() < deadline) {
      checkStop();
      const st = rrForgeState();
      if (st && st.ok && st.screen === 'forge') return st;
      await sleep(200);
    }
    return null;
  }
  async function rrWaitSlotReady(slot, wantLocked, timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 10000);
    while (Date.now() < deadline) {
      checkStop();
      const st = rrForgeState();
      if (st && st.ok && st.screen === 'forge') {
        const slots = st.slots || [];
        if (slot >= 1 && slot <= slots.length && !!slots[slot - 1].locked === !!wantLocked) return st;
      }
      await sleep(200);
    }
    return null;
  }
  async function rrWaitSlotPopup(timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 4000);
    while (Date.now() < deadline) {
      checkStop();
      const st = rrForgeState();
      if (st && st.ok && st.popup_slot_open && rrButtonReady(st.popup_slot_execute)) return st;
      await sleep(120);
    }
    return null;
  }
  async function rrEnsureSlotSelected(slot) {
    const st = rrForgeState();
    if (!st || !st.ok || st.screen !== 'forge') return { ok: false, error: 'forge_screen_not_found' };
    if (st.slot_num === slot) return { ok: true };
    const res = rrForgeAction('select_slot', { slot: slot });
    if (!res || !res.ok) return { ok: false, error: (res && res.error) || 'select_slot_failed' };
    const deadline = Date.now() + 3000;
    while (Date.now() < deadline) {
      checkStop();
      const st2 = rrForgeState();
      if (st2 && st2.ok && st2.slot_num === slot) return { ok: true };
      await sleep(150);
    }
    return { ok: false, error: 'select_slot_timeout' };
  }
  async function rrUnlockSlotUI(slot) {
    log('词条栏位 ' + slot + ' 尚未解锁，点击「解锁」…');
    const res = rrForgeAction('unlock_slot', { slot: slot });
    if (!res || !res.ok) return { ok: false, error: (res && res.error) || 'unlock_click_failed' };
    const popSt = await rrWaitSlotPopup(4000);
    if (!popSt) return { ok: false, error: 'unlock_popup_timeout' };
    log('已出现栏位解锁确认框，点击 OK 确认…');
    const res2 = rrForgeAction('confirm_unlock', {});
    if (!res2 || !res2.ok) return { ok: false, error: (res2 && res2.error) || 'unlock_confirm_failed' };
    const st = await rrWaitSlotReady(slot, false, 10000);
    if (!st) {
      try { rrForgeAction('close_unlock', {}); } catch (e) {}
      return { ok: false, error: 'unlock_not_finished' };
    }
    return { ok: true };
  }
  async function rrRedoOnce() {
    let clickRes = rrClickUI('redo');
    if (!clickRes.ok) return { ok: false, error: '点击重新抽取失败：' + (clickRes.error || 'unknown') };
    let popupState = await rrWaitPopup(4000);
    if (!popupState) {
      await sleep(300);
      const redoState = rrFortifyState();
      if (redoState && redoState.ok && redoState.has_result && rrButtonReady(redoState.reroll)) {
        log('确认框未出现，重试点击重新抽取', 'WARN');
        clickRes = rrClickUI('redo');
        if (!clickRes.ok) return { ok: false, error: '重试点击重新抽取失败：' + (clickRes.error || 'unknown') };
        popupState = await rrWaitPopup(4000);
      }
    }
    if (!popupState) return { ok: false, error: '等待重新抽取确认框超时' };
    log('确认框已出现，点击决定…');
    clickRes = rrClickUI('confirm');
    if (!clickRes.ok) return { ok: false, error: '点击确认框决定按钮失败：' + (clickRes.error || 'unknown') };
    if (!(await rrWaitPopupClosed(4000))) {
      log('确认框未关闭，重试点击决定', 'WARN');
      clickRes = rrClickUI('confirm');
      if (!clickRes.ok) return { ok: false, error: '重试点击决定按钮失败：' + (clickRes.error || 'unknown') };
      if (!(await rrWaitPopupClosed(3000))) return { ok: false, error: '确认框仍未关闭' };
    }
    return { ok: true };
  }
  async function rrWaitSlotAbility(slot, statusName, timeoutMs) {
    const name = String(statusName || '').trim();
    const deadline = Date.now() + (timeoutMs || 4000);
    let last = null;
    while (Date.now() < deadline) {
      checkStop();
      const st = rrForgeState();
      last = st;
      if (st && st.ok && st.screen === 'forge') {
        const slots = st.slots || [];
        if (slot >= 1 && slot <= slots.length) {
          const ab = String(slots[slot - 1].ability || '').trim();
          if (ab && (!name || name.indexOf(ab) >= 0 || ab.indexOf(name) >= 0)) return st;
        }
      }
      await sleep(150);
    }
    return last;
  }
  async function rrWaitDecideReady(timeoutMs) {
    const deadline = Date.now() + (timeoutMs || 3000);
    while (Date.now() < deadline) {
      checkStop();
      const st = rrFortifyState();
      if (st && st.ok && st.has_result && st.select_states === 2 && rrButtonReady(st.decide)) return st;
      await sleep(120);
    }
    return null;
  }
  async function rrSelectAfterAndSave() {
    const st = rrFortifyState();
    const already = !!(st && st.ok && st.has_result && st.select_states === 2 && rrButtonReady(st.decide));
    if (!already) {
      const res = rrForgeAction('select_after', {});
      if (!res || !res.ok) return { ok: false, error: '点击抽取后结果失败：' + ((res && res.error) || 'unknown') };
      const stReady = await rrWaitDecideReady(3000);
      if (!stReady) return { ok: false, error: '选择抽取后结果后，决定按钮仍未就绪' };
    }
    const decRes = rrForgeAction('decide_result', {});
    if (!decRes || !decRes.ok) return { ok: false, error: '点击结果页决定失败：' + ((decRes && decRes.error) || 'unknown') };
    return { ok: true };
  }
  async function runReroll(cfg) {
    const objType = String(cfg.type || '魂友');
    const mode = String(cfg.mode || 'single') === 'multi' ? 'multi' : 'single';
    let maxAttempts = parseInt(cfg.maxAttempts, 10);
    if (!isFinite(maxAttempts)) maxAttempts = 500;
    maxAttempts = Math.max(1, Math.min(99999, maxAttempts));
    const rawSlots = Array.isArray(cfg.slots) ? cfg.slots : [];
    const parsedSlots = [];
    for (let i = 0; i < rawSlots.length; i++) {
      const item = rawSlots[i];
      if (!item || typeof item !== 'object') continue;
      let slotNo = parseInt(item.slot, 10);
      if (!isFinite(slotNo)) slotNo = i + 1;
      const category = String(item.category || '攻击').trim();
      const tier = String(item.tier || '银书').trim();
      const targetText = String(item.target || '').trim();
      parsedSlots.push({ slot: slotNo, category: category, tier: tier, target_text: targetText, target: rrParseTarget(targetText) });
    }
    log('==============================================');
    log('能力锻造 启动（简体中文 · 纯桥接）');
    log('对象: ' + objType + '  模式: ' + (mode === 'multi' ? '角色洗（多词条）' : '单词条') + '  每词条最大尝试: ' + maxAttempts);
    if (!parsedSlots.length) throw new Error('没有可执行的目标词条');
    const bad = parsedSlots.filter(x => !x.target);
    if (bad.length) throw new Error('有词条未选择有效的目标词条：' + bad.map(x => '栏位' + x.slot).join('、'));
    for (let i = 0; i < parsedSlots.length; i++) {
      const x = parsedSlots[i];
      log('  栏位' + x.slot + ': ' + x.category + ' / ' + x.tier + ' / 目标 ' + x.target_text + '（达到或更高即保留）');
    }
    log('==============================================');

    const st0 = rrForgeState();
    if (!st0 || !st0.ok || st0.screen !== 'forge') {
      throw new Error('请先将游戏画面切换到「能力锻造」主界面（' + ((st0 && st0.error) || (st0 && st0.screen) || '未找到界面') + '）');
    }
    const curObj = String(st0.object_type || '');
    if (curObj !== objType) {
      throw new Error('当前游戏页面是「' + (curObj || '未知') + '」能力锻造，但配置对象是「' + objType + '」，请先在游戏里打开对应界面');
    }
    log('已确认当前在 ' + curObj + ' 能力锻造主界面。', 'OK');

    let totalCycles = 0;
    const completed = [];
    state.rounds = 0;
    for (let si = 0; si < parsedSlots.length; si++) {
      checkStop();
      const sc = parsedSlots[si];
      const slot = sc.slot;
      const target = sc.target;
      let st = await rrWaitForgeScreen(10000);
      if (!st) throw new Error('未回到能力锻造主界面');
      const slots = st.slots || [];
      if (slot < 1 || slot > slots.length) throw new Error('游戏内没有词条栏位 ' + slot);
      if (slots[slot - 1].locked) {
        const ur = await rrUnlockSlotUI(slot);
        if (!ur.ok) throw new Error('解锁栏位 ' + slot + ' 失败：' + ur.error);
        log('栏位 ' + slot + ' 已解锁。', 'OK');
      }
      const selChk = await rrEnsureSlotSelected(slot);
      if (!selChk.ok) throw new Error('选择栏位 ' + slot + ' 失败：' + selChk.error);

      log('开始洗词条栏位 ' + slot + '：' + sc.category + ' / ' + sc.tier + ' / 目标 ' + sc.target_text + '（达到或更高即保留）');
      status({ screen: '栏位' + slot + ' 准备材料…', rounds: totalCycles });
      let doneSlot = false;
      for (let attempt = 1; attempt <= maxAttempts; attempt++) {
        checkStop();
        if (attempt === 1) {
          const selNow = await rrEnsureSlotSelected(slot);
          if (!selNow.ok) throw new Error('选择栏位 ' + slot + ' 失败：' + selNow.error);
          const selRes = rrForgeAction('select_material', { category: sc.category, tier: sc.tier });
          if (!selRes || !selRes.ok) throw new Error('选择材料失败：' + ((selRes && selRes.error) || 'unknown'));
          log('栏位' + slot + ' 第' + attempt + '次：已选 ' + sc.category + ' / ' + sc.tier + '（itemId=' + (selRes.itemId || '') + '）');
          const fortRes = rrForgeAction('fortify', {});
          if (!fortRes || !fortRes.ok) throw new Error('点击能力锻造「决定」失败：' + ((fortRes && fortRes.error) || 'unknown'));
        }
        const waitInfo = await rrWaitResultReady(20000);
        if (!waitInfo.ok) throw new Error('等待锻造结果画面就绪超时');
        const result = waitInfo.result;
        const statusName = result.status_name;
        const value = result.value;
        const hasPercent = !!result.has_percent;
        const unit = hasPercent ? '%' : '';
        const valueStr = value !== null && value !== undefined ? ('+' + value + unit) : 'N/A';
        totalCycles++;
        state.rounds = totalCycles;
        log('[栏位' + slot + ' 第' + attempt + '/' + maxAttempts + '次] 锻造后: ' + (statusName || 'N/A') + ' ' + valueStr);
        status({ screen: '栏位' + slot + ' 第' + attempt + '次: ' + (statusName || 'N/A') + ' ' + valueStr, rounds: totalCycles });
        const matched = rrMatchesTarget(result, target);
        if (matched) {
          log('栏位' + slot + ' 达到目标：' + sc.target_text + '（实际 ' + (statusName || 'N/A') + ' ' + valueStr + '），选择「抽取后」并点击「决定」保存…', 'OK');
          const saveRes = await rrSelectAfterAndSave();
          if (!saveRes.ok) throw new Error(saveRes.error);
          const stAfter = await rrWaitForgeScreen(8000);
          if (!stAfter) throw new Error('保存后未回到能力锻造主界面');
          await rrWaitSlotAbility(slot, statusName, 4000);
          log('栏位' + slot + ' 已保存：' + sc.target_text + '（实际 ' + (statusName || 'N/A') + ' ' + valueStr + '）', 'OK');
          completed.push(slot);
          doneSlot = true;
          break;
        }
        if (attempt >= maxAttempts) throw new Error('栏位' + slot + ' 已达最大尝试次数 (' + maxAttempts + ')，当前结果未保存');
        if (!waitInfo.can_redo) throw new Error('重新抽取按钮已灰掉（材料不足），当前结果未保存');
        log('结果不符合目标，点击重新抽取…');
        const redoRes = await rrRedoOnce();
        if (!redoRes.ok) throw new Error(redoRes.error);
        await sleep(600);
      }
      if (!doneSlot) throw new Error('栏位' + slot + ' 未完成');
    }
    log('==============================================');
    log('所有词条已完成并保存（共尝试 ' + totalCycles + ' 次）：' + completed.map(x => '栏位' + x).join('、'), 'OK');
    status({ screen: '已完成全部词条', rounds: totalCycles });
  }

  async function runTask(mode, cfg) {
    state.running = true;
    state.stop = false;
    state.mode = mode;
    state.config = cfg || {};
    state.startedAt = Date.now();
    state.screen = '';
    state.rounds = 0;
    state.forceReconnect = false;
    state.reconnecting = false;
    reconnectState.active = false;
    reconnectState.lightStartedAt = 0;
    reconnectState.lastAttemptAt = 0;
    reconnectState.lastNoBtnLog = 0;
    mvpStats.total = 0;
    mvpStats.mvp = 0;
    mvpStats.semi = 0;
    Object.keys(mvpSeen).forEach(function (k) { delete mvpSeen[k]; });
    status();
    try {
      if (mode === 'support' || mode === 'selfhost' || mode === 'pool_support' || mode === 'pool_selfhost') {
        reconnectWatchdog().catch(e => log('掉线重连守护异常：' + stringifyErr(e), 'WARN'));
      }
      if (mode === 'support') await runSupport(state.config);
      else if (mode === 'selfhost') await runSelfhost(state.config);
      else if (mode === 'pool_support') await runSupport(Object.assign({}, state.config, { poolSupport: true }));
      else if (mode === 'pool_selfhost') await runPoolSelfhost(state.config);
      else if (mode === 'quest') await runQuest(state.config);
      else if (mode === 'reroll') await runReroll(state.config);
      else if (mode === 'daily_auto') {
        if (!window.__hlfDailyAuto) throw new Error('自动日常脚本未注入');
        const runner = window.__hlfDailyAuto.create({
          log: function (msg, lv) { log(msg, lv || 'INFO'); },
          checkStop: checkStop,
          runRaidSupport: async function (rcfg) {
            state.rounds = 0;
            const c2 = Object.assign({ manualFilter: true, rescue: true, reconnect: true, maxPeople: 3, autoDrink: false }, rcfg || {});
            await runSupport(c2);
            return state.rounds;
          },
          closeBpPopup: function () { try { UI.closeBPPopup(); } catch (e) {} }
        });
        await runner.run(state.config);
        status();
      } else if (mode === 'auto_box') {
        if (!window.__hlfAutoBox) throw new Error('自动抽 Box 脚本未注入');
        const boxRunner = window.__hlfAutoBox.create({
          log: function (msg, lv) { log('[自动抽Box] ' + msg, lv || 'INFO'); },
          checkStop: checkStop,
          goRaidList: async function () {
            return await recoverToRaidList('自动抽Box', { preferHomeRaid: true, teamIsReady: true });
          },
          tapSummonEntry: function () { return UI.tapSummonEntry(); },
          progress: function (rec, cost, reset) {
            status({ rounds: rec && rec.boxes_drawn || 0, screen: '自动抽Box · 抽签器 ' + (cost == null ? '?' : cost) });
          }
        });
        const boxOut = await boxRunner.run(state.config);
        if (!boxOut.ok) throw new Error(boxOut.reason || '自动抽Box失败');
        state.rounds = (boxOut.record && boxOut.record.boxes_drawn) || 0;
        state.screen = '自动抽Box完成';
        status({ rounds: state.rounds, screen: state.screen });
      } else throw new Error('未知模式：' + mode);
      if (mode !== 'reroll' && mode !== 'daily_auto' && mode !== 'auto_box') log('任务已停止', 'STOP');
    } catch (e) {
      if (stringifyErr(e) === '__STOP__') {
        log('已停止（用户点了停止）', 'STOP');
      } else if (stringifyErr(e) === '__RECONNECT__') {
        log('掉线重连中，页面刷新后自动继续当前任务', 'WARN');
      } else {
        log('运行异常/停止：' + stringifyErr(e), 'STOP');
      }
    } finally {
      state.running = false;
      if (!state.reconnecting) status();
    }
  }

  function formatSize(bytes) {
    const n = Number(bytes) || 0;
    if (n < 1024) return n + ' B';
    if (n < 1048576) return (n / 1024).toFixed(0) + ' KB';
    return (n / 1048576).toFixed(1) + ' MB';
  }

  function getModule(name) {
    const wins = [window];
    try {
      const frames = document.querySelectorAll('iframe');
      for (let i = 0; i < frames.length; i++) {
        try { if (frames[i].contentWindow) wins.push(frames[i].contentWindow); } catch (e) {}
      }
    } catch (e) {}
    for (let i = 0; i < wins.length; i++) {
      const w = wins[i];
      try { if (typeof w.__require === 'function') { const m = w.__require(name); if (m) return m; } } catch (e) {}
      try { if (w.require && typeof w.require === 'function') { const m2 = w.require(name); if (m2) return m2; } } catch (e) {}
      try { if (w.cc && typeof w.cc._require === 'function') { const m3 = w.cc._require(name); if (m3) return m3; } } catch (e) {}
      try { if (w.cc && typeof w.cc.require === 'function') { const m4 = w.cc.require(name); if (m4) return m4; } } catch (e) {}
      try {
        if (w.cc && w.cc.js && typeof w.cc.js.getClassByName === 'function') {
          const cls = w.cc.js.getClassByName(name);
          if (cls) return cls;
        }
      } catch (e) {}
      try { if (w[name]) return w[name]; } catch (e) {}
    }
    return null;
  }

  function getPreloadAssetManifest(scope) {
    const isRaidScope = scope !== 'all';
    const Singleton = getModule('Singleton');
    const SingletonConst = getModule('SingletonConst');
    const AssetLoaderCls = getModule('AssetLoader');
    const AssetCommonUtils = getModule('AssetCommonUtils');
    if (!Singleton || !SingletonConst || !AssetCommonUtils) {
      return { ok: false, error: '游戏资源清单模块尚未加载（Singleton=' + !!Singleton + '，Const=' + !!SingletonConst + '，AssetCommonUtils=' + !!AssetCommonUtils + '），请先进游戏主页再试' };
    }
    let assetLoader = (Singleton && SingletonConst ? Singleton[SingletonConst.ASSET_LOADER] : null)
      || (AssetLoaderCls && (AssetLoaderCls.instance || (typeof AssetLoaderCls.getInstance === 'function' ? AssetLoaderCls.getInstance() : null)))
      || null;
    if (!assetLoader && Singleton) {
      try {
        const keys = Object.keys(Singleton);
        for (let i = 0; i < keys.length; i++) {
          const v = Singleton[keys[i]];
          if (v && (v._manifest || (v._loader && v._loader._manifest))) { assetLoader = v; break; }
        }
      } catch (e) {}
    }
    const manifest = assetLoader && (assetLoader._manifest
      || (assetLoader._loader && assetLoader._loader._manifest)) || null;
    if (!manifest || !manifest.assets) {
      return { ok: false, error: '游戏资源清单尚未加载完成，请先进入游戏主页' };
    }
    let hostUrl = '';
    try { hostUrl = typeof assetLoader.getHostUrl === 'function' ? assetLoader.getHostUrl() : ''; } catch (e) {}
    if (!hostUrl) hostUrl = assetLoader._hostUrl || (assetLoader._loader && assetLoader._loader._hostUrl) || manifest.hostUrl || manifest._hostUrl || '';
    if (!hostUrl || typeof hostUrl !== 'string') {
      return { ok: false, error: '未获取到游戏静态资源服务器地址' };
    }
    const assetKeys = Object.keys(manifest.assets || {});
    const RAID_INCLUDE_RE = /(raid|battle|enemy|boss|effect|skill|weapon|summon|sound\/se|sound\/bgm|common|ui\/battle|field|stage|character\/.*(?:battle|sd|spine|icon|cutin)|atlas|skel)/i;
    const HEAVY_EXCLUDE_RE = /(\.mp4$|^adv\/|\/adv\/|^story\/|\/story\/|^gallery\/|\/gallery\/|^movie\/|\/movie\/|voice)/i;
    const pickedKeys = [];
    const fallbackKeys = [];
    for (let i = 0; i < assetKeys.length; i++) {
      const key = assetKeys[i];
      if (!key || /\.mp4$/i.test(key)) continue;
      if (!isRaidScope) {
        pickedKeys.push(key);
      } else if (!HEAVY_EXCLUDE_RE.test(key)) {
        fallbackKeys.push(key);
        if (RAID_INCLUDE_RE.test(key)) pickedKeys.push(key);
      }
    }
    const targetKeys = (isRaidScope && pickedKeys.length < 30) ? fallbackKeys : pickedKeys;
    const baseHost = String(hostUrl).replace(/\/+$/, '');
    const urls = [];
    const urlSizes = [];
    const seen = {};
    let totalSizeBytes = 0;
    for (let i = 0; i < targetKeys.length; i++) {
      const key = targetKeys[i];
      let meta = null;
      try {
        meta = typeof manifest.getManifestData === 'function' ? manifest.getManifestData(key) : null;
      } catch (e) {}
      if (!meta && manifest.assets) meta = manifest.assets[key];
      if (!meta) continue;
      const size = Number(meta.size || meta.fileSize || meta.length || 0);
      let fullUrl = '';
      let rel = '';
      try {
        if (assetLoader._loader && typeof assetLoader._loader._convertToMD5Asset === 'function') {
          rel = assetLoader._loader._convertToMD5Asset(meta);
        } else if (typeof AssetCommonUtils.convertMD5Path === 'function') {
          rel = AssetCommonUtils.convertMD5Path(meta);
        }
      } catch (e) {}
      if (rel) fullUrl = baseHost + '/' + String(rel).replace(/^\/+/, '');
      if (!fullUrl && typeof assetLoader.getAssetUrl === 'function') {
        try { fullUrl = assetLoader.getAssetUrl(key) || ''; } catch (e) {}
      }
      if (fullUrl && !seen[fullUrl]) {
        seen[fullUrl] = 1;
        urls.push(fullUrl);
        urlSizes.push(size);
        totalSizeBytes += size;
      }
    }
    return {
      ok: true,
      scope: isRaidScope ? 'raid' : 'all',
      hostUrl: baseHost,
      totalCount: urls.length,
      totalSizeBytes: totalSizeBytes,
      urls: urls,
      urlSizes: urlSizes
    };
  }

  function handleCommand(cmd) {
    if (!cmd || !cmd.type) return;
    if (cmd.type === 'ping') {
      let st = 'no_helpers', qs = 'no_helpers', s = {};
      try { st = UI ? UI.screen() : 'no_helpers'; } catch (e) { st = 'err:' + stringifyErr(e); }
      try { qs = UI ? UI.questNormalScreen() : 'no_helpers'; } catch (e) { qs = 'err:' + stringifyErr(e); }
      if (EXT && EXT.summonState) { try { s = EXT.summonState() || {}; } catch (e) {} }
      log('测试注入：screen=' + st + '，quest=' + qs + '，summon=' + (s.open ? ('open/' + s.selectedTab + '/' + (s.items || []).length + '条') : 'closed'));
      status({ screen: st });
      return;
    }
    if (cmd.type === 'stop') {
      if (state.running) { state.stop = true; log('收到停止指令，正在停止…', 'WARN'); }
      else log('当前没有运行中的任务');
      return;
    }
    if (cmd.type === 'cacheProbe') {
      const reqScope = cmd.config && cmd.config.scope;
      const scopes = (reqScope === 'all' || reqScope === 'raid') ? [reqScope] : ['raid', 'all'];
      scopes.forEach(function (scope) {
        let info = null;
        try { info = getPreloadAssetManifest(scope); } catch (e) { info = { ok: false, error: stringifyErr(e) }; }
        callNative('onCacheProbe', [JSON.stringify(info || { ok: false, error: '未返回资源清单' }), scope]);
      });
      return;
    }
    if (cmd.type === 'preloadManifest') {
      const scope = cmd.config && cmd.config.scope === 'all' ? 'all' : 'raid';
      let info = null;
      try { info = getPreloadAssetManifest(scope); } catch (e) { info = { ok: false, error: stringifyErr(e) }; }
      callNative('onPreloadManifest', [JSON.stringify(info || { ok: false, error: '未返回资源清单' }), scope]);
      return;
    }
    if (cmd.type === 'preloadAssets') {
      const scope = cmd.config && cmd.config.scope === 'all' ? 'all' : 'raid';
      const label = scope === 'all' ? '全量静态资源' : '战斗/RAID 核心资源';
      let info = null;
      try { info = getPreloadAssetManifest(scope); } catch (e) { info = { ok: false, error: stringifyErr(e) }; }
      if (!info || !info.ok) {
        log('读取资源清单失败：' + ((info && info.error) || '未知错误'), 'ERR');
        return;
      }
      if (!info.urls || !info.urls.length) {
        log('资源清单里没有可下载的' + label, 'WARN');
        return;
      }
      log('已读取' + label + '清单：' + info.urls.length + ' 项，约 ' + formatSize(info.totalSizeBytes || 0), 'OK');
      try {
        if (window.AndroidBridge && window.AndroidBridge.startAssetPreload) {
          callNative('startAssetPreload', [JSON.stringify(info.urls), scope]);
        } else {
          callNative('startAssetPreload', [JSON.stringify(info.urls), scope]);
        }
      } catch (e) {
        log('启动资源缓存失败：' + stringifyErr(e), 'ERR');
      }
      return;
    }
    if (cmd.type === 'wikiCommand') {
      const action = String(cmd.action || '');
      const kind = String(cmd.kind || '');
      const id = Number(cmd.id || 0);
      let raw = null;
      try {
        const wiki = window.__hlfGameWiki;
        if (!wiki) raw = { ok: false, code: 'no_wiki', message: '游戏百科脚本未注入' };
        else if (action === 'list') raw = JSON.parse(wiki.getList(kind));
        else if (action === 'detail') raw = JSON.parse(wiki.getDetail(kind, id));
        else if (action === 'locate') raw = JSON.parse(wiki.locate());
        else raw = { ok: false, code: 'bad_action', message: '未知的百科操作' };
      } catch (e) {
        raw = { ok: false, code: 'js_error', message: stringifyErr(e) };
      }
      if (!raw || typeof raw !== 'object') raw = { ok: false, code: 'bad_result', message: '空结果' };
      try {
        raw.reqId = Number(cmd.reqId || 0);
        raw.action = action;
      } catch (e) {}
      try { callNative('onWikiResult', [JSON.stringify(raw)]); } catch (e) {}
      return;
    }
    if (cmd.type === 'teamInspect') {
      let out = null;
      try {
        if (typeof window.__hlfTeamInspectQuery === 'function') out = window.__hlfTeamInspectQuery();
        else out = JSON.stringify({ ok: false, code: 'no_query', message: '队伍检视脚本未注入' });
      } catch (e) {
        out = JSON.stringify({ ok: false, code: 'js_error', message: stringifyErr(e) });
      }
      try { callNative('onTeamInspectResult', [out || JSON.stringify({ ok: false, code: 'js_error', message: '空结果' })]); } catch (e) {}
      return;
    }
    if (cmd.type === 'resetStats') {
      state.rounds = 0;
      mvpStats.total = 0;
      mvpStats.mvp = 0;
      mvpStats.semi = 0;
      Object.keys(mvpSeen).forEach(function (k) { delete mvpSeen[k]; });
      log('本轮统计已重置');
      status();
      return;
    }
    if (cmd.type === 'resetDrinkStats') {
      drinkStats.event = 0;
      drinkStats.normal = 0;
      log('吃药统计已重置');
      status();
      return;
    }
    if (cmd.type === 'reload') {
      log('请求重新加载游戏页面…', 'WARN');
      try { callNative('reloadGame', []); } catch (e) {}
      return;
    }
    if (cmd.type === 'start') {
      if (state.running) { log('已有任务运行中，先停止再开始', 'WARN'); return; }
      const mode = String(cmd.mode || '');
      runTask(mode, cmd.config || {});
      return;
    }
  }

  if (!window.__hlfReadyLogged) {
    window.__hlfReadyLogged = true;
    try {
      let st = 'loading';
      try { st = UI ? UI.screen() : 'no_helpers'; } catch (e) {}
      state.screen = st;
      callNative('status', [JSON.stringify({
        running: false, mode: '', screen: st,
        statsTotal: mvpStats.total, statsMvp: mvpStats.mvp, statsSemi: mvpStats.semi,
        version: window.__hlfOrchestrator.version
      })]);
    } catch (e) {}
    try { callNative('onScriptReady', []); } catch (e) {}
  }
  // 空闲时也持续刷新「当前界面」：未运行脚本时用户切到主页/其他页面也能正确显示
  setInterval(function () {
    try {
      if (!engineReady() || state.running || state.reconnecting) return;
      if (!UI || typeof UI.screen !== 'function') return;
      const st = UI.screen();
      if (st && st !== state.screen) {
        state.screen = st;
        status({ screen: st });
      }
    } catch (e) {}
  }, 1200);
  window.__hlfOrchestrator.getPreloadAssetManifest = getPreloadAssetManifest;
  window.__hlfGetPreloadAssetManifest = getPreloadAssetManifest;
  window.addEventListener('message', function (ev) {
    try {
      const d = ev.data || {};
      if (!d) return;
      if (d.__hlfCommand !== undefined) {
        if (!engineReady()) return;
        let cmd = d.__hlfCommand;
        if (typeof cmd === 'string') cmd = JSON.parse(cmd);
        if (cmd && cmd.type) handleCommand(cmd);
        return;
      }
      if (d.__hlfManifestRequest) {
        const req = d.__hlfManifestRequest || {};
        const scope = req.scope === 'all' ? 'all' : 'raid';
        const kind = req.kind === 'probe' ? 'probe' : 'preload';
        let info = null;
        try { info = getPreloadAssetManifest(scope); } catch (e) { info = { ok: false, error: stringifyErr(e) }; }
        callNative(kind === 'probe' ? 'onCacheProbe' : 'onPreloadManifest',
          [JSON.stringify(info || {}), scope]);
      }
    } catch (e) {}
  }, false);
  setInterval(function () {
    try {
      if (!engineReady()) return;
      if (!window.__hlfFrameReadySent) {
        window.__hlfFrameReadySent = true;
        if (window.parent && window.parent !== window) {
          try { window.parent.postMessage({ __hlfFrameReady: true }, '*'); } catch (e) {}
        }
      }
      const ab = window.AndroidBridge;
      if (!ab || typeof ab.pollCommand !== 'function') return;
      const raw = ab.pollCommand();
      if (!raw) return;
      let cmd = null;
      try { cmd = JSON.parse(raw); } catch (e) { return; }
      handleCommand(cmd);
    } catch (e) {}
  }, 250);
})();
