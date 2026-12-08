import axios from 'axios';

export default axios.create({ baseURL: '/api', withCredentials: true });
export const errMsg = (e, fallback = 'Something went wrong') => e.response?.data?.message || fallback;
