const fs = require('fs');
const path = require('path');
function walk(dir) {
  let results = [];
  const list = fs.readdirSync(dir);
  list.forEach(function(file) {
    file = path.join(dir, file);
    const stat = fs.statSync(file);
    if (stat && stat.isDirectory()) { 
      results = results.concat(walk(file));
    } else { 
      if(file.endsWith('.tsx') || file.endsWith('.ts')) results.push(file);
    }
  });
  return results;
}
const files = walk('../EventSphere/src');
let changedCount = 0;
files.forEach(f => {
  let content = fs.readFileSync(f, 'utf8');
  let newContent = content.replace(/\$([^\{a-zA-Z])/g, 'Rs. $1');
  if (content !== newContent) {
    fs.writeFileSync(f, newContent);
    changedCount++;
    console.log("Updated: " + f);
  }
});
console.log('Modified files:', changedCount);
