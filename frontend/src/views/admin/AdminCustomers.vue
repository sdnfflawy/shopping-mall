<template>
  <div>
    <h2 class="title">고객정보 조회</h2>
    <div class="filter">
      <span>등록일</span><input v-model="q.from" type="date" /> ~ <input v-model="q.to" type="date" />
      <select v-model="q.qtype"><option value="id">아이디</option><option value="name">이름</option><option value="phone">휴대전화</option></select>
      <input v-model.trim="q.q" type="text" :placeholder="q.qtype === 'phone' ? '전화번호 전체 (- 없이 입력 가능)' : '검색어'" @keyup.enter="load(1)" />
      <button class="btn primary" @click="load(1)">검색</button><button class="btn" @click="reset">초기화</button>
    </div>
    <div class="gap excel-bar">
      <span class="spacer"></span>
      <button class="btn sm" @click="excel(false)">검색결과 엑셀 다운로드</button>
      <button class="btn sm" @click="excel(true)">전체 엑셀 다운로드</button>
    </div>
    <table class="tbl">
      <thead><tr><th>등록일</th><th>이름</th><th>아이디</th><th>휴대전화</th><th>상태</th><th></th></tr></thead>
      <tbody>
        <tr v-for="m in page.list" :key="m.memberId">
          <td>{{ m.regDt.slice(0, 10) }}</td>
          <td><a class="link" @click="open(m.memberId)">{{ m.name }}</a></td><td><a class="link" @click="open(m.memberId)">{{ m.memberId }}</a></td>
          <td>{{ m.phone }}</td>
          <td><span class="badge" :class="m.status === 'ACTIVE' ? 'green' : 'gray'">{{ m.status === 'ACTIVE' ? '정상' : '탈퇴' }}</span></td>
          <td><button class="btn sm danger" @click="remove(m)">삭제</button></td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="6" class="empty">조회된 고객이 없습니다.</td></tr>
      </tbody>
    </table>
    <div class="paging-row">
      <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
      <select v-model.number="size" class="size-select" @change="load(1)">
        <option v-for="n in sizes" :key="n" :value="n">{{ n }}개씩 보기</option>
      </select>
    </div>

    <Modal v-if="m" title="고객 상세 정보" width="560px" @close="m = null">
      <div class="kv"><div class="k">아이디</div><div>{{ m.memberId }}</div><div class="k">이름</div><div>{{ m.name }}</div>
        <div class="k">주소</div><div>({{ m.zip }}) {{ m.addr }} {{ m.addrDetail }}</div>
        <div class="k">휴대전화</div><div>{{ m.phone }} ( {{ carrier(m.carrier) }} )</div><div class="k">이메일</div><div>{{ m.email || '-' }}</div>
        <div class="k">환불계좌</div><div>{{ refundText(m.refundBank, m.refundAccount, m.refundHolder) }}</div>
        <div class="k">가입일</div><div>{{ m.regDt }}</div><div class="k" v-if="m.withdrawDt">탈퇴일</div><div v-if="m.withdrawDt">{{ m.withdrawDt }}</div></div>
      <template slot="footer"><button class="btn" @click="m = null">닫기</button></template>
    </Modal>
  </div>
</template>

<script>
import Modal from '../../components/Modal.vue';
import Paging from '../../components/Paging.vue';
import { get, post } from '../../api';
import { carrierName, refundText } from '../../utils/format';
import { downloadExcel } from '../../utils/excel';

export default {
  name: 'AdminCustomers',
  components: { Modal, Paging },
  data() {
    return { q: { from: '', to: '', qtype: 'id', q: '' }, size: 10, sizes: [10, 20, 30, 50],
      page: { list: [], page: 1, size: 10, total: 0 }, m: null, lastQ: {} };
  },
  created() { this.load(1); },
  methods: {
    carrier: carrierName, refundText,
    load(p) {
      if (this.q.from && this.q.to && this.q.from > this.q.to) { alert('등록일 시작일이 종료일보다 늦습니다.'); return; }
      this.lastQ = Object.assign({}, this.q);   // 엑셀 '검색결과'는 마지막으로 검색한 조건 기준
      get('/admin/customers', Object.assign({ page: p, size: this.size }, this.q)).then(d => { this.page = d; }).catch(e => alert(e.message));
    },
    /** 엑셀 다운로드. all=true 면 검색 조건 없이 전체 고객 (삭제한 고객 제외) */
    excel(all) {
      get('/admin/excel/customers', all ? {} : this.lastQ).then(list => {
        if (!list.length) return alert('다운로드할 고객이 없습니다.');
        downloadExcel(all ? '전체고객목록' : '고객목록', [
          { title: '등록일', width: 12, value: m => (m.regDt || '').slice(0, 10) },
          { title: '이름', width: 12, value: m => m.name },
          { title: '아이디', width: 16, value: m => m.memberId },
          { title: '휴대전화', width: 16, value: m => m.phone },
          { title: '상태', width: 8, value: m => (m.status === 'ACTIVE' ? '정상' : '탈퇴') }
        ], list);
      }).catch(e => alert(e.message));
    },
    reset() { this.q = { from: '', to: '', qtype: 'id', q: '' }; this.load(1); },
    open(id) { get('/admin/customers/' + id).then(d => { this.m = d; }).catch(e => alert(e.message)); },
    remove(m) {
      if (!confirm(m.name + '(' + m.memberId + ') 고객을 삭제하시겠습니까?\n삭제한 고객은 목록에서 사라집니다. (주문 이력은 보존됩니다)')) return;
      post('/admin/customers/' + m.memberId + '/delete').then(() => this.load(this.page.page)).catch(e => alert(e.message));
    }
  }
};
</script>

<style scoped>
/* 페이지 번호 오른편에 'N개씩 보기' 드롭다운 */
.paging-row { display: flex; justify-content: center; align-items: center; gap: 12px; margin-top: 20px; }
.paging-row .paging { margin: 0; }
.size-select { width: auto; }
.excel-bar { margin-bottom: 8px; }
</style>
