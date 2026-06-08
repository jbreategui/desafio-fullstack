import { ToastProvider } from './context/ToastContext';
import { Header } from './components/layout/Header';
import { UsersPage } from './pages/UsersPage';

export default function App() {
  return (
    <ToastProvider>
      <div className="min-h-screen">
        <Header />
        <UsersPage />
      </div>
    </ToastProvider>
  );
}
