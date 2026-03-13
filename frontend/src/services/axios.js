import axios from 'axios';
import Cookies from 'js-cookie';

const axiosInstance = axios.create({
    //Lấy đường dẫn từ file .env
    baseURL: import.meta.env.VITE_API_BASE_URL,
    timeout: 10000,
    headers: {
        'Content-Type':'application/json', 
    },
    withCredentials: true
});

// Lấy token từ cookie:
axiosInstance.interceptors.request.use(
    (config) => {
        const token = Cookies.get('accessToken');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);
export default axiosInstance;