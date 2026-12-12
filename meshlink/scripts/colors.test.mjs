import {test} from 'node:test';
import assert from 'node:assert/strict';
function luminance(hex){const rgb=hex.match(/[0-9a-f]{2}/gi).map(v=>parseInt(v,16)/255).map(c=>c<=.04045?c/12.92:((c+.055)/1.055)**2.4);return rgb[0]*.2126+rgb[1]*.7152+rgb[2]*.0722;}
function contrast(a,b){const x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
test('implemented text palette meets WCAG AA normal-text contrast',()=>{
  for(const foreground of ['10243a','1263ce','526174','823c00'])for(const background of ['ffffff','f5f7fa'])assert.ok(contrast(foreground,background)>=4.5,`${foreground} on ${background}`);
  for(const foreground of ['10243a','526174'])assert.ok(contrast(foreground,'e1edfc')>=4.5,`${foreground} on outbound card`);
});
