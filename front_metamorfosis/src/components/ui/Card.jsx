function Card({ children, className = '' }) {
  return <div className={`glass-panel rounded-3xl ${className}`}>{children}</div>
}

export default Card
