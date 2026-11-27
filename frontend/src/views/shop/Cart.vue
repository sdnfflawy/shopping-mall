<template>
  <div class="wrap">
    <h2 class="title">장바구니 상품</h2>
    <div class="gap" style="margin-bottom:12px">
      <label><input type="checkbox" :checked="allChecked" @change="toggleAll($event.target.checked)" /> 전체선택</label>
      <span class="spacer"></span>
      <button class="btn" :disabled="!sel.length" @click="order(false)">선택상품주문</button>
      <button class="btn primary" :disabled="!buyable.length" @click="order(true)">전체상품주문</button>
    </div>
    <div v-for="it in items" :key="it.productId" class="card gap" style="padding:14px 18px;margin-bottom:10px">
      <input v-if="it.status === 'ON'" v-model="sel" type="checkbox" :value="it.productId" />
      <span v-else class="badge gray">품절</span>
      <router-link :to="'/products/' + it.productId"><Thumb :src="it.imagePath" :text="it.name" small /></router-link>
      <div style="flex:1;min-width:140px">
        <b>{{ it.name }}</b>
        <div class="muted">{{ won(it.price) }} &nbsp; 배송 : [{{ shipping ? won(shipping) : '무료' }}] / 택배</div>
      </div>
      <button class="btn sm" @click="chg(it, -1)">-</button><b style="width:28px;text-align:center">{{ it.qty }}</b><button class="btn sm" @click="chg(it, 1)">+</button>
      <b style="width:100px;text-align:right">{{ won(it.price * it.qty) }}</b>
      <button class="btn sm danger" @click="remove(it)">삭제</button>
    </div>
    <div v-if="!items.length" class="card center muted">장바구니가 비어 있습니다. <router-link to="/products" class="link">쇼핑하러 가기</router-link></div>
    <div class="card" v-if="items.length" style="max-width:420px;margin-left:auto">
      <div class="gap" style="justify-content:space-between"><span>총 상품금액</span><b>{{ won(total) }}</b></div>
      <div class="gap" style="justify-content:space-between;margin-top:8px"><span>총 배송비</span><b>{{ won(ship) }}</b></div>
      <hr style="border:none;border-top:1px solid var(--line);margin:12px 0" />
      <div class="gap" style="justify-content:space-between"><span>결제예정금액</span><b style="font-size:20px;color:var(--blue)">{{ won(total + ship) }}</b></div>
    </div>
  </div>
</template>

<script>
import Thumb from '../../components/Thumb.vue';
import { setCheckout } from '../../store/checkout';
import { get, put, del } from '../../api';
import { won } from '../../utils/format';

export default {
  name: 'Cart',
  components: { Thumb },
  data() { return { items: [], sel: [], shipping: 0 }; },
  computed: {
    buyable() { return this.items.filter(i => i.status === 'ON'); },
    allChecked() { return this.buyable.length > 0 && this.sel.length === this.buyable.length; },
    chosen() { return this.items.filter(i => this.sel.indexOf(i.productId) >= 0); },
    total() { return this.chosen.reduce((s, i) => s + i.price * i.qty, 0); },
    ship() { return this.chosen.length ? this.shipping : 0; }
  },
  created() {
    get('/config', null, { silent: true }).then(c => { this.shipping = c.shippingFee; }).catch(() => {});
    this.load(true);
  },
  methods: {
    won,
    load(selectAll) {
      get('/cart').then(d => {
        this.items = d;
        const ok = d.filter(i => i.status === 'ON').map(i => i.productId);
        this.sel = selectAll ? ok : this.sel.filter(x => ok.indexOf(x) >= 0);
      }).catch(e => alert(e.message));
    },
    toggleAll(on) { this.sel = on ? this.buyable.map(i => i.productId) : []; },
    chg(it, d) {
      const q = it.qty + d;
      if (q < 1 || q > 99) return;
      put('/cart/' + it.productId, { qty: q }, { silent: true }).then(() => { it.qty = q; }).catch(e => alert(e.message));
    },
    remove(it) {
      if (!confirm('장바구니에서 삭제하시겠습니까?')) return;
      del('/cart/' + it.productId).then(() => this.load(false)).catch(e => alert(e.message));
    },
    order(all) {
      const list = all ? this.buyable : this.chosen;
      if (!list.length) return alert('주문할 상품을 선택하세요.');
      setCheckout(list.map(i => ({ productId: i.productId, name: i.name, price: i.price, imagePath: i.imagePath, qty: i.qty, fromCart: true })));
      this.$router.push('/order/checkout');
    }
  }
};
</script>