import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import fs from "node:fs";
import { tmpdir } from "node:os";
import path from "node:path";
import { test } from "node:test";
import { fileURLToPath } from "node:url";

const script = fileURLToPath(new URL("./prepare-modrinth-matrix.mjs", import.meta.url));
const supportedVersions = {
  fabric: { "26.1": ["26.1", "26.2"], "26.4": ["26.4"] },
  forge: { "26.4": ["26.4"] },
  folia: { "26.1.2": ["26.1.2"] },
};

function prepareMatrix(t, assets, versionOverrides = {}, { localVersionList = false } = {}) {
  const tempRoot = path.resolve(tmpdir());
  const root = fs.mkdtempSync(path.join(tempRoot, "ytpanel-modrinth-matrix-"));
  t.after(() => {
    assert.equal(path.dirname(root), tempRoot);
    assert(path.basename(root).startsWith("ytpanel-modrinth-matrix-"));
    fs.rmSync(root, { recursive: true, force: true });
  });
  const source = path.join(root, "release-source");
  const output = path.join(root, "output");
  const registry = { fabric: { "fabric-26.1": [] }, paper: { "folia-26.1.2": [] } };
  for(const [platform, targets] of Object.entries(registry)) {
    for(const target of Object.keys(targets)) {
      const moduleDir = path.join(source, platform, target);
      fs.mkdirSync(moduleDir, { recursive: true });
      fs.writeFileSync(path.join(moduleDir, "build.gradle"), "");
      fs.writeFileSync(path.join(moduleDir, "gradle.properties"), `baseName=ytpanel-${target}`);
    }
  }
  fs.writeFileSync(path.join(source, "platform-modules.json"), JSON.stringify(registry));
  fs.writeFileSync(path.join(source, "gradle.properties"), "version=2.2.14");
  for(const target of assets) {
    const version = versionOverrides[target] ?? "2.2.14";
    fs.writeFileSync(path.join(root, `ytpanel-${target}-build-${version}.jar`), "fixture");
  }
  const supportedVersionListUrl = (() => {
    if(!localVersionList) {
      return `data:application/json,${encodeURIComponent(JSON.stringify(supportedVersions))}`;
    }
    const file = path.join(root, "supported-version-list.json");
    fs.writeFileSync(file, JSON.stringify(supportedVersions));
    return file;
  })();

  const result = spawnSync(process.execPath, [script], {
    encoding: "utf8",
    env: {
      ...process.env,
      RELEASE_SOURCE_DIR: source,
      RELEASE_ASSETS_DIR: root,
      RELEASE_REPOSITORY: "YTJS1206/YTPanel",
      RELEASE_TAG: "v2.2.14",
      SUPPORTED_VERSION_LIST_URL: supportedVersionListUrl,
      GITHUB_OUTPUT: output,
    },
  });
  const matrix = fs.existsSync(output) ? JSON.parse(fs.readFileSync(output, "utf8").slice("matrix=".length)) : null;
  return { ...result, matrix };
}

test("reads the supported version list from a local file", (t) => {
  const result = prepareMatrix(t, ["fabric-26.1", "folia-26.1.2"], {}, { localVersionList: true });
  assert.equal(result.status, 0, result.stderr);
  assert.deepEqual(result.matrix.include.map(({ buildVersion }) => buildVersion), ["26.1", "26.1.2"]);
});

test("a backport only requires listed modules present in the release source", (t) => {
  const result = prepareMatrix(t, ["fabric-26.1", "folia-26.1.2"]);
  assert.equal(result.status, 0, result.stderr);
  assert.match(result.stdout, /Skipping fabric-26\.4/);
  assert.match(result.stdout, /Skipping forge-26\.4/);
  assert.deepEqual(result.matrix.include.map(({ loader, buildVersion, gameVersions }) =>
    [loader, buildVersion, JSON.parse(gameVersions)]), [
    ["fabric", "26.1", ["26.1", "26.2"]],
    ["folia", "26.1.2", ["26.1.2"]],
  ]);
});

test("a listed target without a source module is skipped when its JAR version matches", (t) => {
  const result = prepareMatrix(t, ["fabric-26.1", "folia-26.1.2", "fabric-26.4"]);
  assert.equal(result.status, 0, result.stderr);
  assert.deepEqual(result.matrix.include.map(({ buildVersion }) => buildVersion), ["26.1", "26.1.2"]);
});

test("a stale JAR fails validation even when its target has no source module", (t) => {
  const result = prepareMatrix(t, ["fabric-26.1", "folia-26.1.2", "fabric-26.4"], {
    "fabric-26.4": "2.2.13",
  });
  assert.notEqual(result.status, 0);
  assert.match(result.stderr, /ytpanel-fabric-26\.4-build-2\.2\.13\.jar contains version 2\.2\.13, expected 2\.2\.14/);
  assert.equal(result.matrix, null);
});

test("missing JARs for existing modules and unlisted JARs still fail validation", (t) => {
  const result = prepareMatrix(t, ["fabric-26.1", "forge-26.3"]);
  assert.notEqual(result.status, 0);
  assert.match(result.stderr, /Release jar is missing for folia 26\.1\.2/);
  assert.match(result.stderr, /No supported-version-list entry for forge 26\.3/);
  assert.doesNotMatch(result.stderr, /Release jar is missing for (fabric|forge) 26\.4/);
  assert.equal(result.matrix, null);
});
