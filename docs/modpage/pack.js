// Packs descent.html and its pictures into one file that opens anywhere: node docs/modpage/pack.js [out.html] [folder with <section>.jpg photos]
const fs = require('fs'), path = require('path'), at = (...p) => path.join(__dirname, ...p);
const out = process.argv[2] || at('stranger-depths-descent.html'), photos = process.argv[3], A = {};
const data = f => `data:image/${f.endsWith('jpg') ? 'jpeg' : 'png'};base64,` + fs.readFileSync(f).toString('base64');
const html = fs.readFileSync(at('descent.html'), 'utf8'), tex = at('../../common/src/main/resources/assets/strangerdepths/textures');
for (const d of ['block', 'item', 'mob_effect', 'entity']) for (const f of fs.readdirSync(path.join(tex, d), {recursive: true})) {
  const key = (d + '/' + f).replace(/\\/g, '/').replace(/\.png$/, '');
  if (f.endsWith('.png') && (html.includes(`'${key}'`) || /celestine_spike_(up|down)_(tip|frustum|middle|base)$|_vines(_plant)?$/.test(key))) A[key] = data(path.join(tex, d, f));
}
for (const s of ['shimmer', 'celestine', 'yashar', 'scorching', 'gravitium']) {
  const jpg = photos && path.join(photos, s + '.jpg');
  A['shot:' + s] = data(jpg && fs.existsSync(jpg) ? jpg : at('shots', s + '.png')); A['title:' + s] = data(at('titles', s + '.png'));
}
fs.writeFileSync(out, html.replace('<!--ASSETS-->', () => '<script>window.ASSETS = ' + JSON.stringify(A) + '</script>'));
console.log(out, Math.round(fs.statSync(out).size / 1024) + ' KB');
