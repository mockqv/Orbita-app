export default function Card({ as: Tag = 'div', className = '', hover = false, children, ...props }) {
  return (
    <Tag
      className={`rounded-xl2 border border-line bg-surface shadow-soft
        ${hover ? 'transition hover:shadow-lift hover:-translate-y-0.5' : ''} ${className}`}
      {...props}
    >
      {children}
    </Tag>
  );
}
