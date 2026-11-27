import Vue from 'vue';

// 조회가 0.3초 이상 걸릴 때만 로딩 표시 (깜빡임 방지)
export const loading = Vue.observable({ count: 0, show: false });
let timer = null;

export function loadingBegin() {
  loading.count++;
  if (!timer && !loading.show) {
    timer = setTimeout(() => {
      if (loading.count > 0) loading.show = true;
      timer = null;
    }, 300);
  }
}

export function loadingEnd() {
  loading.count = Math.max(0, loading.count - 1);
  if (loading.count === 0) {
    loading.show = false;
    if (timer) { clearTimeout(timer); timer = null; }
  }
}