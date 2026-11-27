<template>
  <Modal title="반품 신청" width="560px" @close="$emit('close')">
    <!-- 1. 반품할 상품 고르기 (부분반품). 이미 반품했거나 반품불가된 상품은 고를 수 없음 -->
    <div class="muted" style="font-size:13px;margin-bottom:6px">반품할 상품을 선택하세요.</div>
    <div class="items">
      <label v-for="it in order.items" :key="it.itemId" class="item" :class="{ dis: it.itemStatus !== 'NORMAL' }">
        <input v-model="picked" type="checkbox" :value="it.itemId" :disabled="it.itemStatus !== 'NORMAL'" />
        <span style="flex:1">{{ it.productName }} <span class="muted">({{ it.qty }}개)</span></span>
        <span v-if="it.itemStatus !== 'NORMAL'" class="badge gray">{{ itemNames[it.itemStatus] }}</span>
        <b v-else>{{ won(it.price * it.qty) }}</b>
      </label>
    </div>

    <select v-model="reason" style="margin-top:12px">
      <option value="">반품사유 선택</option>
      <option v-for="(n, k) in reasons" :key="k" :value="k">{{ n }}</option>
    </select>

    <textarea v-model="content" rows="5" maxlength="2000" :disabled="isChangeMind" style="margin-top:10px"
              :placeholder="isChangeMind ? '단순변심은 내용을 입력하지 않습니다.' : '반품 사유를 자세히 적어주세요. (필수)'"></textarea>

    <div class="upload-box" :class="{ dis: isChangeMind }">
      <div class="claim-imgs" style="flex:1">
        <div v-for="(img, i) in images" :key="img" style="position:relative">
          <img :src="img" alt="첨부 사진" />
          <button class="btn sm danger" style="position:absolute;top:2px;right:2px;padding:0 6px" @click="images.splice(i, 1)">×</button>
        </div>
        <span v-if="!images.length" class="muted" style="font-size:13px;align-self:center">
          {{ isChangeMind ? '단순변심은 사진을 올리지 않습니다.' : '제품 상태를 확인할 수 있는 사진 (필수, 최대 ' + max + '장)' }}</span>
      </div>
      <input ref="file" type="file" accept="image/*" multiple style="display:none" @change="pick" />
      <button class="btn" :disabled="isChangeMind || images.length >= max" @click="$refs.file.click()">업로드</button>
    </div>

    <div class="info-box mt">
      <div>환불 예정 금액 : <b>{{ won(refund) }}</b> <span class="muted">(선택한 상품 금액 합계)</span></div>
      <div>환불계좌 : {{ refundText(me.refundBank, me.refundAccount, me.refundHolder) }}</div>
      <div v-if="isChangeMind" class="err">단순변심 반품은 반품배송비 {{ won(fee) }}을 결제해야 신청됩니다. (이번 신청 1건당 1번)</div>
      <div class="muted">신청 후에는 취소할 수 없습니다. 환불계좌는 신청 당시 계좌로 고정됩니다.
        남은 상품은 배송완료 후 7일 안에 따로 반품할 수 있습니다.</div>
    </div>

    <template slot="footer">
      <button class="btn" @click="$emit('close')">취소</button>
      <button class="btn primary" :disabled="busy" @click="submit">신청</button>
    </template>
  </Modal>
</template>

<script>
import Modal from './Modal.vue';
import { post, upload } from '../api';
import { RETURN_REASONS, ITEM_STATUS, won, refundText } from '../utils/format';

// 주문상세의 [반품] 버튼 → 이 팝업.
//  - 단순변심: 내용/사진 입력 불가 → [신청] 누르면 'change-mind'(고른 상품 id 목록) → 반품배송비 결제 페이지로 이동
//  - 그 외   : 내용 + 사진 필수 → 바로 반품 신청(반품처리중)
export default {
  name: 'ReturnRequestModal',
  components: { Modal },
  props: { order: Object, me: Object, fee: { type: Number, default: 0 } },
  data() {
    return { reasons: RETURN_REASONS, itemNames: ITEM_STATUS, reason: '', content: '', images: [], busy: false, max: 5,
      // 처음에는 반품 가능한 상품을 모두 선택해 둠
      picked: this.order.items.filter(it => it.itemStatus === 'NORMAL').map(it => it.itemId) };
  },
  computed: {
    isChangeMind() { return this.reason === 'CHANGE_MIND'; },
    refund() { return this.order.items.filter(it => this.picked.indexOf(it.itemId) >= 0).reduce((s, it) => s + it.price * it.qty, 0); }
  },
  methods: {
    won, refundText,
    pick(e) {
      const files = Array.prototype.slice.call(e.target.files || []).slice(0, this.max - this.images.length);
      e.target.value = '';
      files.reduce((p, f) => p.then(() => upload(f).then(url => { this.images.push(url); })), Promise.resolve())
        .catch(err => alert(err.message));
    },
    submit() {
      if (!this.picked.length) return alert('반품할 상품을 선택하세요.');
      if (!this.reason) return alert('반품사유를 선택하세요.');
      if (this.isChangeMind) { this.$emit('change-mind', this.picked.slice()); return; }
      if (!this.content.trim()) return alert('반품 내용을 입력해야 합니다.');
      if (!this.images.length) return alert('사진을 1장 이상 업로드해야 합니다.');
      if (!confirm('선택한 상품 ' + this.picked.length + '개를 반품 신청하시겠습니까?')) return;
      this.busy = true;
      post('/orders/' + this.order.orderNo + '/return',
        { itemIds: this.picked, reasonType: this.reason, content: this.content, images: this.images })
        .then(() => { alert('반품이 접수되었습니다.'); this.$emit('done'); })
        .catch(err => { alert(err.message); this.$emit('error'); })
        .then(() => { this.busy = false; });
    }
  }
};
</script>

<style scoped>
.items {
  border: 1px solid var(--line);
  border-radius: 8px;
}
.item {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 10px 12px;
  border-bottom: 1px solid var(--line);
  cursor: pointer;
}
.item:last-child {
  border-bottom: none;
}
.item.dis {
  color: #999;
  cursor: default;
}
.upload-box {
  margin-top: 10px;
  border: 1px solid var(--line);
  border-radius: 8px;
  padding: 10px;
  display: flex;
  gap: 10px;
  align-items: center;
  min-height: 110px;
}
.upload-box.dis {
  background: #f4f4f4;
  opacity: .7;
}
textarea:disabled {
  background: #f4f4f4;
}
</style>
