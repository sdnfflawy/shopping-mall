<template>
  <div class="wrap" v-if="p">
    <div class="card top">
      <div class="img"><Thumb :src="p.imagePath" :text="p.name" /></div>
      <div class="info">
        <h2 style="margin-top:0">{{ p.name }}</h2>
        <div class="kv">
          <div class="k">소비자가</div><div>{{ won(p.consumerPrice) }}</div>
          <div class="k">판매가</div><div><b style="color:var(--blue);font-size:18px">{{ won(p.price) }}</b></div>
          <div class="k">배송방법</div><div>택배</div>
          <div class="k">배송비</div><div>{{ shipping ? won(shipping) : '무료' }}</div>
        </div>
        <div class="gap opt">
          <span style="flex:1">{{ p.name }}</span>
          <button class="btn sm" @click="qty = Math.max(1, qty - 1)">-</button>
          <input v-model.number="qty" type="number" min="1" max="99" style="width:60px;text-align:center" @change="fixQty" />
          <button class="btn sm" @click="qty = Math.min(99, qty + 1)">+</button>
          <span style="width:100px;text-align:right">{{ won(p.price * qty) }}</span>
        </div>
        <div class="gap" style="justify-content:space-between;margin:14px 0"><b>총 금액</b><b style="font-size:20px">{{ won(p.price * qty) }} ({{ qty }}개)</b></div>
        <div class="gap">
          <button class="btn primary" style="flex:1;padding:13px" :disabled="soldout" @click="buy">{{ soldout ? '품절' : '구매하기' }}</button>
          <button class="btn" style="flex:1;padding:13px" :disabled="soldout" @click="addCart">장바구니</button>
        </div>
      </div>
    </div>

    <div class="tabs"><a :class="{ on: tab === 'detail' }" @click="tab = 'detail'">상세정보</a>
      <a :class="{ on: tab === 'review' }" @click="tab = 'review'">상품후기 ({{ reviews.length }})</a>
      <a :class="{ on: tab === 'guide' }" @click="tab = 'guide'">배송/교환/환불 안내</a></div>

    <div class="card" v-if="tab === 'detail'">
      <!-- 상세설명은 관리자가 입력한 HTML입니다 (관리자만 입력 가능) -->
      <div v-if="p.description" v-html="p.description" class="desc"></div>
      <p v-else class="muted center">등록된 상세설명이 없습니다.</p>
    </div>
    <div class="card" v-if="tab === 'review'">
      <p class="muted" style="margin-top:0">이 상품을 구매한 분만 작성할 수 있는 후기입니다. (최근 5개)</p>
      <table class="tbl">
        <tbody>
          <tr v-for="r in reviews" :key="r.reviewId" class="click" @click="viewId = r.reviewId">
            <td style="width:110px">{{ r.memberId }}</td><td class="left">{{ r.content }}</td><td style="width:110px">{{ day(r.regDt) }}</td>
          </tr>
          <tr v-if="!reviews.length"><td class="empty">아직 후기가 없습니다.</td></tr>
        </tbody>
      </table>
    </div>
    <div class="card pre" v-if="tab === 'guide'">{{ delivery }}</div>
    <ReviewViewModal v-if="viewId" :reviewId="viewId" @close="viewId = null" />
  </div>
</template>

<script>
import Thumb from '../../components/Thumb.vue';
import ReviewViewModal from '../../components/ReviewViewModal.vue';
import { auth } from '../../store/auth';
import { setCheckout } from '../../store/checkout';
import { get, post } from '../../api';
import { won, day } from '../../utils/format';
import { DELIVERY_INFO } from '../../utils/terms';

export default {
  name: 'GoodsDetail',
  components: { Thumb, ReviewViewModal },
  data() { return { p: null, qty: 1, tab: 'detail', reviews: [], viewId: null, shipping: 0, delivery: DELIVERY_INFO }; },
  computed: { soldout() { return this.p && this.p.status !== 'ON'; } },
  created() {
    const id = this.$route.params.id;
    get('/products/' + id).then(d => { this.p = d; }).catch(e => { alert(e.message); this.$router.push('/products'); });
    get('/products/' + id + '/reviews', { limit: 5 }, { silent: true }).then(d => { this.reviews = d; }).catch(() => {});
    get('/config', null, { silent: true }).then(c => { this.shipping = c.shippingFee; }).catch(() => {});
  },
  methods: {
    won, day,
    fixQty() { this.qty = Math.min(99, Math.max(1, parseInt(this.qty, 10) || 1)); },
    needLogin() {
      if (auth.user) return false;
      if (confirm('로그인이 필요합니다. 로그인 페이지로 이동할까요?')) this.$router.push({ path: '/login', query: { redirect: this.$route.fullPath } });
      return true;
    },
    buy() {
      if (this.needLogin()) return;
      setCheckout([{ productId: this.p.productId, name: this.p.name, price: this.p.price, imagePath: this.p.imagePath, qty: this.qty, fromCart: false }]);
      this.$router.push('/order/checkout');
    },
    addCart() {
      if (this.needLogin()) return;
      post('/cart', { productId: this.p.productId, qty: this.qty }).then(() => {
        if (confirm('장바구니로 이동하시겠습니까?')) this.$router.push('/cart');
      }).catch(e => alert(e.message));
    }
  }
};
</script>

<style scoped>
.top {
  display: flex;
  gap: 30px;
  flex-wrap: wrap;
}
.img {
  width: 380px;
  max-width: 100%;
}
.info {
  flex: 1;
  min-width: 300px;
}
.opt {
  background: #f3f6fc;
  padding: 12px;
  border-radius: 8px;
  margin-top: 16px;
}
.desc {
  line-height: 1.7;
  overflow-x: auto;
}
.desc >>> img {
  max-width: 100%;
}
</style>