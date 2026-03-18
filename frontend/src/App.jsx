import { useEffect } from 'react';
import { useDispatch } from 'react-redux';
import { AppRoutes } from './routes/AppRoutes';
import { fetchProfile } from './features/auth/store/authSlice';

function App() {
  const dispatch = useDispatch();

  // Restore session: nếu httpOnly cookie còn hợp lệ thì tự động đăng nhập lại
  useEffect(() => {
    dispatch(fetchProfile());
  }, [dispatch]);

  return <AppRoutes />;
}

export default App;
