const fs = require('fs')
const path = require('path')
const { spawnSync } = require('child_process')

const root = path.resolve(__dirname, '..')

function run(title, command, args, options = {}) {
  console.log(`\n== ${title} ==`)
  const result = spawnSync(command, args, {
    cwd: root,
    encoding: 'utf8',
    shell: false,
    ...options
  })
  if (result.stdout) process.stdout.write(result.stdout)
  if (result.stderr) process.stderr.write(result.stderr)
  if (result.error) {
    console.error(`ERROR ${result.error.message}`)
    return false
  }
  if (result.status !== 0) {
    console.error(`FAIL exit ${result.status}`)
    return false
  }
  console.log('OK')
  return true
}

function exists(relativePath) {
  return fs.existsSync(path.join(root, relativePath))
}

function warn(message) {
  console.warn(`WARN ${message}`)
}

let ok = true

ok = run('P0 contract checks', 'node', ['scripts/verify-p0-contracts.js']) && ok

console.log('\n== Project prerequisites ==')
for (const dir of ['she-well-ui', 'she-well-admin', 'she-well-mobile']) {
  if (exists(`${dir}/node_modules`)) {
    console.log(`OK ${dir}/node_modules present`)
  } else {
    warn(`${dir}/node_modules missing; run npm install before frontend builds`)
  }
}

const mvn = spawnSync('mvn', ['-v'], {
  cwd: path.join(root, 'she-well-backend'),
  encoding: 'utf8',
  shell: true
})
const mavenOutput = `${mvn.stdout || ''}${mvn.stderr || ''}`
if (mvn.error) {
  warn(`Maven unavailable: ${mvn.error.message}`)
} else if (/Java version:\s*17\./.test(mavenOutput)) {
  console.log('OK Maven is using Java 17')
} else {
  warn('Maven is not using Java 17; backend compile may fail until JAVA_HOME points to a JDK 17 install')
}

console.log('\n== Manual full verification once prerequisites are ready ==')
console.log('Backend: cd she-well-backend && mvn -q -DskipTests compile')
console.log('PC UI: cd she-well-ui && npm run build')
console.log('Admin: cd she-well-admin && npm run build')
console.log('Mobile H5: cd she-well-mobile && npm run build:h5')

process.exit(ok ? 0 : 1)
