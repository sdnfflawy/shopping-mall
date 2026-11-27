<template>
  <div class="shop">
    <header>
      <div class="util">
        <div class="inner">
          <router-link v-if="!auth.user" to="/join">회원가입</router-link>
          <router-link v-else to="/me/edit">내정보수정</router-link>
          <router-link v-if="!auth.user" to="/login">로그인</router-link>
          <a v-else href="javascript:;" @click="logout">로그아웃</a>
          <router-link to="/orders">주문조회</router-link>
          <router-link to="/notice">공지사항</router-link>
          <router-link v-if="isAdmin" to="/admin" class="gold">관리자</router-link>
        </div>
      </div>
      <div class="brandbar">
        <div class="inner">
          <router-link to="/" class="brand">천지흑염소참진액</router-link>
          <nav>
            <router-link to="/products">상품 목록</router-link>
            <router-link to="/reviews">리뷰</router-link>
            <router-link to="/inquiry">문의</router-link>
          </nav>
          <div class="icons">
            <router-link to="/mypage" title="마이페이지">
              <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="8" r="4" /><path d="M4 21c0-4.4 3.6-7 8-7s8 2.6 8 7" /></svg>
            </router-link>
            <router-link to="/cart" title="장바구니">
              <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M3 4h2l2.4 11h11l2-8H6.2" /><circle cx="9" cy="20" r="1.6" /><circle cx="17" cy="20" r="1.6" /></svg>
            </router-link>
          </div>
        </div>
      </div>
    </header>

    <main><router-view :key="$route.fullPath" /></main>

    <footer>
      <div class="inner">
        <div class="flinks">
          <a href="https://example.com" target="_blank" rel="noopener">회사소개</a>
          <router-link to="/terms">이용약관</router-link>
          <router-link to="/privacy">개인정보처리방침</router-link>
          <router-link to="/guide">이용안내</router-link>
        </div>
        <p><b>상호명</b> 주식회사 ㅇㅇㅇㅇ &nbsp; <b>대표자명</b> ㅇㅇㅇ<br />
          <b>사업장 주소</b> 서울 구로구 &nbsp; <b>대표전화</b> 02-1234-1234 &nbsp; <b>사업자 등록번호</b> 123-12-12345<br />
          <b>통신판매업 신고번호</b> 제0000-서울구로-0000</p>
        <p><b>고객센터 정보</b><br /><b>상담 전화</b> 02-1234-1234 &nbsp; <b>상담 이메일</b> example@naver.com &nbsp; <b>CS운영시간</b> 09:00 ~ 18:00</p>
        <p class="copy">Copyright ⓒ 천지흑염소참진액. All Rights Reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script>
import { auth, isAdmin } from '../store/auth';
import { post } from '../api';

export default {
  name: 'ShopLayout',
  data() { return { auth }; },
  computed: { isAdmin() { return isAdmin(); } },
  methods: {
    logout() {
      post('/auth/logout').catch(() => {}).then(() => {
        auth.user = null;
        if (this.$route.path !== '/') this.$router.push('/');
      });
    }
  }
};
</script>

<style scoped>
.shop {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
main {
  flex: 1;
}
.inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 16px;
  display: flex;
  align-items: center;
  gap: 22px;
}
.util {
  background: var(--navy);
  color: #cfd6e6;
  font-size: 13px;
}
.util .inner {
  height: 36px;
  justify-content: flex-end;
  gap: 18px;
}
.util a:hover {
  color: #fff;
}
.util .gold {
  color: #ffd27a;
}
.brandbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, .06);
}
.brandbar .inner {
  height: 70px;
}
.brand {
  font-size: 24px;
  font-weight: 800;
  color: var(--navy);
  letter-spacing: -1px;
}
nav {
  display: flex;
  gap: 30px;
  margin-left: 40px;
  flex: 1;
}
nav a {
  font-size: 16px;
  font-weight: 600;
  color: #444;
  padding: 6px 0;
  border-bottom: 2px solid transparent;
}
nav a.router-link-active {
  color: var(--blue);
  border-bottom-color: var(--blue);
}
.icons {
  display: flex;
  gap: 18px;
  color: var(--navy);
}
.icons a:hover {
  color: var(--blue);
}
footer {
  background: #2b3449;
  color: #aab3c8;
  padding: 28px 0;
  margin-top: 30px;
  font-size: 12.5px;
  line-height: 1.8;
}
footer .inner {
  display: block;
}
.flinks {
  display: flex;
  gap: 22px;
  margin-bottom: 12px
  ;
  color: #dfe5f3;
  font-size: 13px;
}
footer p {
  margin: 8px 0;
}
.copy {
  margin-top: 16px;
  color: #7f89a3;
}
</style>