<template>
  <div>
    <h2 class="title">전체 주문 조회</h2>
    <div class="search">
      <div class="sbox">
        <div class="sk">기간</div><div class="sv"><input v-model="q.from" type="date" /> ~ <input v-model="q.to" type="date" /></div>
        <div class="sk">검색어</div>
        <div class="sv"><select v-model="q.qtype"><option value="orderNo">주문번호</option><option value="buyer">주문자</option><option value="product">상품명</option></select>
          <input v-model.trim="q.q" type="text" style="flex:1" @keyup.enter="load(1)" /></div>
        <div class="sk">주문처리상태</div>
        <div class="sv"><select v-model="q.status"><option value="">선택 (전체)</option><option v-for="(n, k) in names" :key="k" :value="k">{{ n }}</option></select></div>
      </div>
      <button class="btn primary sbtn" @click="load(1)">검색</button>
      <button class="btn sbtn" @click="reset">초기화</button>
    </div>
    <div class="gap excel-bar">
      <span class="spacer"></span>
      <button class="btn sm" @click="excel(false)">검색결과 엑셀 다운로드</button>
      <button class="btn sm" @click="excel(true)">전체 엑셀 다운로드</button>
    </div>
    <table class="tbl">
      <thead><tr><th>주문일</th><th>주문번호</th><th>주문자</th><th>상품명</th><th>총 구매금액</th><th>결제수단</th><th>주문처리상태</th></tr></thead>
      <tbody>
        <tr v-for="o in page.list" :key="o.orderNo">
          <td>{{ o.orderDt }}</td>
          <td><a class="link" @click="open(o.orderNo)">{{ o.orderNo }}</a></td>
          <td>{{ o.buyerName }}</td><td class="left">{{ o.productSummary }}</td><td>KRW {{ num(o.payAmount) }}</td><td>무통장입금</td>
          <td><span class="badge" :class="badge(o.orderStatus)">{{ names[o.orderStatus] }}</span>
            <span v-if="o.orderStatus === 'DELIVERED' && o.returnedCount > 0" class="muted" style="font-size:12px"> (부분반품)</span>
            <span v-if="o.orderStatus === 'DELIVERED' && o.purchaseConfirmYn === 'Y'" class="muted" style="font-size:12px"> · 구매확정</span></td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="7" class="empty">조회된 주문이 없습니다.</td></tr>
      </tbody>
    </table>
    <div class="paging-row">
      <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
      <select v-model.number="size" class="size-select" @change="load(1)">
        <option v-for="n in sizes" :key="n" :value="n">{{ n }}개씩 보기</option>
      </select>
    </div>

    <!-- 주문상세정보 팝업 (하단 버튼 없음. 각 처리는 표 안의 버튼으로 바로 저장) -->
    <Modal v-if="o" title="주문상세정보" width="720px" @close="o = null">
      <div class="kv">
        <div class="k">주문번호</div><div>{{ o.orderNo }}</div>
        <div class="k">주문일시</div><div>{{ o.orderDt }}</div>
        <div class="k">주문자</div><div>{{ o.buyerName }} ({{ o.memberId }})</div>
        <div class="k">상품명</div>
        <div><div v-for="it in o.items" :key="it.itemId">{{ it.productName }} ×{{ it.qty }} <span class="muted">({{ num(it.price * it.qty) }}원)</span>
          <span v-if="it.itemStatus !== 'NORMAL'" class="badge" :class="it.itemStatus === 'RETURNED' ? 'gray' : 'red'">{{ itemNames[it.itemStatus] }}</span></div></div>
        <div class="k">총 구매금액</div><div>{{ num(o.payAmount) }}원 (상품 {{ num(o.totalAmount) }} + 배송비 {{ num(o.shippingFee) }})</div>

        <div class="k">주문처리상태</div>
        <div>
          <div class="gap" style="gap:6px">
            <span class="badge" :class="badge(o.orderStatus)" style="font-size:13px">{{ names[o.orderStatus] }}</span>
            <template v-if="nextList.length">
              <select v-model="edit.next" style="width:auto"><option value="">변경할 상태 선택</option>
                <option v-for="k in nextList" :key="k" :value="k">{{ names[k] }}</option></select>
              <button class="btn sm primary" @click="act(edit.next)">변경</button>
            </template>
          </div>
          <div class="gap" style="gap:6px;margin-top:8px">
            <button v-if="o.orderStatus === 'BEFORE_DEPOSIT'" class="btn sm" @click="act('PREPARING')">입금확인</button>
            <button v-if="o.orderStatus === 'BEFORE_DEPOSIT'" class="btn sm danger" @click="act('UNPAID_CANCELED')">입금전취소</button>
            <button v-if="o.orderStatus === 'PREPARING'" class="btn sm" @click="act('BEFORE_DEPOSIT')">입금확인 취소</button>
            <button v-if="o.orderStatus === 'PREPARING' || o.orderStatus === 'CANCEL_REQUESTED'" class="btn sm danger" @click="act('CANCELED')">주문취소(환불완료)</button>
            <button v-if="o.orderStatus === 'SHIPPING'" class="btn sm" @click="act('DELIVERED')">배송완료</button>
            <button v-if="o.orderStatus === 'RETURNING'" class="btn sm primary" @click="act('RETURNED')">반품완료</button>
            <span v-if="!nextList.length && o.orderStatus !== 'DELIVERED'" class="muted" style="font-size:12px">처리가 끝난 주문입니다.</span>
            <span v-if="o.orderStatus === 'DELIVERED'" class="muted" style="font-size:12px">
              {{ o.purchaseConfirmYn === 'Y' ? '구매확정 (' + o.confirmDt + ')' : '반품 가능 기한 : ' + (o.returnDeadline || '-') + ' (지나면 자동 구매확정)' }}</span>
          </div>
        </div>

        <div class="k">택배사 / 송장번호</div>
        <div class="gap" style="gap:6px">
          <input v-model.trim="edit.courier" type="text" placeholder="예: 롯데택배" maxlength="50" style="width:140px" :disabled="!canTrack" />
          <input v-model.trim="edit.trackingNo" type="text" placeholder="송장번호" maxlength="50" style="width:180px" :disabled="!canTrack" />
          <button v-if="o.orderStatus === 'PREPARING'" class="btn sm primary" @click="act('SHIPPING')">배송처리(배송중)</button>
          <button v-if="o.orderStatus === 'SHIPPING'" class="btn sm" @click="saveTracking">송장 수정</button>
        </div>

        <div class="k">처리일시</div>
        <div style="font-size:13px">입금확인 {{ o.paidDt || '-' }} · 배송시작 {{ o.shippedDt || '-' }} · 배송완료 {{ o.deliveredDt || '-' }}</div>
        <div class="k">결제(입금)자</div><div>{{ o.depositorName }}</div>
        <div class="k">결제수단</div><div>무통장입금</div>
        <div class="k">결제은행정보</div><div>{{ o.depositBank }}</div>
        <div class="k">수령자명</div><div>{{ o.receiverName }}</div>
        <div class="k">전화</div><div>{{ o.receiverPhone }}</div>
        <div class="k">배송지 주소</div><div>({{ o.zip }}) {{ o.addr }} {{ o.addrDetail }}</div>
        <div class="k">배송 요청사항</div><div>{{ o.deliveryMsg || '-' }}</div>
        <template v-if="!claims.length && o.orderStatus === 'PREPARING'">
          <div class="k">고객 환불계좌(현재)</div>
          <div>{{ refundText(o.memberRefundBank, o.memberRefundAccount, o.memberRefundHolder) }}
            <div class="muted" style="font-size:12px">품절 등으로 관리자가 취소할 때 참고하세요.</div></div>
        </template>
      </div>

      <!-- 취소/반품 신청 정보 (부분반품이면 여러 건) -->
      <template v-for="(c, n) in claims">
        <h4 class="sec" :key="'h' + c.claimId">{{ claimTypes[c.claimType] }} 신청 정보<span v-if="claims.length > 1"> ({{ n + 1 }}차)</span></h4>
        <div class="kv" :key="'k' + c.claimId">
          <div class="k">신청일시</div><div>{{ c.reqDt }}</div>
          <template v-if="c.claimType === 'RETURN'">
            <div class="k">반품상품</div><div><b>{{ c.items.map(i => i.productName + ' ×' + i.qty).join(', ') || '주문 전체' }}</b></div>
            <div class="k">반품사유</div><div><b>{{ reasons[c.reasonType] }}</b></div>
            <template v-if="c.content"><div class="k">반품 내용</div><div class="pre">{{ c.content }}</div></template>
            <template v-if="c.images && c.images.length"><div class="k">고객 첨부사진</div>
              <div class="claim-imgs"><a v-for="img in c.images" :key="img" :href="img" target="_blank" rel="noopener" title="크게 보기"><img :src="img" alt="첨부 사진" /></a></div></template>
            <template v-if="c.returnFee"><div class="k">반품배송비</div>
              <div>{{ num(c.returnFee) }}원 · 무통장입금<br /><span class="muted">입금자 : {{ c.feeDepositorName }} / 입금계좌 : {{ c.feeDepositBank }}</span></div></template>
          </template>
          <div class="k">환불 예정 금액</div><div><b>{{ num(c.refundAmount) }}원</b></div>
          <div class="k">환불계좌(신청 시점)</div><div><b>{{ refundText(c.refundBank, c.refundAccount, c.refundHolder) }}</b></div>
          <div class="k">처리결과</div>
          <div>
            <span v-if="c.rejectDt" class="badge red">반품불가 ({{ c.rejectDt }})</span>
            <span v-else-if="c.doneDt" class="badge green">처리완료 ({{ c.doneDt }})</span>
            <span v-else class="badge orange">처리 대기</span>
            <div v-if="c.rejectReason" class="pre" style="margin-top:6px">사유 : {{ c.rejectReason }}</div>
          </div>
        </div>
        <div v-if="c === pending && o.orderStatus === 'RETURNING'" :key="'r' + c.claimId" class="reject-box">
          <div class="muted" style="font-size:12px;margin-bottom:6px">
            [반품완료] : {{ c.returnFee ? '반품배송비 입금, ' : '' }}상품 수거를 확인하고 위 환불계좌로 {{ num(c.refundAmount) }}원 환불한 뒤 누르세요.
            주문의 모든 상품이 반품되면 '반품완료', 남은 상품이 있으면 '배송완료(부분반품)'가 됩니다.<br />
            [반품불가] : 정상 제품 등으로 반품을 받을 수 없을 때. 이 신청의 상품은 '배송완료'로 돌아가고(다시 반품 불가), 사유는 고객 주문상세에 표시됩니다.
          </div>
          <div class="gap" style="gap:6px">
            <input v-model.trim="edit.rejectReason" type="text" maxlength="500" placeholder="반품불가 사유 (고객에게 보입니다)" style="flex:1" />
            <button class="btn sm danger" @click="reject">반품불가</button>
          </div>
        </div>
      </template>
    </Modal>
  </div>
