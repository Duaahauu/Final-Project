import { useNavigate } from 'react-router-dom';

export const useAuthGate = () => {
  const navigate = useNavigate();
  return () => navigate('/login');
};