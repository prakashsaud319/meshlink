import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFile} from 'node:fs/promises';
import {createHash} from 'node:crypto';
const read=p=>readFile(new URL('../'+p,import.meta.url),'utf8');
test('wrapper binary has expected upstream hash',async()=>{const bytes=await readFile(new URL('../apps/android/gradle/wrapper/gradle-wrapper.jar',import.meta.url));assert.equal(createHash('sha256').update(bytes).digest('hex'),'2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046');});
test('Gradle distribution checksum is pinned',async()=>assert.match(await read('apps/android/gradle/wrapper/gradle-wrapper.properties'),/distributionSha256Sum=[a-f0-9]{64}/));
test('English string resources have unique keys and Nepali keys resolve',async()=>{
  const keys=s=>[...s.matchAll(/<string name="([^"]+)"/g)].map(m=>m[1]);
  const en=keys(await read('apps/android/app/src/main/res/values/strings.xml')),ne=keys(await read('apps/android/app/src/main/res/values-ne/strings.xml'));
  assert.equal(new Set(en).size,en.length);assert.equal(new Set(ne).size,ne.length);for(const key of ne)assert.ok(en.includes(key),key);
  assert.deepEqual([...en].sort(),[...ne].sort(),'Initial Nepali resources must cover every English key');
});
test('all directly referenced string IDs exist',async()=>{
  const resources=await read('apps/android/app/src/main/res/values/strings.xml');
  const names=new Set([...resources.matchAll(/<string name="([^"]+)"/g)].map(m=>m[1]));
  for(const file of ['MainActivity.kt','SessionController.kt','PermissionCoordinator.kt']) {
    const source=await read('apps/android/app/src/main/java/org/meshlink/app/'+file);
    for(const ref of source.matchAll(/(?<!android\.)R\.string\.(\w+)/g))assert.ok(names.has(ref[1]),`${file}: ${ref[1]}`);
  }
});
test('no location/contact/background permission slipped into manifest',async()=>{
  const manifest=await read('apps/android/app/src/main/AndroidManifest.xml');
  assert.doesNotMatch(manifest,/ACCESS_BACKGROUND_LOCATION|READ_CONTACTS|SEND_SMS|foregroundServiceType/);
  assert.match(manifest,/android:allowBackup="false"/);assert.match(manifest,/usesCleartextTraffic="false"/);
  assert.match(manifest,/android:fullBackupContent="false"/);
  assert.match(manifest,/android:dataExtractionRules="@xml\/data_extraction_rules"/);
});
