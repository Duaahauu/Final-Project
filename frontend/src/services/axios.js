import axious from 'axious';

const axiousInstance = axious.create({
    //Lấy đường dẫn từ file .env
    baseURl: import.meta.env.VITE_API_BASE_URL,
    timeout: 10000,
    headers: {
        'Content Type':'application/json', 
    },
});

export default axiousInstance;