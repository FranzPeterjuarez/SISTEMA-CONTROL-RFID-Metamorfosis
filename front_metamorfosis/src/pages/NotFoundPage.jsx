import { Link } from 'react-router-dom'
import Button from '../components/ui/Button'
import Card from '../components/ui/Card'

function NotFoundPage() {
  return (
    <div className="flex min-h-screen items-center justify-center px-6">
      <Card className="max-w-xl p-8 text-center">
        <p className="text-sm uppercase tracking-[0.35em] text-cyan-300/70">
          404
        </p>
        <h1 className="mt-4 text-4xl font-semibold text-white">
          Pagina no encontrada
        </h1>
        <p className="mt-3 text-slate-400">
          La ruta solicitada no existe dentro del entorno de Metamorfosis
          Control.
        </p>
        <Link to="/dashboard" className="mt-6 inline-flex">
          <Button>Volver al dashboard</Button>
        </Link>
      </Card>
    </div>
  )
}

export default NotFoundPage
