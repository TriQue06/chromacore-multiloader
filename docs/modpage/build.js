// Renders every picture of the mod page into images/, with Microsoft Edge. Usage: node docs/modpage/build.js [section...]
// shots/<section>.png (or .jpg, .webp) is the section's screenshot; without one a scene is drawn from the mod's textures.
// titles/<section>.png is its title; without one it is written with block textures.
const fs = require('fs'), os = require('os'), path = require('path'), {execFile} = require('child_process'), {pathToFileURL} = require('url');

const EDGE = process.env.BROWSER_EXE || 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe';
const BIOMES = ['shimmer', 'celestine', 'yashar', 'scorching', 'gravitium'];
const SECTIONS = ['cover', ...BIOMES, 'requirements'];
const shotOf = id => ['png', 'jpg', 'jpeg', 'webp'].map(e => id + '.' + e).find(f => fs.existsSync(path.join(__dirname, 'shots', f)));

// in pixels, as banner.html lays the pictures out
function height(id, title) {
  const big = id === 'cover', name = 5 * (big ? 8 : 6) + (big ? 5 : 4) + 6;
  return 4 * (id === 'requirements' ? name : (title ? 18 : Math.round(name * .55)) + (big ? 164 : 146) + (big ? 12 : 4) + 2);
}

function render(id) {
  const shots = (id === 'cover' ? ['cover', ...BIOMES] : [id]).map(shotOf).filter(Boolean), title = fs.existsSync(path.join(__dirname, 'titles', id + '.png'));
  const url = pathToFileURL(path.join(__dirname, 'banner.html')) + '?s=' + id + '&shots=' + shots + (title ? '&title=1' : '');
  const file = id + '.png', size = '1200,' + height(id, title);
  const profile = fs.mkdtempSync(path.join(os.tmpdir(), 'modpage-'));
  return new Promise((ok, no) => execFile(EDGE, ['--headless', '--disable-gpu', '--hide-scrollbars', '--allow-file-access-from-files',
    '--user-data-dir=' + profile, '--default-background-color=00000000', '--virtual-time-budget=8000', '--window-size=' + size,
    '--screenshot=' + path.join(__dirname, 'images', file), url], e => {
      fs.rm(profile, {recursive: true, force: true, maxRetries: 5}, () => {});
      e ? no(e) : ok(console.log(file, size, shots.length ? 'screenshot' : 'drawn', title ? 'own title' : ''));
  }));
}

(async () => {
  fs.mkdirSync(path.join(__dirname, 'images'), {recursive: true});
  const only = process.argv.slice(2);
  const jobs = SECTIONS.filter(id => !only.length || only.includes(id));
  // three at a time, to stay light on the computer
  await Promise.all([0, 1, 2].map(async () => { while (jobs.length) await render(jobs.shift()); }));
})();
