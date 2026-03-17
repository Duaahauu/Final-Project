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

// Xử lý refresh token:
let isRefreshing = false;
let failedQueue = [];

const processQueue = (error, token = null) => {
    failedQueue.forEach((prom) => {
        if (error) {
            prom.reject(error);
        } else {
            prom.resolve(token);
        }
    });
    failedQueue = [];
};

axiosInstance.interceptors.response.use(
    (response) => response,
    async (error) => {
        const originalRequest = error.config;

        // Chỉ xử lý lỗi 401 và không retry lại request refresh token
        if (
            error.response?.status === 401 &&
            !originalRequest._retry &&
            !originalRequest.url.includes('/auth/refresh')
        ) {
            if (isRefreshing) {
                // Nếu đang refresh thì đưa request vào hàng đợi
                return new Promise((resolve, reject) => {
                    failedQueue.push({ resolve, reject });
                }).then((token) => {
                    originalRequest.headers.Authorization = `Bearer ${token}`;
                    return axiosInstance(originalRequest);
                }).catch((err) => Promise.reject(err));
            }
  
            originalRequest._retry = true;
            isRefreshing = true;

            try {
                // Gọi API refresh token (refresh token gửi qua httpOnly cookie tự động)
                const response = await axiosInstance.post('/auth/refresh');
                const newAccessToken =
                    response.data.token ||
                    response.data.accessToken ||
                    response.data.data?.token ||
                    response.data.data?.accessToken;

                if (!newAccessToken) throw new Error('Refresh token response missing token field');
                Cookies.set('accessToken', newAccessToken, { expires: 7 });
                axiosInstance.defaults.headers.common.Authorization = `Bearer ${newAccessToken}`;
                originalRequest.headers.Authorization = `Bearer ${newAccessToken}`;

                processQueue(null, newAccessToken);
                return axiosInstance(originalRequest);
            } catch (refreshError) {
                processQueue(refreshError, null);
                // Refresh thất bại -> xóa token và chuyển về trang đăng nhập
                Cookies.remove('accessToken');
                window.location.href = '/login';
                return Promise.reject(refreshError);
            } finally {
                isRefreshing = false;
            }
        }

        return Promise.reject(error);
    }
);

export default axiosInstance;