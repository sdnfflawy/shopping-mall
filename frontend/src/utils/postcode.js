// 우편번호 검색: 다음(카카오) 우편번호 서비스
const SRC = 'https://t1.kakaocdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js';
let loading = null;

function load() {
  if (window.daum && window.daum.Postcode) return Promise.resolve();
  if (!loading) {
    loading = new Promise((resolve, reject) => {
      const s = document.createElement('script');
      s.src = SRC;
      s.onload = resolve;
      s.onerror = () => { loading = null; reject(new Error('우편번호 서비스를 불러오지 못했습니다. 인터넷 연결을 확인하세요.')); };
      document.head.appendChild(s);
    });
  }
  return loading;
}

/** 팝업을 열고, 선택하면 cb({ zip, addr }) 호출 */
export function openPostcode(cb) {
  load().then(() => {
    new window.daum.Postcode({
      oncomplete: data => {
        const addr = data.userSelectedType === 'J' ? data.jibunAddress : data.roadAddress;
        cb({ zip: data.zonecode, addr });
      }
    }).open();
  }).catch(e => alert(e.message));
}