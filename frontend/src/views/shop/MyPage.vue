<template>
  <div class="wrap">
    <div class="card hello">
      <div>
        <div class="muted">안녕하세요.</div>
        <h2 style="margin:4px 0 0">{{ auth.user.name }} 님!</h2>
      </div>
      <!-- 광고캐시백 정보: 연동 전에는 자리만 표시합니다 (추후 광고캐시백 API 연동) -->
      <div class="cb">
        <div><span class="muted">은행명</span> <b>-</b></div>
        <div><span class="muted">계좌번호</span> <b>-</b></div>
        <div><span class="muted">통산수당</span> <b>0원</b></div>
      </div>
      <a v-if="cashbackUrl" :href="cashbackUrl" target="_blank" rel="noopener" class="btn dark">광고캐시백</a>
      <button v-else class="btn dark" @click="alertCb">광고캐시백</button>
    </div>

    <div class="card">
      <h3 style="margin-top:0">나의 주문처리 현황 <span class="muted" style="font-size:13px">(최근 3개월 기준)</span></h3>
      <div class="gap" style="gap:30px;margin-bottom:16px">
        <span>취소 : <b>{{ c.UNPAID_CANCELED + c.CANCEL_REQUESTED + c.CANCELED }}</b></span><span>교환 : <b>0</b></span><span>반품 : <b>{{ c.RETURNING + c.RETURNED }}</b></span>
      </div>
      <div class="stat">
        <template v-for="(k, i) in keys">
          <router-link :key="k" :to="{ path: '/orders', query: { status: k } }" class="box"><b>{{ c[k] }}</b><span>{{ names[k] }}</span></router-link>
          <span v-if="i < keys.length - 1" :key="k + '>'" class="arrow">&gt;</span>
        </template>
      </div>
    </div>

    <div class="gap" style="margin:22px 0 10px"><h3 style="margin:0">주문내역 조회</h3><span class="spacer"></span><router-link to="/orders" class="link">상세보기 &gt;</router-link></div>
    <OrderList :orders="recent" @reload="load" />
  </div>
</template>

<script>
import OrderList from '../../components/OrderList.vue';
import { auth } from '../../store/auth';
import { get } from '../../api';
import { ORDER_STATUS } from '../../utils/format';

export default {
  name: 'MyPage',
  components: { OrderList },
  data() {
    return { auth, c: { BEFORE_DEPOSIT: 0, PREPARING: 0, SHIPPING: 0, DELIVERED: 0, UNPAID_CANCELED: 0, CANCEL_REQUESTED: 0, CANCELED: 0, RETURNING: 0, RETURNED: 0 },
      recent: [], keys: ['BEFORE_DEPOSIT', 'PREPARING', 'SHIPPING', 'DELIVERED'], names: ORDER_STATUS, cashbackUrl: '' };
  },
  created() {
    this.load();
    get('/config', null, { silent: true }).then(c => { this.cashbackUrl = c.cashbackUrl; }).catch(() => {});
  },
  methods: {
    load() { get('/orders/summary').then(d => { this.c = d.counts; this.recent = d.recent; }).catch(e => alert(e.message)); },
    alertCb() { alert('광고캐시백 주소가 아직 설정되지 않았습니다. (backend application.yml 의 shop.cashback-url)'); }
  }
};
</script>

<style scoped>
.hello {
  display: flex;
  align-items: center;
  gap: 30px;
  flex-wrap: wrap;
}
.cb {
  flex: 1;
  display: flex;
  gap: 26px;
  flex-wrap: wrap;
}
.stat {
  display: flex;
  align-items: center;
  justify-content: space-around;
}
.box {
  text-align: center;
  padding: 12px 22px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  border-radius: 8px;
}
.box:hover {
  background: #f3f6fc;
}
.box b {
  font-size: 26px;
  color: var(--blue);
}
.arrow {
  color: #bbb;
  font-size: 22px;
}
</style>