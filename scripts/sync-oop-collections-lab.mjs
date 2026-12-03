import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = fileURLToPath(new URL('../', import.meta.url));
const course = 'obektno-orientirano-programirane-1-chast';
const sourceRoot = path.join(root, 'course-materials', course, 'lab11');
const check = process.argv.includes('--check');
const pages = ['index.md', 'metodi-za-rabota-s-kolekcii.md', 'uprazhneniya-za-izvnauditorna-zaetost.md'];
let stale = 0;

// Only these student pages and explicitly referenced Java examples are published.
for (const locale of ['bg', 'en']) {
  for (const page of pages) {
    const source = path.join(sourceRoot, locale, page);
    const target = path.join(root, 'src/content/docs', locale, course, 'laboratorno-uprazhnenie-11', page);
    const expected = fs.readFileSync(source, 'utf8').replaceAll('\r\n', '\n')
      .replace(/<!-- example: ([A-Za-z]+\.java) -->/g, (_, file) => {
        const code = fs.readFileSync(path.join(sourceRoot, 'examples', file), 'utf8').replaceAll('\r\n', '\n').trimEnd();
        return `\`\`\`java title="${file}"\n${code}\n\`\`\``;
      }).trimEnd() + '\n';
    const existing = fs.existsSync(target) ? fs.readFileSync(target, 'utf8').replaceAll('\r\n', '\n') : '';
    if (existing === expected) continue;
    if (check) {
      console.error(`Outdated student page: ${path.relative(root, target)}`);
      stale++;
    } else {
      fs.mkdirSync(path.dirname(target), { recursive: true });
      fs.writeFileSync(target, expected, 'utf8');
    }
  }
}

if (stale) {
  console.error('Run npm run sync:oop-collections-lab and commit the updated student pages.');
  process.exitCode = 1;
} else {
  console.log(`${check ? 'Verified' : 'Synchronized'} OOP lab 11: six student pages in Bulgarian and English.`);
}
