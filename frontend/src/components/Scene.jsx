import { accentFor } from '../themes'

const SKYLINE = [
    [0, 110, 60], [70, 60, 50], [130, 90, 40], [180, 30, 56], [246, 80, 44], [300, 50, 60], [370, 100, 46],
    [426, 20, 52], [488, 70, 48], [546, 95, 60], [616, 40, 50], [676, 85, 56], [742, 60, 58],
]
const NODES = [[220, 160], [460, 120], [190, 350], [420, 310], [660, 350], [340, 130], [300, 300], [580, 200], [620, 370]]

function Steel({ a }) {
    return (
        <>
            <div className="absolute inset-0" style={{ background: 'radial-gradient(ellipse at 50% 0%, #1a1d21 0%, #0a0b0d 70%)' }} />
            <div className="brushed absolute inset-0" />
            <div className="anim-sheen absolute inset-y-0 w-1/3"
                 style={{ background: 'linear-gradient(100deg, transparent, rgba(255,255,255,0.07), transparent)' }} />
            <div className="absolute inset-x-0 top-0 h-px" style={{ background: `linear-gradient(90deg, transparent, ${a}88, transparent)` }} />
        </>
    )
}

function Tech({ a }) {
    const mask = 'radial-gradient(ellipse at 50% 30%, black 20%, transparent 75%)'
    return (
        <>
            <div className="absolute inset-0" style={{ background: 'radial-gradient(ellipse at 50% 0%, #0b2630 0%, #05090d 62%)' }} />
            <div className="absolute inset-0 opacity-70" style={{
                backgroundImage: `linear-gradient(${a}22 1px, transparent 1px), linear-gradient(90deg, ${a}22 1px, transparent 1px)`,
                backgroundSize: '44px 44px', maskImage: mask, WebkitMaskImage: mask,
            }} />
            <svg className="absolute inset-0 h-full w-full" viewBox="0 0 800 500" preserveAspectRatio="xMidYMid slice"
                 fill="none" stroke={a} strokeOpacity="0.5" strokeWidth="1.5">
                <path className="anim-trace" d="M0 120 H180 L220 160 H420 L460 120 H800" />
                <path className="anim-trace" style={{ animationDelay: '-2s' }} d="M0 300 H140 L190 350 H380 L420 310 H620 L660 350 H800" />
                <path className="anim-trace" style={{ animationDelay: '-4s' }} d="M300 0 V90 L340 130 V260 L300 300 V500" />
                <path className="anim-trace" style={{ animationDelay: '-1s' }} d="M620 0 V160 L580 200 V330 L620 370 V500" />
                <g fill={a} stroke="none" opacity="0.8">
                    {NODES.map(([x, y]) => <circle key={x + '-' + y} cx={x} cy={y} r="3.5" />)}
                </g>
            </svg>
            <div className="anim-scan absolute inset-x-0 h-24"
                 style={{ background: `linear-gradient(to bottom, transparent, ${a}1f, transparent)` }} />
        </>
    )
}

function Music({ a }) {
    const bars = Array.from({ length: 30 }, (_, i) => i)
    const beams = [[10, -20, a], [38, 0, '#ffffff'], [66, 20, a]]
    return (
        <>
            <div className="absolute inset-0" style={{ background: 'radial-gradient(ellipse at 50% 100%, #3a0a14 0%, #0c0507 66%)' }} />
            {beams.map(([left, deg, color]) => (
                <div key={left} className="beam anim-sway absolute top-[-6%] h-[118%] w-[26%]"
                     style={{ left: left + '%', '--r': deg + 'deg', opacity: 0.32, mixBlendMode: 'screen',
                         background: `linear-gradient(to bottom, ${color}cc, ${color}00 85%)` }} />
            ))}
            <div className="absolute inset-x-0 bottom-0 flex h-1/3 items-end gap-[6px] px-3">
                {bars.map((i) => (
                    <div key={i} className="eqbar anim-eq h-full flex-1 rounded-t-sm"
                         style={{ '--h': (0.2 + ((i * 37) % 10) / 14).toFixed(2),
                             animationDuration: (0.7 + (i % 7) * 0.12).toFixed(2) + 's', animationDelay: (-i * 0.13).toFixed(2) + 's',
                             background: `linear-gradient(to top, ${a}, ${a}22)` }} />
                ))}
            </div>
        </>
    )
}

