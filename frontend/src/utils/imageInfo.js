// 관리자가 이미지를 고르면 가로x세로 크기를 읽어서 안내 문구를 만들어 줍니다.
export const PRODUCT_SIZE = '600×600';       // 상품 이미지 권장 크기(정사각형)
export const BANNER_SIZE = '1100×360';       // 메인 배너 권장 크기(가로×세로)
const BANNER_W = 1100;
const BANNER_H = 360;

/** 선택한 파일의 { w, h } (읽지 못하면 null) */
export function readSize(file) {
  return new Promise(resolve => {
    const url = URL.createObjectURL(file);
    const img = new Image();
    img.onload = () => { resolve({ w: img.naturalWidth, h: img.naturalHeight }); URL.revokeObjectURL(url); };
    img.onerror = () => { resolve(null); URL.revokeObjectURL(url); };
    img.src = url;
  });
}

export function productNote(sz) {
  if (!sz) return '';
  let t = '선택한 이미지: ' + sz.w + '×' + sz.h + 'px. ';
  t += sz.w === sz.h ? '정사각형이라 빈 공간 없이 꽉 차게 보입니다.'
    : '가로/세로 비율이 달라서 잘리지 않고 전체가 보이도록 축소되며, 남는 공간은 무늬로 채워집니다.';
  if (Math.max(sz.w, sz.h) < 600) t += ' (긴 쪽이 600px보다 작아서 화면에서 조금 흐리게 보일 수 있습니다.)';
  return t;
}

export function bannerNote(sz) {
  if (!sz) return '';
  let t = '선택한 이미지: ' + sz.w + '×' + sz.h + 'px. ';
  const diff = Math.abs((sz.w / sz.h) / (BANNER_W / BANNER_H) - 1);
  t += diff <= 0.1 ? '권장 비율과 거의 같아서 거의 잘리지 않습니다.'
    : '권장 비율(' + BANNER_W + '×' + BANNER_H + ')과 달라서 위아래 또는 좌우가 잘릴 수 있습니다.';
  if (sz.w < BANNER_W) t += ' (가로가 ' + BANNER_W + 'px보다 작아서 화면에서 흐리게 보일 수 있습니다.)';
  return t;
}