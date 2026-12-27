export const THEMES = {
    TECH: { label: 'Tech', accent: '#38e1ff' },
    MUSIC: { label: 'Music', accent: '#ff3d5a' },
    BUSINESS: { label: 'Business', accent: '#e3b866' },
    SPORTS: { label: 'Sports', accent: '#b8ff3a' },
    ARTS: { label: 'Arts', accent: '#ff7a59' },
    OTHER: { label: 'Other', accent: '#c3ccd6' },
}

export const DEFAULT_ACCENT = '#ff7a2f'

export function accentFor(category) {
    return (THEMES[category] && THEMES[category].accent) || DEFAULT_ACCENT
}