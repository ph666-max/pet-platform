const PALETTE = {
  food:      { bg: '#FFF3E0', fg: '#E65100', icon: '🍖' },
  toy:       { bg: '#E8F5E9', fg: '#2E7D32', icon: '🎾' },
  medical:   { bg: '#E3F2FD', fg: '#1565C0', icon: '💊' },
  accessory: { bg: '#FCE4EC', fg: '#C62828', icon: '🎀' },
  dog:       { bg: '#FFF8E1', fg: '#F57F17', icon: '🐕' },
  cat:       { bg: '#F3E5F5', fg: '#6A1B9A', icon: '🐈' },
  grooming:  { bg: '#E0F7FA', fg: '#00695C', icon: '✂️' },
  bath:      { bg: '#E8EAF6', fg: '#283593', icon: '🛁' },
  boarding:  { bg: '#FBE9E7', fg: '#BF360C', icon: '🏠' },
  vaccine:   { bg: '#F1F8E9', fg: '#33691E', icon: '💉' },
  default:   { bg: '#F5F5F5', fg: '#616161', icon: '🐾' },
}

function svgPlaceholder(category, text, w = 400, h = 400) {
  const p = PALETTE[category] || PALETTE.default
  const lines = text ? text.split('').reduce((acc, ch, i) => {
    if (i > 0 && i % 6 === 0) acc.push('\n')
    acc.push(ch)
    return acc
  }, []).join('').split('\n') : []
  const lineEls = lines.map((line, i) =>
    `<text x="50%" y="${52 + i * 14}%" font-size="16" fill="${p.fg}" text-anchor="middle" dominant-baseline="middle">${line}</text>`
  ).join('')
  const raw = `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}">
    <rect width="100%" height="100%" fill="${p.bg}" rx="8"/>
    <text x="50%" y="36%" font-size="48" text-anchor="middle" dominant-baseline="middle">${p.icon}</text>
    ${lineEls}
  </svg>`
  return `data:image/svg+xml,${encodeURIComponent(raw)}`
}

export function productImg(product) {
  return svgPlaceholder(product.category || 'default', product.name, 400, 400)
}

export function petImg(pet) {
  return svgPlaceholder(pet.species || 'default', pet.name, 600, 600)
}

export function serviceImg(service) {
  return svgPlaceholder(service.type || 'default', service.name, 600, 400)
}

export function avatarImg(name) {
  return svgPlaceholder('default', name || '用户', 100, 100)
}

export { svgPlaceholder }
