import fs from 'node:fs';
import path from 'node:path';
import { createHash } from 'node:crypto';
import { fileURLToPath } from 'node:url';
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const baseline = path.join(root, 'docs/baselines/liquid-glass-extracted/source');
const active = path.join(root, 'android/liquidglass/src/main/java/dev/liquidglass');
function walk(folder, prefix = '') {
    return fs.readdirSync(folder, { withFileTypes: true }).flatMap(entry => {
        const relative = path.posix.join(prefix, entry.name);
        return entry.isDirectory() ? walk(path.join(folder, entry.name), relative) : [relative];
    }).sort();
}
const files = walk(baseline);
const baselineRoots = [...new Set(files.map(f => f.split('/')[0]))];
const activeFiles = baselineRoots
    .filter(dir => fs.existsSync(path.join(active, dir)))
    .flatMap(dir => walk(path.join(active, dir), dir))
    .sort();
if (files.length !== 48) throw new Error('Expected the frozen 48-file source baseline');
const sha = file => createHash('sha256').update(fs.readFileSync(file, 'utf8').replace(/\r\n/g, '\n'), 'utf8').digest('hex');
const manifest = JSON.parse(fs.readFileSync(path.join(root, 'docs/audits/liquid-glass-merged-files.json'), 'utf8'));
const reviewed = new Map(manifest.files.map(entry => [entry.path, entry]));
const expectedActive = files
    .filter(file => !reviewed.get(file)?.removed)
    .map(file => reviewed.get(file)?.target ?? file)
    .sort();
if (JSON.stringify(expectedActive) !== JSON.stringify(activeFiles)) throw new Error('Unexpected source additions or unaudited removals');
if (reviewed.size !== manifest.files.length || [...reviewed.keys()].some(file => !files.includes(file))) {
    throw new Error('Invalid reviewed merge paths');
}
for (const file of files) {
    const change = reviewed.get(file);
    const originalHash = sha(path.join(baseline, file));
    if (change && originalHash !== change.baseline) throw new Error(`Original baseline was changed: ${file}`);
    if (change?.removed) {
        if (change.merged !== null || fs.existsSync(path.join(active, file))) throw new Error(`Invalid reviewed removal: ${file}`);
        continue;
    }
    const activeRel = change?.target ?? file;
    if (sha(path.join(active, activeRel)) !== (change?.merged ?? originalHash)) throw new Error(`Unreviewed source change: ${file}`);
}
console.log(`PASS: ${files.length - reviewed.size} original files unchanged; ${reviewed.size} reviewed upstream/local changes verified against preserved baselines.`);
