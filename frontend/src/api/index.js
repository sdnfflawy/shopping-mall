import axios from 'axios';
import { auth } from '../store/auth';
import { loadingBegin, loadingEnd } from '../store/loading';

// 서버 응답은 { success, message, data } 형식. 성공하면 data 만 돌려주고, 실패하면 Error(message)로 던집니다.
const http = axios.create({ baseURL: '/api', timeout: 30000, withCredentials: true });

http.interceptors.request.use(cfg => {
  if (!cfg.silent) loadingBegin();
  return cfg;
});

http.interceptors.response.use(
  res => {
    if (!res.config.silent) loadingEnd();
    const body = res.data;
    if (body && body.success === false) {
      return Promise.reject(new Error(body.message || '요청을 처리하지 못했습니다.'));
    }
    return body ? body.data : null;
  },
  err => {
    if (!err.config || !err.config.silent) loadingEnd();
    const status = err.response && err.response.status;
    const msg = (err.response && err.response.data && err.response.data.message) || '서버와 통신할 수 없습니다.';
    if (status === 401) {
      auth.user = null;
      if (location.hash.indexOf('/login') < 0) {
        location.hash = '/login?redirect=' + encodeURIComponent(location.hash.replace(/^#/, ''));
      }
    }
    const e = new Error(msg);
    e.status = status;
    return Promise.reject(e);
  }
);

export const get = (url, params, opts) => http.get(url, Object.assign({ params }, opts));
export const post = (url, body, opts) => http.post(url, body, opts);
export const put = (url, body, opts) => http.put(url, body, opts);
export const del = (url, opts) => http.delete(url, opts);

/** 이미지 업로드 → 서버가 저장한 주소(/uploads/...) 반환 */
export function upload(file) {
  const fd = new FormData();
  fd.append('file', file);
  return http.post('/uploads', fd).then(d => d.url);
}