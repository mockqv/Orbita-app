import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext';

export default function RotaProtegida({ children }) {
  const { autenticado, carregando } = useAuth();
  const loc = useLocation();

  if (carregando) {
    return (
      <div className="grid min-h-screen place-items-center text-sm text-ink/50">
        Carregando sua sessão…
      </div>
    );
  }
  if (!autenticado) return <Navigate to="/login" replace state={{ de: loc.pathname }} />;
  return children;
}