function Business({ a }) {
    return (
        <>
            <Steel a={a} />
            <svg className="absolute inset-x-0 bottom-0 h-1/2 w-full" viewBox="0 0 800 200" preserveAspectRatio="none" fill={a} fillOpacity="0.1">
                {SKYLINE.map(([x, top, w]) => <rect key={x} x={x} y={top} width={w} height={200 - top} />)}
            </svg>
            <div className="absolute inset-x-0 bottom-[22%] h-px" style={{ background: `linear-gradient(90deg, transparent, ${a}66, transparent)` }} />
        </>
    )
}

function Sports({ a }) {
    return (
        <>
            <div className="absolute inset-0" style={{ background: 'radial-gradient(ellipse at 50% 120%, #0f1f08 0%, #080b06 62%)' }} />
            <div className="absolute inset-0"
                 style={{ background: `radial-gradient(circle at 12% -10%, ${a}33, transparent 45%), radial-gradient(circle at 88% -10%, ${a}33, transparent 45%)` }} />
            <svg className="absolute inset-0 h-full w-full" viewBox="0 0 800 500" preserveAspectRatio="xMidYMid slice" fill="none" stroke={a}>
                {[0, 1, 2, 3, 4, 5].map((i) => (
                    <ellipse key={i} className={i < 2 ? 'anim-lane' : ''} cx="400" cy="470" rx={220 + i * 70} ry={90 + i * 34}
                             strokeWidth="1.5" strokeOpacity={0.4 - i * 0.05} />
                ))}
            </svg>
        </>
    )
}

function Arts({ a }) {
    const mask = 'linear-gradient(to bottom, black, transparent 85%)'
    return (
        <>
            <div className="absolute inset-0" style={{ background: '#0d0809' }} />
            <div className="anim-drift absolute -left-20 top-10 h-96 w-96 rounded-full opacity-25 blur-3xl" style={{ background: a }} />
            <div className="anim-drift absolute right-0 top-1/3 h-80 w-80 rounded-full opacity-20 blur-3xl" style={{ background: '#ffb03a', animationDelay: '-6s' }} />
            <div className="anim-drift absolute bottom-0 left-1/3 h-80 w-80 rounded-full opacity-20 blur-3xl" style={{ background: '#ff4d8d', animationDelay: '-11s' }} />
            <div className="absolute inset-0 opacity-25" style={{
                backgroundImage: `radial-gradient(${a} 1.2px, transparent 1.7px)`, backgroundSize: '16px 16px',
                maskImage: mask, WebkitMaskImage: mask,
            }} />
        </>
    )
}

export default function Scene({ category, calm = false, veil = true, className = 'absolute inset-0' }) {
    const a = accentFor(category)
    let body
    if (category === 'TECH') body = <Tech a={a} />
    else if (category === 'MUSIC') body = <Music a={a} />
    else if (category === 'BUSINESS') body = <Business a={a} />
    else if (category === 'SPORTS') body = <Sports a={a} />
    else if (category === 'ARTS') body = <Arts a={a} />
    else body = <Steel a={a} />

    return (
        <div key={category || 'all'} aria-hidden
             className={'scene-in pointer-events-none overflow-hidden ' + className + (calm ? ' calm' : '')}>
            {body}
            {veil && <div className="absolute inset-0 bg-gradient-to-b from-[#0a0b0d]/30 via-[#0a0b0d]/60 to-[#0a0b0d]" />}
        </div>
    )
}