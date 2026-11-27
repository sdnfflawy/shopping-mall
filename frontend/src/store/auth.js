import Vue from 'vue';

// 로그인 정보의 원본은 서버 세션입니다. 여기는 화면 표시용 사본입니다.
export const auth = Vue.observable({ user: null, loaded: false });
export const isAdmin = () => !!auth.user && auth.user.role === 'ADMIN';