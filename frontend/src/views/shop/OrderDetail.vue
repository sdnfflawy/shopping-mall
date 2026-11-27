<template>
  <div class="wrap" style="max-width:900px" v-if="o">
    <h2 class="title">주문상세조회</h2>
    <div class="card"><h3 style="margin-top:0">주문정보</h3>
      <div class="kv"><div class="k">주문번호</div><div>{{ o.orderNo }}</div><div class="k">주문일자</div><div>{{ o.orderDt }}</div>
        <div class="k">주문자</div><div>{{ o.buyerName }}</div>
        <div class="k">주문처리상태</div><div><b>{{ names[o.orderStatus] }}<span v-if="o.orderStatus === 'DELIVERED' && o.returnedCount > 0">(부분반품)</span></b>
          <span v-if="o.orderStatus === 'DELIVERED' && o.purchaseConfirmYn === 'Y'" class="badge green" style="margin-left:6px">구매확정 {{ day(o.confirmDt) }}</span></div></div>
      <!-- 반품 가능 기한 안내 -->
      <div v-if="o.orderStatus === 'DELIVERED' && o.purchaseConfirmYn !== 'Y' && o.returnDeadline" class="tip mt">
        반품 가능 기한 : <b>{{ o.returnDeadline.slice(0, 16) }}</b> 까지 (배송완료 후 {{ cfg.returnDays }}일)<br />
        기한이 지나면 <b>자동으로 구매확정</b>되며, 구매확정 후에는 반품할 수 없습니다.<br />
        상품을 골라서 반품할 수 있고, 기한 안에는 남은 상품을 따로 또 반품할 수 있습니다. (단순변심은 신청할 때마다 반품배송비 {{ won(cfg.returnShippingFee) }})
      </div>
      <div v-if="o.orderStatus === 'BEFORE_DEPOSIT'" class="tip mt">
        주문일로부터 {{ cfg.depositDays }}일 이내에 입금하지 않으면 주문이 자동으로 취소(입금전취소)됩니다.
      </div>
    </div>

    <div class="card"><h3 style="margin-top:0">결제정보</h3>
      <div class="kv"><div class="k">총 주문금액</div><div>{{ won(o.totalAmount) }}</div><div class="k">총 결제금액</div><div>{{ won(o.payAmount) }}</div>
        <div class="k">결제수단</div><div>무통장입금<br /><span class="muted">입금자 : {{ o.depositorName }}, 계좌번호 : {{ o.depositBank }}</span></div></div></div>

    <div class="card"><h3 style="margin-top:0">주문 상품 정보 (총 {{ o.items.length }}개 / {{ won(o.totalAmount) }})</h3>
      <div v-for="it in o.items" :key="it.itemId" class="gap" style="padding:10px 0;border-bottom:1px solid #eee">
        <Thumb :src="it.imagePath" :text="it.productName" small />
        <div style="flex:1"><b>{{ it.productName }}</b><div class="muted">{{ won(it.price) }} ({{ it.qty }}개)</div></div>
        <span>{{ itemStatusText(o, it) }}</span>
      </div>
    </div>

    <!-- 취소/반품 신청 정보 (신청할 때마다 1건. 신청 시점에 고정된 환불계좌·금액이라 이후 내정보를 바꿔도 변하지 않음) -->
    <div class="card" v-for="(c, n) in claims" :key="c.claimId">
      <h3 style="margin-top:0">{{ claimTypes[c.claimType] }} 신청 정보<span v-if="returnCount > 1 && c.claimType === 'RETURN'"> ({{ n + 1 }}차)</span></h3>
      <div class="kv">
        <div class="k">신청일시</div><div>{{ c.reqDt }}</div>
        <template v-if="c.claimType === 'RETURN'">
          <div class="k">반품상품</div><div>{{ c.items.map(i => i.productName + ' ' + i.qty + '개').join(', ') || '주문 전체' }}</div>
          <div class="k">반품사유</div><div>{{ reasons[c.reasonType] }}</div>
          <template v-if="c.content"><div class="k">내용</div><div class="pre">{{ c.content }}</div></template>
          <template v-if="c.images && c.images.length"><div class="k">첨부사진</div>
            <div class="claim-imgs"><a v-for="img in c.images" :key="img" :href="img" target="_blank" rel="noopener"><img :src="img" alt="첨부 사진" /></a></div></template>
          <template v-if="c.returnFee"><div class="k">반품배송비</div>
            <div>{{ won(c.returnFee) }} (무통장입금 / 입금자 : {{ c.feeDepositorName }}, 계좌 : {{ c.feeDepositBank }})</div></template>
        </template>
        <div class="k">환불 예정 금액</div><div><b>{{ won(c.refundAmount) }}</b></div>
        <div class="k">환불계좌</div><div>{{ refundText(c.refundBank, c.refundAccount, c.refundHolder) }}</div>
        <div class="k">처리상태</div>
        <div>
          <span v-if="c.rejectDt" class="badge red">반품불가</span>
          <span v-else-if="c.doneDt" class="badge green">{{ c.claimType === 'RETURN' ? '반품완료' : '환불완료' }} ({{ c.doneDt }})</span>
          <span v-else class="badge orange">처리중 (관리자가 확인 후 환불계좌로 환불합니다)</span>
        </div>
      </div>
      <div v-if="c.rejectDt" class="reject mt">
        <b>반품불가 사유</b> <span class="muted">({{ c.rejectDt }})</span>
        <div class="pre" style="margin-top:6px">{{ c.rejectReason }}</div>
      </div>
    </div>

    <div class="card"><h3 style="margin-top:0">최종 결제 정보</h3>
      <div class="kv"><div class="k">총 결제금액</div><div>{{ won(o.payAmount) }}</div><div class="k">상품구매금액</div><div>{{ won(o.totalAmount) }}</div>
        <div class="k">배송비</div><div>{{ won(o.shippingFee) }}</div><div class="k">결제예정금액</div><div><b>{{ won(o.payAmount) }}</b></div></div></div>
    <div class="card"><h3 style="margin-top:0">배송지정보</h3>
      <div class="kv"><div class="k">받으시는분</div><div>{{ o.receiverName }}</div><div class="k">우편번호</div><div>{{ o.zip }}</div>
        <div class="k">주소</div><div>{{ o.addr }} {{ o.addrDetail }}</div><div class="k">휴대전화</div><div>{{ o.receiverPhone }}</div>
        <div class="k">배송메세지</div><div>{{ o.deliveryMsg || '-' }}</div></div></div>

    <div class="gap" style="justify-content:center">
      <router-link to="/orders" class="btn">목록</router-link>
      <button v-if="canCancel" class="btn danger" @click="cancel">주문 취소</button>
      <template v-if="o.returnable">
        <button class="btn primary" @click="confirmPurchase">구매확정</button>
        <button class="btn danger" @click="openReturn">반품</button>
      </template>
    </div>

    <ReturnRequestModal v-if="showReturn" :order="o" :me="me" :fee="cfg.returnShippingFee"
                        @close="showReturn = false" @done="afterReturn" @error="afterReturn" @change-mind="toReturnPay" />
  </div>