</template>

<script>
import Modal from '../../components/Modal.vue';
import Paging from '../../components/Paging.vue';
import { get, post } from '../../api';
import { downloadExcel } from '../../utils/excel';
import { ORDER_STATUS, ADMIN_NEXT, RETURN_REASONS, CLAIM_TYPE, ITEM_STATUS, num, monthRange, refundText } from '../../utils/format';

const BADGE = { BEFORE_DEPOSIT: 'orange', PREPARING: 'blue', SHIPPING: 'blue', DELIVERED: 'green',
  UNPAID_CANCELED: 'gray', CANCEL_REQUESTED: 'red', CANCELED: 'gray', RETURNING: 'red', RETURNED: 'gray' };

export default {
  name: 'AdminOrders',
  components: { Modal, Paging },
  data() {
    const r = monthRange();
    return { q: { from: r[0], to: r[1], status: this.$route.query.status || '', qtype: 'orderNo', q: '' },
      size: 10, sizes: [10, 20, 30, 50], page: { list: [], page: 1, size: 10, total: 0 }, names: ORDER_STATUS, reasons: RETURN_REASONS, claimTypes: CLAIM_TYPE, itemNames: ITEM_STATUS,
      o: null, edit: {}, lastQ: {} };
  },
  computed: {
    claims() { return (this.o && this.o.claims) || []; },
    // 처리 대기 중인 신청서 (완료/반품불가 아닌 것). 반품완료·반품불가 버튼은 이 신청서에 적용
    pending() { return this.claims.filter(c => !c.doneDt && !c.rejectDt)[0] || null; },
    nextList() { return (this.o && ADMIN_NEXT[this.o.orderStatus]) || []; },
    canTrack() { return this.o && (this.o.orderStatus === 'PREPARING' || this.o.orderStatus === 'SHIPPING'); }
  },
  created() {
    if (this.q.status) { this.q.from = ''; this.q.to = ''; }   // 홈에서 상태 링크로 들어오면 기간 제한 없이 조회
    this.load(1);
  },
  methods: {
    num, refundText,
    badge(s) { return BADGE[s] || ''; },
    load(p) {
      this.lastQ = Object.assign({}, this.q);   // 엑셀 '검색결과'는 마지막으로 검색한 조건 기준
      get('/admin/orders', Object.assign({ page: p, size: this.size }, this.q)).then(d => { this.page = d; }).catch(e => alert(e.message));
    },
    /** 엑셀 다운로드. all=true 면 검색 조건 없이 전체 주문 */
    excel(all) {
      get('/admin/excel/orders', all ? {} : this.lastQ).then(list => {
        if (!list.length) return alert('다운로드할 주문이 없습니다.');
        downloadExcel(all ? '전체주문목록' : '주문목록', [
          { title: '주문일', width: 20, value: o => o.orderDt },
          { title: '주문번호', width: 18, value: o => o.orderNo },
          { title: '주문자', width: 12, value: o => o.buyerName },
          { title: '상품명', width: 40, value: o => o.productSummary },
          { title: '총 구매금액', width: 14, number: true, value: o => o.payAmount },
          { title: '결제수단', width: 12, value: () => '무통장입금' },
          { title: '주문처리상태', width: 22, value: o => this.statusText(o) }
        ], list);
      }).catch(e => alert(e.message));
    },
    /** 화면의 주문처리상태 칸과 같은 글자 (예: 배송완료 (부분반품) · 구매확정) */
    statusText(o) {
      let s = this.names[o.orderStatus] || o.orderStatus;
      if (o.orderStatus === 'DELIVERED' && o.returnedCount > 0) s += ' (부분반품)';
      if (o.orderStatus === 'DELIVERED' && o.purchaseConfirmYn === 'Y') s += ' · 구매확정';
      return s;
    },
    reset() { const r = monthRange(); this.q = { from: r[0], to: r[1], status: '', qtype: 'orderNo', q: '' }; this.load(1); },
    show(o) { this.o = o; this.edit = { next: '', courier: o.courier || '', trackingNo: o.trackingNo || '', rejectReason: '' }; },
    open(no) { return get('/admin/orders/' + no).then(this.show).catch(e => alert(e.message)); },
    /** 처리 후(성공/실패 모두) 팝업과 목록을 최신 상태로 */
    after(p) {
      return p.then(o => { this.show(o); this.load(this.page.page); })
        .catch(e => { alert(e.message); this.open(this.o.orderNo); this.load(this.page.page); });
    },
    confirmText(to) {
      const o = this.o;
      switch (to) {
        case 'PREPARING': return '입금을 확인하셨습니까?\n배송준비중으로 변경합니다.';
        case 'UNPAID_CANCELED': return '입금전취소 처리하시겠습니까?';
        case 'BEFORE_DEPOSIT': return '입금확인을 취소하고 입금전으로 되돌리시겠습니까?';
        case 'SHIPPING': return this.edit.courier + ' / ' + this.edit.trackingNo + '\n배송중으로 변경하시겠습니까?';
        case 'DELIVERED': return '배송완료로 변경하시겠습니까?\n지금부터 7일 동안 고객이 반품을 신청할 수 있고, 이후 자동 구매확정됩니다.';
        case 'CANCELED': return '고객 환불계좌로 ' + num(o.payAmount) + '원 환불을 완료하셨습니까?\n주문취소로 변경합니다.';
        case 'RETURNED': return (this.pending && this.pending.returnFee ? '반품배송비 입금과 ' : '') + '반품 상품 수거를 확인하고, 고객 환불계좌로 '
          + num(this.pending ? this.pending.refundAmount : o.payAmount) + '원 환불을 완료하셨습니까?\n이번 반품신청을 반품완료 처리합니다.';
        default: return this.names[to] + '(으)로 변경하시겠습니까?';
      }
    },
    act(to) {
      if (!to) return alert('변경할 상태를 선택하세요.');
      if (to === 'SHIPPING' && (!this.edit.courier || !this.edit.trackingNo)) return alert('배송중으로 바꾸려면 택배사와 송장번호를 입력해야 합니다.');
      if (!confirm(this.confirmText(to))) return;
      // expected: 지금 화면에 보이는 상태. 그 사이 고객이 취소/반품했다면 서버가 막고 메시지를 보냄
      this.after(post('/admin/orders/' + this.o.orderNo + '/status',
        { status: to, expected: this.o.orderStatus, courier: this.edit.courier, trackingNo: this.edit.trackingNo }));
    },
    saveTracking() {
      if (!this.edit.courier || !this.edit.trackingNo) return alert('택배사와 송장번호를 입력하세요.');
      this.after(post('/admin/orders/' + this.o.orderNo + '/tracking', { courier: this.edit.courier, trackingNo: this.edit.trackingNo }));
    },
    reject() {
      if (!this.edit.rejectReason) return alert('반품불가 사유를 입력해야 합니다.');
      if (!confirm('반품불가 처리하시겠습니까?\n주문이 배송완료로 돌아가며, 이번 신청의 상품은 다시 반품신청할 수 없습니다.')) return;
      this.after(post('/admin/orders/' + this.o.orderNo + '/return-reject', { reason: this.edit.rejectReason, expected: this.o.orderStatus }));
    }
  }
};
</script>

