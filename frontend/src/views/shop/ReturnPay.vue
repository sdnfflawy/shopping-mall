<template>
  <div class="wrap" style="max-width:960px" v-if="o">
    <h2 class="title">반품 배송비 결제</h2>
    <div class="cols">
      <div>
        <div class="card"><h3 style="margin-top:0">반품상품</h3>
          <div v-for="it in items" :key="it.itemId" class="gap" style="padding:10px 0;border-bottom:1px solid #eee">
            <Thumb :src="it.imagePath" :text="it.productName" small />
            <div style="flex:1"><b>{{ it.productName }}</b><div class="muted">{{ it.qty }}개</div><b>{{ won(it.price * it.qty) }}</b></div>
          </div>
          <div class="gap fee-row"><span>반품 배송비</span><b>{{ won(fee) }}</b></div>
        </div>

        <div class="card"><h3 style="margin-top:0">결제수단</h3>
          <div class="pay-box">
            <label><input type="radio" checked /> <b>무통장입금</b></label>
            <div class="form-row"><label class="lb">입금은행</label>
              <div class="ctl"><select v-model="f.feeDepositBank"><option v-for="b in banks" :key="b" :value="b">{{ b }}</option></select></div></div>
            <div class="form-row"><label class="lb">입금자명</label>
              <div class="ctl"><input v-model.trim="f.feeDepositorName" type="text" maxlength="50" /></div></div>
          </div>
          <div class="radios">
            <label class="muted"><input type="radio" disabled /> 현장현금결제 (COD) (준비중)</label>
            <label class="muted"><input type="radio" disabled /> 신용카드 (준비중)</label>
          </div>
        </div>
      </div>

      <div>
        <div class="card"><h3 style="margin-top:0">결제정보</h3>
          <div class="gap line"><span>반품상품</span><span>{{ won(refund) }}</span></div>
          <div class="gap line"><span>반품배송비</span><span>{{ won(fee) }}</span></div>
          <div class="gap line"><span>환불 예정 금액</span><span class="err" style="font-size:14px">{{ won(refund) }}</span></div>
          <hr style="border:none;border-top:1px solid var(--line);margin:12px 0" />
          <div class="gap line"><b>최종 결제 금액</b><b style="font-size:20px;color:var(--blue)">{{ won(fee) }}</b></div>
          <div class="info-box mt">환불계좌 : {{ refundText(me.refundBank, me.refundAccount, me.refundHolder) }}<br />
            <span class="muted">반품 상품 수거·확인 후 위 계좌로 환불됩니다. 신청 후에는 취소할 수 없습니다.</span></div>
          <button class="btn primary block mt" :disabled="busy" @click="pay">{{ won(fee) }} 결제하기</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import Thumb from '../../components/Thumb.vue';
import { get, post } from '../../api';
import { won, refundText, hasRefundAccount } from '../../utils/format';

// 반품 팝업에서 '단순변심' 선택 후 [신청] → 이 페이지 ( /orders/주문번호/return?items=상품id,상품id )
// 반품배송비(신청 1건당 5,000원)를 결제하면 바로 반품처리중이 되고 주문조회(취소/반품 내역)로 이동.
export default {
  name: 'ReturnPay',
  components: { Thumb },
  data() { return { o: null, me: {}, banks: [], fee: 0, busy: false, itemIds: [], f: { feeDepositBank: '', feeDepositorName: '' } }; },
  computed: {
    items() { return this.o ? this.o.items.filter(it => this.itemIds.indexOf(it.itemId) >= 0) : []; },
    refund() { return this.items.reduce((s, it) => s + it.price * it.qty, 0); }
  },
  created() {
    const no = this.$route.params.orderNo;
    Promise.all([get('/orders/' + no), get('/config'), get('/members/me')]).then(([o, c, m]) => {
      if (!o.returnable) { alert('반품을 신청할 수 없는 주문입니다.'); this.$router.replace('/orders/' + no); return; }
      // 주소의 items 중 아직 반품 안 한(정상) 상품만
      const ids = String(this.$route.query.items || '').split(',').map(Number);
      this.itemIds = o.items.filter(it => it.itemStatus === 'NORMAL' && ids.indexOf(it.itemId) >= 0).map(it => it.itemId);
      if (!this.itemIds.length) { alert('반품할 상품을 다시 선택해주세요.'); this.$router.replace('/orders/' + no); return; }
      if (!hasRefundAccount(m)) { alert('환불계좌 정보가 없습니다. 내정보수정에서 환불계좌를 먼저 입력해주세요.'); this.$router.replace('/orders/' + no); return; }
      this.me = m; this.banks = c.bankAccounts; this.fee = c.returnShippingFee;
      this.f.feeDepositBank = c.bankAccounts[0] || ''; this.f.feeDepositorName = m.name;
      this.o = o;
    }).catch(e => { alert(e.message); this.$router.replace('/orders'); });
  },
  methods: {
    won, refundText,
    pay() {
      if (!this.f.feeDepositBank) return alert('입금은행을 선택하세요.');
      if (!this.f.feeDepositorName) return alert('입금자명을 입력하세요.');
      this.busy = true;
      // 기획: 결제하기를 누르면 특별한 안내 없이 반품처리중으로 바뀌고 주문조회 페이지(취소/반품 내역)로 이동
      post('/orders/' + this.o.orderNo + '/return', Object.assign({ reasonType: 'CHANGE_MIND', itemIds: this.itemIds }, this.f))
        .then(() => this.$router.replace({ path: '/orders', query: { tab: 'cancel' } }))
        .catch(e => alert(e.message)).then(() => { this.busy = false; });
    }
  }
};
</script>

<style scoped>
.cols {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 18px;
  align-items: start;
}
.fee-row {
  justify-content: space-between;
  background: #f3f6fc;
  padding: 10px 12px;
  margin-top: 10px;
  border-radius: 6px;
}
.line {
  justify-content: space-between;
  margin-top: 6px;
}
.pay-box {
  border: 1px solid #9cc0ff;
  border-radius: 10px;
  padding: 12px 14px;
  margin-bottom: 10px;
}
@media (max-width: 800px) { .cols { grid-template-columns: 1fr; } }
</style>
