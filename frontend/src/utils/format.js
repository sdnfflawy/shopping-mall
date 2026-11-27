// 주문처리상태 (백엔드 OrderService 와 같은 값)
export const ORDER_STATUS = {
  BEFORE_DEPOSIT: '입금전', PREPARING: '배송준비중', SHIPPING: '배송중', DELIVERED: '배송완료',
  UNPAID_CANCELED: '입금전취소', CANCEL_REQUESTED: '취소처리중', CANCELED: '주문취소',
  RETURNING: '반품처리중', RETURNED: '반품완료'
};
// 관리자가 [변경]으로 바꿀 수 있는 다음 상태 (백엔드 OrderService.ADMIN_NEXT 와 같아야 함)
export const ADMIN_NEXT = {
  BEFORE_DEPOSIT: ['PREPARING', 'UNPAID_CANCELED'],
  PREPARING: ['SHIPPING', 'BEFORE_DEPOSIT', 'CANCELED'],
  SHIPPING: ['DELIVERED'],
  CANCEL_REQUESTED: ['CANCELED'],
  RETURNING: ['RETURNED']
};
export const RETURN_REASONS = { DEFECT: '제품불량', WRONG_ITEM: '오배송', DAMAGED: '파손', CHANGE_MIND: '단순변심' };
export const CLAIM_TYPE = { CANCEL: '주문취소', RETURN: '반품' };
// 주문상품(줄)별 반품상태 (부분반품)
export const ITEM_STATUS = { NORMAL: '', RETURNING: '반품처리중', RETURNED: '반품완료', RETURN_REJECTED: '반품불가' };
export const isPartialReturn = o => o.orderStatus === 'DELIVERED' && o.returnedCount > 0;
// 환불계좌 은행 (백엔드 Valid.REFUND_BANKS 와 같아야 함)
export const REFUND_BANKS = ['국민은행', '신한은행', '우리은행', '하나은행', '기업은행', '농협은행', 'SC제일은행', '한국씨티은행',
  '카카오뱅크', '케이뱅크', '토스뱅크', 'iM뱅크', '부산은행', '경남은행', '광주은행', '전북은행',
  '제주은행', '수협은행', '새마을금고', '신협', '우체국'];
export const hasRefundAccount = m => !!(m && m.refundBank && m.refundAccount && m.refundHolder);
export const refundText = (bank, account, holder) => (bank ? bank + ' ' + account + ' (예금주 : ' + holder + ')' : '-');
export const PRODUCT_STATUS = { ON: '판매함', SOLDOUT: '판매안함', HIDDEN: '진열안함' };
export const PAY_METHOD = { BANK: '무통장입금' };
export const CARRIERS = [['01', 'SKT'], ['02', 'KT'], ['03', 'LG U+'], ['04', 'SKT(알뜰)'], ['05', 'KT(알뜰)'], ['06', 'LG U+(알뜰)']];
export const carrierName = c => { const f = CARRIERS.filter(x => x[0] === c)[0]; return f ? f[1] : ''; };
// 주문조회의 '취소/반품 내역' 탭에 들어가는 상태
export const CANCEL_GROUP = ['UNPAID_CANCELED', 'CANCEL_REQUESTED', 'CANCELED', 'RETURNING', 'RETURNED'];

export const num = n => Number(n || 0).toLocaleString('ko-KR');
export const won = n => '₩' + num(n);
export const day = s => (s || '').slice(0, 10);

/** 배송중/배송완료일 때 택배 정보 문구: " (롯데택배 : 1234-5678)" */
export function courierText(o) {
  if ((o.orderStatus === 'SHIPPING' || o.orderStatus === 'DELIVERED') && o.courier) {
    return ' (' + o.courier + (o.trackingNo ? ' : ' + o.trackingNo : '') + ')';
  }
  return '';
}
export const statusText = o => (ORDER_STATUS[o.orderStatus] || o.orderStatus)
  + (isPartialReturn(o) ? '(부분반품)' : '')
  + (o.orderStatus === 'DELIVERED' && o.purchaseConfirmYn === 'Y' ? ' · 구매확정' : '') + courierText(o);
/** 상품 줄 하나의 상태 문구: 반품한 상품이면 그 상품의 반품상태, 아니면 주문 상태 */
export const itemStatusText = (o, it) => (it.itemStatus && it.itemStatus !== 'NORMAL' ? ITEM_STATUS[it.itemStatus] : statusText(o));
/** 후기 작성 가능: 배송완료 주문 + 반품하지 않은 상품 (반품불가된 상품은 고객이 갖고 있으므로 가능) */
export const canReview = (o, it) => o.orderStatus === 'DELIVERED' && it.itemStatus !== 'RETURNED' && it.itemStatus !== 'RETURNING';

const pad = n => (n < 10 ? '0' + n : '' + n);
export const ymd = d => d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
export const today = () => ymd(new Date());
export function daysAgo(n) { const d = new Date(); d.setDate(d.getDate() - n); return ymd(d); }
export function monthsAgo(n) { const d = new Date(); d.setMonth(d.getMonth() - n); return ymd(d); }
export function monthRange() {
  const d = new Date();
  return [ymd(new Date(d.getFullYear(), d.getMonth(), 1)), ymd(new Date(d.getFullYear(), d.getMonth() + 1, 0))];
}

/** 숫자만 입력해도 010-1234-5678 형태로 */
export function fmtPhone(v) {
  const d = (v || '').replace(/[^0-9]/g, '').slice(0, 11);
  if (d.length < 4) return d;
  if (d.length < 8) return d.slice(0, 3) + '-' + d.slice(3);
  if (d.length < 11) return d.slice(0, 3) + '-' + d.slice(3, 6) + '-' + d.slice(6);
  return d.slice(0, 3) + '-' + d.slice(3, 7) + '-' + d.slice(7);
}
export const validPhone = v => /^01[0-9]-\d{3,4}-\d{4}$/.test(v || '');
export const validEmail = v => /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(v || '');
export const validPassword = v => !!v && v.length >= 8 && v.length <= 20 && /[A-Za-z]/.test(v) && /[0-9]/.test(v);