<template>
  <div class="admin">
    <aside>
      <div class="logo">관리자</div>
      <router-link to="/admin" exact>홈</router-link>
      <router-link to="/admin/orders">주문</router-link>
      <router-link to="/admin/products">상품</router-link>
      <router-link to="/admin/customers">고객</router-link>
      <router-link to="/admin/notices">공지</router-link>
      <router-link to="/admin/inquiries">문의</router-link>
      <router-link to="/admin/banners">배너</router-link>
      <div class="bottom">
        <router-link to="/">쇼핑몰 보기</router-link>
        <a href="javascript:;" @click="logout">로그아웃</a>
      </div>
    </aside>
    <section><router-view :key="$route.fullPath" /></section>
  </div>
</template>

<script>
import { auth } from '../store/auth';
import { post } from '../api';

export default {
  name: 'AdminLayout',
  methods: {
    logout() {
      post('/auth/logout').catch(() => {}).then(() => { auth.user = null; this.$router.push('/login'); });
    }
  }
};
</script>

<style scoped>
.admin {
  display: flex;
  min-height: 100vh;
}
aside {
  width: 190px;
  background: var(--navy);
  color: #cfd6e6;
  display: flex;
  flex-direction: column;
  flex: none; 
  position: sticky;
  top: 0;
  height: 100vh;
}
aside .logo {
  color: #fff;
  font-weight: 800;
  font-size: 18px;
  padding: 22px 20px;
  border-bottom: 1px solid #33405c;
}
aside a {
  padding: 14px 20px;
  font-size: 15px;
  display: block;
  border-left: 3px solid transparent;
}
aside a:hover {
  background: #2b3a5e;
  color: #fff;
}
aside a.router-link-active {
  background: #2b3a5e;
  color: #fff;
  border-left-color: #4d8bff;
  font-weight: 700;
}
aside .bottom {
  margin-top: auto;
  border-top: 1px solid #33405c;
}
aside .bottom a {
  font-size: 13px;
  color: #ffd27a;
}
section {
  flex: 1;
  padding: 26px 28px;
  min-width: 0;
}
</style>
