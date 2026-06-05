// Ícones em SVG inline (sem dependência externa — leveza).
const paths = {
  feed: 'M4 6h16M4 12h16M4 18h10',
  rocket:
    'M14 4c3 0 6 3 6 6 0 0-2 5-6 9-4-4-6-9-6-9 0-3 3-6 6-6Zm0 6.5a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3ZM7 17c-1.5 1-2 4-2 4s3-.5 4-2',
  badge:
    'M12 3l2.2 1.5 2.6-.3 1 2.4 2.2 1.4-.8 2.5.8 2.5-2.2 1.4-1 2.4-2.6-.3L12 21l-2.2-1.5-2.6.3-1-2.4L4 16.3l.8-2.5L4 11.3l2.2-1.4 1-2.4 2.6.3L12 3Z',
  heart: 'M12 20s-7-4.3-9.3-8.1C1.2 9.3 2.4 6 5.5 6 7.3 6 8.6 7 12 10c3.4-3 4.7-4 6.5-4 3.1 0 4.3 3.3 2.8 5.9C19 15.7 12 20 12 20Z',
  comment: 'M21 12a8 8 0 0 1-11.5 7.2L4 20l.8-5A8 8 0 1 1 21 12Z',
  user: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8Zm-7 8a7 7 0 0 1 14 0',
  sparkle: 'M12 3l1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8L12 3Z',
  logout: 'M15 12H4m0 0l4-4m-4 4l4 4m4-11h5v14h-5',
  check: 'M5 12l4.5 4.5L19 7',
  shield: 'M12 3l7 3v6c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3Z',
  arrow: 'M5 12h14m0 0l-6-6m6 6l-6 6',
  lock: 'M7 11V8a5 5 0 0 1 10 0v3M5 11h14v9H5z',
};

export default function Icon({ name, className = 'w-5 h-5', stroke = 1.7 }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth={stroke}
      strokeLinecap="round"
      strokeLinejoin="round"
      className={className}
      aria-hidden="true"
    >
      <path d={paths[name] || ''} />
    </svg>
  );
}
