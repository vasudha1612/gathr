import { useRef } from 'react'

// Wrap any button or link. It leans toward the cursor while the cursor is near it.
export default function Magnetic({ children, strength = 0.35, className = '' }) {
    const ref = useRef(null)

    function onMouseMove(e) {
        if (!ref.current || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
        const r = ref.current.getBoundingClientRect()
        const x = e.clientX - (r.left + r.width / 2)
        const y = e.clientY - (r.top + r.height / 2)
        ref.current.style.transform = `translate(${x * strength}px, ${y * strength}px)`
    }

    function onMouseLeave() {
        if (ref.current) ref.current.style.transform = ''
    }

    return (
        <span ref={ref} onMouseMove={onMouseMove} onMouseLeave={onMouseLeave}
              className={'magnetic inline-block ' + className}>
      {children}
    </span>
    )
}