</template>

<script>
import Thumb from '../../components/Thumb.vue';
import ReturnRequestModal from '../../components/ReturnRequestModal.vue';
import { get, post } from '../../api';
import { ORDER_STATUS, RETURN_REASONS, CLAIM_TYPE, won, day, itemStatusText, refundText, hasRefundAccount } from '../../utils/format';

export default {
  name: 'OrderDetail',
  components: { Thumb, ReturnRequestModal },
  data() {
    return { o: null, me: null, showReturn: false, names: ORDER_STATUS, reasons: RETURN_REASONS, claimTypes: CLAIM_TYPE,
      cfg: { returnDays: 7, depositDays: 7, returnShippingFee: 0 } };
  },
  computed: {
    claims() { return (this.o && this.o.claims) || []; },
    returnCount() { return this.claims.filter(c => c.claimType === 'RETURN').length; },
    canCancel() { return this.o && (this.o.orderStatus === 'BEFORE_DEPOSIT' || this.o.orderStatus === 'PREPARING'); }
  },
  created() {
    this.load();
    get('/config', null, { silent: true }).then(c => { this.cfg = c; }).catch(() => {});
  },
  methods: {
    won, day, itemStatusText, refundText,
    load() { return get('/orders/' + this.$route.params.orderNo).then(d => { this.o = d; }).catch(e => { alert(e.message); this.$router.push('/orders'); }); },
    /** 회원정보의 환불계좌 확인. 없으면 안내 후 내정보수정으로 보냄 */
    checkRefund() {
      return get('/members/me').then(m => {
        this.me = m;
        if (hasRefundAccount(m)) return true;
        alert('환불계좌 정보가 없습니다.\n취소/반품을 신청하려면 환불계좌(은행, 계좌번호, 예금주)를 먼저 입력해야 합니다.\n환불계좌는 [내정보수정] 페이지에서 입력할 수 있습니다.');
        if (confirm('지금 내정보수정 페이지로 이동하시겠습니까?')) {
          this.$router.push({ path: '/me/edit', query: { redirect: '/orders/' + this.o.orderNo } });
        }
        return false;
      });
    },
    cancel() {
      const o = this.o;
      if (o.orderStatus === 'BEFORE_DEPOSIT') {                 // 입금전: 조건 없이 바로 취소
        if (!confirm('주문을 취소하시겠습니까?')) return;
        this.doCancel();
        return;
      }
      this.checkRefund().then(ok => {                           // 배송준비중: 환불계좌 필요 → 취소처리중
        if (!ok) return;
        const m = this.me;
        if (!confirm('이미 입금하신 주문입니다. 취소를 신청하시겠습니까?\n\n환불 예정 금액 : ' + won(o.payAmount)
          + '\n환불계좌 : ' + refundText(m.refundBank, m.refundAccount, m.refundHolder)
          + '\n\n관리자가 위 계좌로 환불한 뒤 주문취소로 바뀝니다.')) return;
        this.doCancel();
      }).catch(e => alert(e.message));
    },
    doCancel() {
      // 그 사이 관리자가 송장을 입력했다면 서버가 "배송이 시작된 상품은 취소할 수 없습니다" 로 막고, 화면을 새로 불러옴
      post('/orders/' + this.o.orderNo + '/cancel').then(() => this.load())
        .catch(e => { alert(e.message); this.load(); });
    },
    openReturn() {
      this.checkRefund().then(ok => { if (ok) this.showReturn = true; }).catch(e => alert(e.message));
    },
    afterReturn() { this.showReturn = false; this.load(); },
    toReturnPay(itemIds) {     // 단순변심: 고른 상품 id 를 주소에 담아 반품배송비 결제 페이지로
      this.showReturn = false;
      this.$router.push({ path: '/orders/' + this.o.orderNo + '/return', query: { items: itemIds.join(',') } });
    },
    confirmPurchase() {
      if (!confirm('구매확정 하시겠습니까?\n구매확정 후에는 반품할 수 없습니다.')) return;
      post('/orders/' + this.o.orderNo + '/confirm').then(() => { alert('구매확정되었습니다.'); this.load(); })
        .catch(e => { alert(e.message); this.load(); });
    }
  }
};
</script>

<style scoped>
.reject {
  background: #fff3f3;
  border: 1px solid #f3c4c4;
  border-radius: 8px;
  padding: 12px 14px;
  color: #8a2020;
}
</style>
