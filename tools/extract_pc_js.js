const fs = require('fs');
const path = require('path');
const root = path.resolve(__dirname, '..');
const pyPath = 'G:/华利弗的小黑屋/app/browser_bridge.py';
const py = fs.readFileSync(pyPath, 'utf8');
function grab(name) {
  const re = new RegExp(name + ' = r"""([\\s\\S]*?)"""');
  const m = py.match(re);
  if (!m) throw new Error('not found: ' + name);
  return m[1];
}
const hook = grab('HOOK_JS');
const helpers = grab('HELPERS_JS');
const outDir = path.join(root, 'app', 'src', 'main', 'assets');
fs.writeFileSync(path.join(outDir, 'hlf_hook.js'), hook, 'utf8');
fs.writeFileSync(path.join(outDir, 'hlf_helpers.js'), helpers, 'utf8');
console.log('hook', hook.length, 'helpers', helpers.length);
// list exported helpers
const start = helpers.indexOf('const api = {');
const end = helpers.indexOf('window.__hlfUI = api');
const block = helpers.slice(start, end);
const names = [];
for (const line of block.split(/\r?\n/)) {
  const m = line.match(/^    ([A-Za-z_$][\w$]*)\s*:/);
  if (m) names.push(m[1]);
}
console.log('api methods', names.length, names.join(', '));
