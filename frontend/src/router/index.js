import Vue from 'vue';
import VueRouter from 'vue-router';
import { auth, isAdmin } from '../store/auth';
import { get } from '../api';

import ShopLayout from '../layouts/ShopLayout.vue';
import AdminLayout from '../layouts/AdminLayout.vue';

Vue.use(VueRouter);

// 화면은 필요할 때 불러옵니다(lazy). 쇼핑몰: views/shop, 관리자: views/admin
const S = name => () => import('../views/shop/' + name + '.vue');
const A = name => () => import('../views/admin/' + name + '.vue');

const routes = [
  {
    path: '/', component: ShopLayout, children: [
      { path: '', component: S('Main') },
      { path: 'login', component: S('Login') },
      { path: 'join', component: S('JoinAgree') },
      { path: 'join/info', component: S('JoinInfo') },
      { path: 'join/done', component: S('JoinDone') },
      { path: 'find-id', component: S('FindId') },
      { path: 'me/edit', component: S('MemberModify'), meta: { auth: true } },
      { path: 'mypage', component: S('MyPage'), meta: { auth: true } },
      { path: 'orders', component: S('OrderHistory'), meta: { auth: true } },
      { path: 'orders/:orderNo', component: S('OrderDetail'), meta: { auth: true } },
      { path: 'orders/:orderNo/return', component: S('ReturnPay'), meta: { auth: true } },   // 단순변심 반품 배송비 결제
      { path: 'notice', component: S('NoticeList') },
      { path: 'notice/:id', component: S('NoticeView') },
      { path: 'cart', component: S('Cart'), meta: { auth: true } },
      { path: 'products', component: S('GoodsList') },
      { path: 'products/:id', component: S('GoodsDetail') },
      { path: 'order/checkout', component: S('GoodsOrder'), meta: { auth: true } },
      { path: 'order/done/:orderNo', component: S('PayCompleted'), meta: { auth: true } },
      { path: 'inquiry', component: S('Inquiry') },
      { path: 'reviews', component: S('ReviewBoard') },
      { path: 'terms', component: S('StaticPage'), props: { kind: 'terms' } },
      { path: 'privacy', component: S('StaticPage'), props: { kind: 'privacy' } },
      { path: 'guide', component: S('StaticPage'), props: { kind: 'guide' } }
    ]
  },
  {
    path: '/admin', component: AdminLayout, meta: { admin: true }, children: [
      { path: '', component: A('AdminHome') },
      { path: 'orders', component: A('AdminOrders') },
      { path: 'products', component: A('AdminProducts') },
      { path: 'customers', component: A('AdminCustomers') },
      { path: 'notices', component: A('AdminNotices') },
      { path: 'inquiries', component: A('AdminInquiries') },
      { path: 'banners', component: A('AdminBanners') }
    ]
  },
  { path: '*', redirect: '/' }
];

const router = new VueRouter({ mode: 'hash', routes, scrollBehavior: () => ({ x: 0, y: 0 }) });

// 처음 한 번 서버에 "지금 로그인 상태인지" 물어봅니다 (새로고침해도 서버 세션으로 유지됨)
async function ensureAuth() {
  if (auth.loaded) return;
  try { auth.user = await get('/auth/me', null, { silent: true }); } catch (e) { auth.user = null; }
  auth.loaded = true;
}

router.beforeEach(async (to, from, next) => {
  await ensureAuth();
  const needAdmin = to.matched.some(r => r.meta.admin);
  const needLogin = needAdmin || to.matched.some(r => r.meta.auth);
  if (needLogin && !auth.user) return next({ path: '/login', query: { redirect: to.fullPath } });
  if (needAdmin && !isAdmin()) { alert('관리자만 접근할 수 있습니다.'); return next('/'); }
  next();
});

export default router;