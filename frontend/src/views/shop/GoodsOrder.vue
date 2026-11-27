<template>
  <div class="wrap" style="max-width:900px">
    <h2 class="title">주문서</h2>
    <div class="card">
      <h3 style="margin-top:0">구매상품</h3>
      <div v-for="it in items" :key="it.productId" class="gap" style="padding:10px 0;border-bottom:1px solid #eee">
        <Thumb :src="it.imagePath" :text="it.name" small />
        <div style="flex:1"><b>{{ it.name }}</b><div class="muted">{{ it.qty }}개</div></div>
        <b>{{ won(it.price * it.qty) }}</b>
        <button class="btn sm" title="주문에서 제외" @click="removeItem(it)">X</button>
      </div>
      <div class="gap" style="justify-content:space-between;margin-top:10px"><span>배송비</span><span>{{ shipping ? won(shipping) : '₩0 (무료)' }}</span></div>
    </div>

    <div class="card">
      <h3 style="margin-top:0">배송지</h3>
      <label><input v-model="same" type="checkbox" @change="fillSame" /> 회원 정보와 동일</label>
      <div class="form-row"><label class="lb">받는사람</label><div class="ctl"><input v-model.trim="f.receiverName" type="text" maxlength="50" /></div></div>
      <div class="form-row"><label class="lb">주소</label><AddressFields :zip.sync="f.zip" :addr.sync="f.addr" :addrDetail.sync="f.addrDetail" /></div>
      <div class="form-row"><label class="lb">휴대전화</label>
        <div class="ctl"><input :value="f.receiverPhone" type="text" maxlength="13" placeholder="010-0000-0000" @input="f.receiverPhone = fmtPhone($event.target.value)" /></div></div>
      <div class="form-row"><label class="lb">이메일</label><div class="ctl"><input v-model.trim="f.receiverEmail" type="email" maxlength="100" placeholder="(선택)" /></div></div>
      <div class="form-row"><label class="lb">배송 요청사항</label>
        <div class="ctl">
          <select v-model="msgSel"><option value="">-- 메시지 선택 (선택사항) --</option>
            <option v-for="m in messages" :key="m" :value="m">{{ m }}</option><option value="__custom">직접입력</option></select>
          <input v-if="msgSel === '__custom'" v-model="msgCustom" type="text" maxlength="200" placeholder="배송 요청사항을 입력하세요" />
        </div></div>
    </div>

    <div class="card">
      <h3 style="margin-top:0">결제수단</h3>
      <div class="radios" style="padding-top:0">
        <label><input type="radio" checked /> 무통장입금</label>
        <label class="muted"><input type="radio" disabled /> 현장현금결제 (준비중)</label>
        <label class="muted"><input type="radio" disabled /> 신용카드 (준비중)</label>
      </div>
      <div class="form-row"><label class="lb">입금은행</label>
        <div class="ctl"><select v-model="f.depositBank"><option v-for="b in banks" :key="b" :value="b">{{ b }}</option></select></div></div>
      <div class="form-row"><label class="lb">입금자명</label><div class="ctl"><input v-model.trim="f.depositorName" type="text" maxlength="50" /></div></div>
    </div>

    <div class="card">
      <h3 style="margin-top:0">결제정보</h3>
      <div class="gap" style="justify-content:space-between"><span>구매상품</span><span>{{ won(total) }}</span></div>
      <div class="gap" style="justify-content:space-between;margin-top:6px"><span>배송비</span><span>{{ won(shipping) }}</span></div>
      <div class="gap" style="justify-content:space-between;margin-top:6px"><span>할인/부가결제</span><span>-₩0</span></div>
      <hr style="border:none;border-top:1px solid var(--line);margin:12px 0" />
      <div class="gap" style="justify-content:space-between"><b>최종 결제 금액</b><b style="font-size:22px;color:var(--blue)">{{ won(total + shipping) }}</b></div>
      <label style="display:block;margin:16px 0"><input v-model="agree" type="checkbox" /> 주문 내용을 확인하였으며 약관에 동의합니다.</label>
      <button class="btn primary block" :disabled="busy || !items.length" @click="pay">{{ won(total + shipping) }} 결제하기</button>
    </div>
  </div>
