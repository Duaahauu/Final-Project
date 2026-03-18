import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { loginThunk, fetchProfile } from '../store/authSlice';

export const useLogin = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { loading, error } = useSelector((state) => state.auth);

  const login = async (values) => {
    try {
      await dispatch(loginThunk(values)).unwrap();
      await dispatch(fetchProfile()).unwrap();
      navigate('/forum');
    } catch {
      // lỗi đã được xử lý trong Redux state (error)
    }
  };

  return { login, loading, error };
};