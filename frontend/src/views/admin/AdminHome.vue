<template>
  <div v-if="d">
    <div class="gap" style="margin-bottom:18px"><h2 class="title" style="margin:0">홈</h2><span class="spacer"></span><span class="muted">{{ todayText }}</span></div>

    <div class="card"><h3 class="h">주문 정보</h3>
      <div class="stats">
        <router-link v-for="k in orderKeys" :key="k" :to="{ path: '/admin/orders', query: { status: k } }" class="stat">
          <span>{{ names[k] }}</span><b>{{ d.orders[k] }}</b></router-link>
      </div></div>

    <div class="row2">
      <div class="card"><h3 class="h">고객 정보</h3>
        <div class="stats">
          <router-link to="/admin/customers" class="stat"><span>가입 고객 수</span><b>{{ d.members.active }}</b></router-link>
          <div class="stat"><span>탈퇴 고객 수</span><b>{{ d.members.withdrawn }}</b></div>
        </div></div>
      <div class="card"><h3 class="h">상품 정보</h3>
        <div class="stats">
          <router-link :to="{ path: '/admin/products', query: { status: 'ON' } }" class="stat"><span>판매중</span><b>{{ d.products.ON }}</b></router-link>
          <router-link :to="{ path: '/admin/products', query: { status: 'SOLDOUT' } }" class="stat"><span>품절(판매안함)</span><b>{{ d.products.SOLDOUT }}</b></router-link>
          <router-link :to="{ path: '/admin/products', query: { status: 'HIDDEN' } }" class="stat"><span>진열안함</span><b>{{ d.products.HIDDEN }}</b></router-link>
        </div></div>
    </div>

    <div class="row2">
      <div class="card"><h3 class="h">최근 공지사항</h3>
        <table class="tbl"><tbody>
          <tr v-for="n in d.notices" :key="n.noticeId"><td class="left">{{ n.title }}</td><td style="width:110px">{{ day(n.regDt) }}</td></tr>
          <tr v-if="!d.notices.length"><td class="empty">공지사항이 없습니다.</td></tr>
        </tbody></table></div>
      <div class="card"><h3 class="h">문의</h3>
        <router-link to="/admin/inquiries" class="stat" style="display:inline-flex"><span>미답변 문의</span><b>{{ d.unansweredInquiries }}</b></router-link></div>
    </div>
  </div>
</template>

<script>
import { get } from '../../api';
import { ORDER_STATUS, day } from '../../utils/format';

export default {
  name: 'AdminHome',
  data() {
    return { d: null, names: ORDER_STATUS, // 관리자가 처리해야 할 상태(입금확인/송장입력/환불)를 먼저 보여줌
      orderKeys: ['BEFORE_DEPOSIT', 'PREPARING', 'CANCEL_REQUESTED', 'RETURNING', 'SHIPPING', 'DELIVERED'] };
  },
  computed: {
    todayText() { return new Date().toLocaleDateString('ko-KR', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }); }
  },
  created() { get('/admin/dashboard').then(d => { this.d = d; }).catch(e => alert(e.message)); },
  methods: { day }
};
</script>

<style scoped>
.h {
  margin: 0 0 14px;
}
.row2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}
.row2 .card {
  margin: 0 0 18px;
}
.stats {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
}
.stat {
  flex: 1;
  min-width: 110px;
  background: #f3f6fc;
  border-radius: 10px;
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  color: #33405c;
}
a.stat:hover {
  background: #e6eefc;
}
.stat b {
  font-size: 28px;
  color: var(--blue);
}
@media (max-width: 900px) { .row2 { grid-template-columns: 1fr; } }
</style>