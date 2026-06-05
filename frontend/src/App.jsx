import { Routes, Route } from 'react-router-dom';
import RotaProtegida from './auth/RotaProtegida';
import AppShell from './components/AppShell';
import Landing from './pages/Landing';
import Login from './pages/Login';
import Feed from './pages/Feed';
import PostDetalhe from './pages/PostDetalhe';
import Viagens from './pages/Viagens';
import ViagemDetalhe from './pages/ViagemDetalhe';
import Credencial from './pages/Credencial';
import SobreCarteira from './pages/SobreCarteira';
import Companheiro from './pages/Companheiro';
import Profissional from './pages/Profissional';
import Perfil from './pages/Perfil';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/login" element={<Login />} />
      <Route
        element={
          <RotaProtegida>
            <AppShell />
          </RotaProtegida>
        }
      >
        <Route path="/feed" element={<Feed />} />
        <Route path="/post/:id" element={<PostDetalhe />} />
        <Route path="/viagens" element={<Viagens />} />
        <Route path="/viagens/:id" element={<ViagemDetalhe />} />
        <Route path="/credencial" element={<Credencial />} />
        <Route path="/credencial/sobre" element={<SobreCarteira />} />
        <Route path="/companheiro" element={<Companheiro />} />
        <Route path="/profissional" element={<Profissional />} />
        <Route path="/perfil" element={<Perfil />} />
      </Route>
    </Routes>
  );
}