</template>

<script>
import Thumb from '../../components/Thumb.vue';
import AddressFields from '../../components/AddressFields.vue';
import { getCheckout, setCheckout, clearCheckout } from '../../store/checkout';
import { get, post, del } from '../../api';
import { won, fmtPhone, validPhone, validEmail } from '../../utils/format';
import { MESSAGES } from '../../utils/terms';

export default {
  name: 'GoodsOrder',
  components: { Thumb, AddressFields },
  data() {
    return {
      items: getCheckout(), banks: [], shipping: 0, me: null, same: false, agree: false, busy: false,
      msgSel: '', msgCustom: '', messages: MESSAGES,
      f: { receiverName: '', zip: '', addr: '', addrDetail: '', receiverPhone: '', receiverEmail: '', depositBank: '', depositorName: '' }
    };
  },
  computed: { total() { return this.items.reduce((s, i) => s + i.price * i.qty, 0); } },
  created() {
    if (!this.items.length) { alert('주문할 상품이 없습니다.'); this.$router.replace('/products'); return; }
    get('/config').then(c => { this.banks = c.bankAccounts; this.shipping = c.shippingFee; this.f.depositBank = c.bankAccounts[0] || ''; }).catch(e => alert(e.message));
    get('/members/me').then(m => { this.me = m; this.f.depositorName = m.name; }).catch(() => {});
  },
  methods: {
    won, fmtPhone,
    fillSame() {
      if (!this.same || !this.me) return;
      const m = this.me;
      Object.assign(this.f, { receiverName: m.name, zip: m.zip, addr: m.addr, addrDetail: m.addrDetail || '', receiverPhone: m.phone, receiverEmail: m.email || '' });   // 이메일 없이 가입한 회원은 빈칸
    },
    removeItem(it) {
      if (!confirm('이 상품을 주문에서 제외하시겠습니까?' + (it.fromCart ? '\n(장바구니에서도 삭제됩니다)' : ''))) return;
      const done = () => {
        this.items = this.items.filter(x => x.productId !== it.productId);
        setCheckout(this.items);
        if (!this.items.length) this.$router.back();
      };
      if (it.fromCart) del('/cart/' + it.productId).then(done).catch(e => alert(e.message)); else done();
    },
    pay() {
      const f = this.f;
      if (!f.receiverName) return alert('받는사람을 입력하세요.');
      if (!f.zip || !f.addr) return alert('주소를 입력하세요. (주소검색)');
      if (!f.addrDetail) return alert('상세주소를 입력하세요.');
      if (!validPhone(f.receiverPhone)) return alert('휴대전화 번호를 올바르게 입력하세요.');
      if (f.receiverEmail && !validEmail(f.receiverEmail)) return alert('이메일 형식이 올바르지 않습니다. (이메일은 선택 입력)');
      if (!f.depositBank) return alert('입금은행을 선택하세요.');
      if (!f.depositorName) return alert('입금자명을 입력하세요.');
      if (!this.agree) return alert('주문 내용 확인 및 약관 동의에 체크해주세요.');
      if (!confirm('결제하시겠습니까?')) return;
      const msg = this.msgSel === '__custom' ? this.msgCustom : this.msgSel;
      this.busy = true;
      post('/orders', Object.assign({}, f, {
        deliveryMsg: msg,
        fromCart: this.items.every(i => i.fromCart),
        items: this.items.map(i => ({ productId: i.productId, qty: i.qty }))
      })).then(o => { clearCheckout(); this.$router.replace('/order/done/' + o.orderNo); })
        .catch(e => alert(e.message)).then(() => { this.busy = false; });
    }
  }
};
</script>