<style scoped>
/* 페이지 번호 오른편에 'N개씩 보기' 드롭다운 */
.paging-row { display: flex; justify-content: center; align-items: center; gap: 12px; margin-top: 20px; }
.paging-row .paging { margin: 0; }
.size-select { width: auto; }
.search {
  display: flex;
  gap: 12px;
  align-items: stretch;
  background: #fff;
  padding: 14px 16px;
  border-radius: 10px;
  margin-bottom: 14px;
}
.sbox {
  flex: 1;
  display: grid;
  grid-template-columns: 110px 1fr;
  border: 1px solid var(--line);
}
.sk {
  background: #f3f6fc;
  padding: 8px 10px;
  font-weight: 600;
  font-size: 13px;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
}
.sv {
  padding: 6px 10px;
  border-bottom: 1px solid var(--line);
  display: flex;
  gap: 8px;
  align-items: center;
}
.sbtn {
  min-width: 80px;
}
.sec {
  margin: 22px 0 8px;
  color: var(--navy);
}
.reject-box {
  margin-top: 12px;
  border: 1px dashed #e0a5a5;
  border-radius: 8px;
  padding: 10px 12px;
  background: #fffafa;
}
@media (max-width: 800px) { .search { flex-direction: column; } }
.excel-bar { margin-bottom: 8px; }
</style>
