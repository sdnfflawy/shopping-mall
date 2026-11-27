<template>
  <div class="wrap">
    <h2 class="title">주문조회</h2>
    <div class="filter">
      <select v-model="status"><option value="">전체 주문처리상태</option><option v-for="(n, k) in names" :key="k" :value="k">{{ n }}</option></select>
      <input v-model="from" type="date" /> ~ <input v-model="to" type="date" />
      <button class="btn sm" @click="range(0)">오늘</button><button class="btn sm" @click="range(1)">1개월</button>
      <button class="btn sm" @click="range(3)">3개월</button><button class="btn sm" @click="range(6)">6개월</button>
      <button class="btn primary" @click="load">조회</button>
    </div>
    <div class="tabs">
      <a :class="{ on: tab === 'normal' }" @click="tab = 'normal'">주문내역조회 ({{ normal.length }})</a>
      <a :class="{ on: tab === 'cancel' }" @click="tab = 'cancel'">취소/반품 내역 ({{ cancel.length }})</a>
    </div>
    <OrderList :orders="tab === 'normal' ? normal : cancel" @reload="load" />
  </div>
</template>

<script>
import OrderList from '../../components/OrderList.vue';
import { get } from '../../api';
import { ORDER_STATUS, CANCEL_GROUP, today, monthsAgo } from '../../utils/format';

export default {
  name: 'OrderHistory',
  components: { OrderList },
  data() {
    return { names: ORDER_STATUS, status: this.$route.query.status || '', from: monthsAgo(3), to: today(), tab: 'normal', all: [] };
  },
  computed: {
    normal() { return this.all.filter(o => CANCEL_GROUP.indexOf(o.orderStatus) < 0); },
    // 취소/반품 내역: 취소·반품 상태 주문 + 일부 상품만 반품된(부분반품) 주문
    cancel() { return this.all.filter(o => CANCEL_GROUP.indexOf(o.orderStatus) >= 0 || o.returnedCount > 0); }
  },
  created() {
    // 마이페이지에서 취소/반품 상태 링크로 들어오면 해당 탭을 먼저 보여줌
    if (CANCEL_GROUP.indexOf(this.status) >= 0 || this.$route.query.tab === 'cancel') this.tab = 'cancel';
    this.load();
  },
  methods: {
    range(m) { this.to = today(); this.from = m === 0 ? today() : monthsAgo(m); this.load(); },
    load() { get('/orders', { status: this.status, from: this.from, to: this.to }).then(d => { this.all = d; }).catch(e => alert(e.message)); }
  }
};
</script>