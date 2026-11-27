import Vue from 'vue';

// 회원가입 3단계(약관 → 정보입력 → 완료) 사이에서 값을 넘기는 용도
export const join = Vue.observable({ agreed: false, result: null });