// 주문서(상품구매 페이지)로 넘길 상품 목록. 새로고침해도 유지되도록 sessionStorage에 보관.
const KEY = 'shop.checkout';

export function getCheckout() {
  try { return JSON.parse(sessionStorage.getItem(KEY)) || []; } catch (e) { return []; }
}
export function setCheckout(items) {
  sessionStorage.setItem(KEY, JSON.stringify(items));
}
export function clearCheckout() {
  sessionStorage.removeItem(KEY);
}