<template>
  <div>
    <h2 class="title">문의사항</h2>
    <table class="tbl">
      <thead><tr><th style="width:70px">순번</th><th class="left">제목</th><th style="width:130px">작성자</th><th style="width:120px">작성일</th><th style="width:100px">답변상태</th></tr></thead>
      <tbody>
        <tr v-for="q in page.list" :key="q.inquiryId" class="click" @click="open(q.inquiryId)">
          <td>{{ q.seqNo }}</td><td class="left">{{ q.title }}</td><td>{{ q.memberId }}</td><td>{{ q.regDt.slice(0, 10) }}</td>
          <td><span class="badge" :class="q.answeredYn === 'Y' ? 'green' : 'red'">{{ q.answeredYn === 'Y' ? '답변완료' : '미답변' }}</span></td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="5" class="empty">등록된 문의가 없습니다.</td></tr>
      </tbody>
    </table>
    <div class="paging-row">
      <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
      <select v-model.number="size" class="size-select" @change="load(1)">
        <option v-for="n in sizes" :key="n" :value="n">{{ n }}개씩 보기</option>
      </select>
    </div>

    <Modal v-if="q" title="문의사항 답변" width="620px" @close="q = null">
      <div class="gap" style="justify-content:space-between"><b>{{ q.title }}</b><span class="muted">작성자 : {{ q.memberId }}</span></div>
      <p class="pre" style="background:#f3f6fc;padding:12px;border-radius:8px">{{ q.content }}</p>
      <label class="muted">답변</label>
      <textarea v-model="answer" rows="6" maxlength="5000" placeholder="답변을 입력하세요."></textarea>
      <template slot="footer"><button class="btn primary" @click="save">작성</button><button class="btn" @click="q = null">취소</button></template>
    </Modal>
  </div>
</template>

<script>
import Modal from '../../components/Modal.vue';
import Paging from '../../components/Paging.vue';
import { get, post } from '../../api';

export default {
  name: 'AdminInquiries',
  components: { Modal, Paging },
  data() { return { size: 10, sizes: [10, 20, 30, 50], page: { list: [], page: 1, size: 10, total: 0 }, q: null, answer: '' }; },
  created() { this.load(1); },
  methods: {
    load(p) { get('/admin/inquiries', { page: p, size: this.size }).then(d => { this.page = d; }).catch(e => alert(e.message)); },
    open(id) { get('/admin/inquiries/' + id).then(d => { this.q = d; this.answer = d.answer || ''; }).catch(e => alert(e.message)); },
    save() {
      if (!this.answer.trim()) return alert('답변을 입력하세요.');
      post('/admin/inquiries/' + this.q.inquiryId + '/answer', { answer: this.answer })
        .then(() => { alert('답변이 등록되었습니다.'); this.q = null; this.load(this.page.page); }).catch(e => alert(e.message));
    }
  }
};
</script>

<style scoped>
/* 페이지 번호 오른편에 'N개씩 보기' 드롭다운 */
.paging-row { display: flex; justify-content: center; align-items: center; gap: 12px; margin-top: 20px; }
.paging-row .paging { margin: 0; }
.size-select { width: auto; }
</style>
