import axios from 'axios';

const axiosInstance = axios.create({
    //Lấy đường dẫn từ file .env
    baseURL: import.meta.env.VITE_API_BASE_URL,
    timeout: 10000,
    headers: {
        'Content-Type':'application/json', 
    },
    withCredentials: true
});
export default axiosInstance;