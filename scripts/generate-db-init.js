const fs = require('fs')
const path = require('path')

const root = path.resolve(__dirname, '..')
const entityDir = path.join(root, 'she-well-backend/src/main/java/com/shewell/entity')
const outDir = path.join(root, 'she-well-backend/src/main/resources/db')

function camelToSnake(name) {
  return name.replace(/([a-z0-9])([A-Z])/g, '$1_$2').toLowerCase()
}

function sqlType(javaType, fieldName) {
  if (javaType === 'Long') return 'BIGINT'
  if (javaType === 'Integer') return 'INT'
  if (javaType === 'Boolean') return 'TINYINT(1)'
  if (javaType === 'BigDecimal') return 'DECIMAL(12,2)'
  if (javaType === 'LocalDate') return 'DATE'
  if (javaType === 'LocalDateTime') return 'DATETIME'
  if (javaType === 'String') {
    const textLike = /(content|description|intro|notes|remark|rules|detail|summary|advice|attachments|images|flowDistribution|symptomsSummary|rejectReason)/i
    return textLike.test(fieldName) ? 'TEXT' : 'VARCHAR(255)'
  }
  return 'VARCHAR(255)'
}

function defaultClause(javaType, fieldName) {
  if (fieldName === 'createTime' || fieldName === 'updateTime') return ' DEFAULT CURRENT_TIMESTAMP'
  if (javaType === 'Integer' && /(count|status|enabled|order|version|days|length|duration|progress|reminder|is[A-Z]|flowLevel|currentWeek|currentDay)/.test(fieldName)) {
    return ' DEFAULT 0'
  }
  if (javaType === 'Boolean') return ' DEFAULT 0'
  return ' DEFAULT NULL'
}

function parseEntity(filePath) {
  const source = fs.readFileSync(filePath, 'utf8')
  const table = source.match(/@TableName\("([^"]+)"\)/)?.[1]
  if (!table) return null

  const fields = []
  const fieldRegex = /^\s*private\s+([A-Za-z0-9_<>]+)\s+([A-Za-z0-9_]+)\s*;/gm
  let match
  while ((match = fieldRegex.exec(source)) !== null) {
    fields.push({ javaType: match[1], name: match[2] })
  }
  return { table, fields }
}

function createTableSql(entity) {
  const lines = entity.fields.map(field => {
    const column = camelToSnake(field.name)
    if (field.name === 'id') {
      return '  `id` BIGINT NOT NULL AUTO_INCREMENT'
    }
    return `  \`${column}\` ${sqlType(field.javaType, field.name)}${defaultClause(field.javaType, field.name)}`
  })

  const indexLines = []
  const columns = new Set(entity.fields.map(field => camelToSnake(field.name)))
  if (columns.has('user_id')) indexLines.push(`  KEY \`idx_${entity.table}_user_id\` (\`user_id\`)`)
  if (columns.has('status')) indexLines.push(`  KEY \`idx_${entity.table}_status\` (\`status\`)`)
  if (columns.has('create_time')) indexLines.push(`  KEY \`idx_${entity.table}_create_time\` (\`create_time\`)`)
  if (entity.table === 'system_config' && columns.has('config_key')) {
    indexLines.push('  UNIQUE KEY `uk_system_config_config_key` (`config_key`)')
  }

  return [
    `CREATE TABLE IF NOT EXISTS \`${entity.table}\` (`,
    ...lines.map(line => `${line},`),
    '  PRIMARY KEY (`id`)' + (indexLines.length ? ',' : ''),
    ...indexLines.map((line, index) => `${line}${index === indexLines.length - 1 ? '' : ','}`),
    ') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;',
    ''
  ].join('\n')
}

const entities = fs.readdirSync(entityDir)
  .filter(file => file.endsWith('.java'))
  .map(file => parseEntity(path.join(entityDir, file)))
  .filter(Boolean)
  .sort((a, b) => a.table.localeCompare(b.table))

fs.mkdirSync(outDir, { recursive: true })

const schema = [
  '-- SheWell local database initialization schema.',
  '-- Generated from entity classes by scripts/generate-db-init.js.',
  '-- Review before applying to production.',
  '',
  'CREATE DATABASE IF NOT EXISTS `she_well` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;',
  'USE `she_well`;',
  '',
  ...entities.map(createTableSql)
].join('\n')

const data = [
  '-- SheWell local seed data.',
  '-- Safe to re-run: rows are keyed by unique config_key values.',
  '',
  'USE `she_well`;',
  '',
  'INSERT INTO `system_config` (`config_key`, `config_value`, `remark`, `create_time`, `update_time`) VALUES',
  "  ('app.name', 'SheWell', '应用名称', NOW(), NOW()),",
  "  ('app.version', '1.0.0', '应用版本', NOW(), NOW()),",
  "  ('ai.default_provider', 'deepseek', '默认 AI 服务提供商', NOW(), NOW()),",
  "  ('ai.deepseek.model', 'deepseek-chat', 'DeepSeek 默认模型', NOW(), NOW()),",
  "  ('ai.deepseek.temperature', '0.7', 'DeepSeek 温度参数', NOW(), NOW()),",
  "  ('ai.deepseek.max_tokens', '2000', 'DeepSeek 最大输出 token', NOW(), NOW())",
  'ON DUPLICATE KEY UPDATE',
  '  `config_value` = VALUES(`config_value`),',
  '  `remark` = VALUES(`remark`),',
  '  `update_time` = NOW();',
  ''
].join('\n')

fs.writeFileSync(path.join(outDir, 'schema.sql'), schema, 'utf8')
fs.writeFileSync(path.join(outDir, 'data.sql'), data, 'utf8')

console.log(`Generated ${entities.length} tables in ${path.relative(root, outDir)}`)
