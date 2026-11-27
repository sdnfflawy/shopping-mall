<template>
  <div class="wrap" style="max-width:720px" v-if="o">
    <div class="card center">
      <h2 style="margin:6px 0">고객님의 주문이<br />정상적으로 완료되었습니다.</h2>
      <p>주문번호 : <b>{{ o.orderNo }}</b></p>
      <p style="font-size:18px">총 결제 금액 : <b style="color:var(--blue)">{{ num(o.payAmount) }}</b>원</p>
    </div>
    <div class="card">
      <h3 style="margin-top:0">구매상품</h3>
      <div v-for="it in o.items" :key="it.itemId" class="gap" style="padding:8px 0;border-bottom:1px solid #eee">
        <Thumb :src="it.imagePath" :text="it.productName" small />
        <div style="flex:1"><b>{{ it.productName }}</b><div class="muted">{{ it.qty }}개</div></div><b>{{ num(it.price * it.qty) }}원</b>
      </div>
      <div class="gap" style="justify-content:space-between;margin-top:10px"><span>배송비</span><span>{{ num(o.shippingFee) }}원</span></div>
    </div>
    <div class="card"><h3 style="margin-top:0">배송지</h3>
      <div class="kv"><div class="k">받는사람</div><div>{{ o.receiverName }}</div><div class="k">주소</div><div>({{ o.zip }}) {{ o.addr }} {{ o.addrDetail }}</div>
        <div class="k">연락처</div><div>{{ o.receiverPhone }}</div><div class="k">배송요청</div><div>{{ o.deliveryMsg || '-' }}</div></div></div>
    <div class="card"><h3 style="margin-top:0">결제수단</h3>
      <div class="kv"><div class="k">결제수단</div><div>무통장입금</div><div class="k">입금자</div><div>{{ o.depositorName }}</div>
        <div class="k">계좌번호</div><div>{{ o.depositBank }}</div></div>
      <p class="muted">위 계좌로 입금해 주시면 입금 확인 후 배송이 시작됩니다.</p>
      <p class="err" style="margin:0">주문일로부터 {{ depositDays }}일 이내에 입금하지 않으면 주문이 자동으로 취소(입금전취소)됩니다.</p></div>
    <div class="card"><h3 style="margin-top:0">결제정보</h3>
      <div class="kv"><div class="k">주문상품</div><div>{{ num(o.totalAmount) }}원</div><div class="k">배송비</div><div>{{ num(o.shippingFee) }}원</div>
        <div class="k">결제금액</div><div><b>{{ num(o.payAmount) }}원</b></div></div></div>
    <div class="gap" style="justify-content:center">
      <router-link :to="'/orders/' + o.orderNo" class="btn primary">주문 확인하기</router-link>
      <router-link to="/products" class="btn">쇼핑 계속하기</router-link>
    </div>
  </div>
</template>

<script>
import Thumb from '../../components/Thumb.vue';
import { get } from '../../api';
import { num } from '../../utils/format';

export default {
  name: 'PayCompleted',
  components: { Thumb },
  data() { return { o: null, depositDays: 7 }; },
  created() {
    get('/orders/' + this.$route.params.orderNo).then(d => { this.o = d; }).catch(e => { alert(e.message); this.$router.push('/'); });
    get('/config', null, { silent: true }).then(c => { this.depositDays = c.depositDays; }).catch(() => {});
  },
  methods: { num }
};
</script>