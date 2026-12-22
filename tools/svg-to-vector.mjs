// Converts the ChefAI 24x24 stroke-only SVG icon pack into Android VectorDrawables.
// Usage: node svg2vd.mjs <svgDir> <outDrawableDir>
import fs from "node:fs";
import path from "node:path";

const [, , srcDir, outDir] = process.argv;
const attr = (tag, name) => {
  const m = tag.match(new RegExp(`\\s${name}="([^"]*)"`));
  return m ? m[1] : null;
};

function toPathData(tag) {
  const type = tag.match(/^<(\w+)/)[1];
  if (type === "path") return attr(tag, "d");
  if (type === "circle") {
    const cx = +attr(tag, "cx"), cy = +attr(tag, "cy"), r = +attr(tag, "r");
    return `M${cx - r},${cy}a${r},${r} 0 1,0 ${2 * r},0a${r},${r} 0 1,0 ${-2 * r},0Z`;
  }
  if (type === "rect") {
    const x = +attr(tag, "x"), y = +attr(tag, "y"), w = +attr(tag, "width"), h = +attr(tag, "height");
    const rx = +(attr(tag, "rx") ?? 0);
    return `M${x + rx},${y}h${w - 2 * rx}a${rx},${rx} 0 0 1 ${rx},${rx}v${h - 2 * rx}a${rx},${rx} 0 0 1 ${-rx},${rx}h${-(w - 2 * rx)}a${rx},${rx} 0 0 1 ${-rx},${-rx}v${-(h - 2 * rx)}a${rx},${rx} 0 0 1 ${rx},${-rx}Z`;
  }
  throw new Error(`Unsupported element ${type}`);
}

for (const file of fs.readdirSync(srcDir).filter((f) => f.endsWith(".svg")).sort()) {
  const svg = fs.readFileSync(path.join(srcDir, file), "utf8");
  const root = svg.match(/<svg[^>]*>/)[0];
  const stroke = attr(root, "stroke").replace("#", "#FF");
  const width = attr(root, "stroke-width");
  const tags = svg.match(/<(path|circle|rect)\b[^>]*\/>/g) ?? [];
  const paths = tags
    .map((t) => `    <path\n        android:pathData="${toPathData(t)}"\n        android:strokeColor="${stroke}"\n        android:strokeWidth="${width}"\n        android:strokeLineCap="round"\n        android:strokeLineJoin="round" />`)
    .join("\n");
  const xml = `<?xml version="1.0" encoding="utf-8"?>
<!-- Generated from docs/design/assets/icons/${file}. Do not edit paths by hand. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
${paths}
</vector>
`;
  const name = "ic_" + file.replace(".svg", "").replace(/-/g, "_") + ".xml";
  fs.writeFileSync(path.join(outDir, name), xml);
  console.log(`${file} -> ${name} (${tags.length} paths)`);
}
