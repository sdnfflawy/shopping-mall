<template>
  <div class="wrap">
    <div class="gap" style="margin-bottom:14px"><h2 class="title" style="margin:0">문의사항</h2><span class="spacer"></span><button class="btn primary" @click="write">글쓰기</button></div>
    <table class="tbl">
      <thead><tr><th style="width:70px">순번</th><th class="left">제목</th><th style="width:130px">작성자</th><th style="width:120px">작성일</th><th style="width:90px">답변</th></tr></thead>
      <tbody>
        <tr v-for="q in page.list" :key="q.inquiryId" class="click" @click="open(q)">
          <td>{{ q.seqNo }}</td><td class="left">{{ q.title }} <span v-if="q.mine" class="badge blue">내 글</span></td>
          <td>{{ q.memberId }}</td><td>{{ day(q.regDt) }}</td>
          <td><span class="badge" :class="q.answeredYn === 'Y' ? 'green' : 'gray'">{{ q.answeredYn === 'Y' ? '답변완료' : '미답변' }}</span></td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="5" class="empty">등록된 문의가 없습니다.</td></tr>
      </tbody>
    </table>
    <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />

    <Modal v-if="view" title="문의사항" width="560px" @close="view = null">
      <h3 style="margin-top:0">{{ view.title }}</h3>
      <div class="muted" style="margin-bottom:14px">{{ view.memberId }} &nbsp; {{ view.regDt }}</div>
      <div class="pre">{{ view.content }}</div>
      <div v-if="view.answer" class="ans"><b>⤷ 관리자</b> <span class="muted">{{ view.answerDt }}</span><div class="pre">{{ view.answer }}</div></div>
      <template slot="footer"><button class="btn primary" @click="edit(view)">수정</button><button class="btn" @click="view = null">닫기</button></template>
    </Modal>

    <Modal v-if="form" :title="form.inquiryId ? '문의사항 수정' : '문의사항 작성'" width="560px" @close="form = null">
      <div class="form-row"><label class="lb">제목</label><div class="ctl"><input v-model.trim="form.title" type="text" maxlength="200" /></div></div>
      <div class="form-row"><label class="lb">내용</label><div class="ctl"><textarea v-model="form.content" rows="8" maxlength="5000"></textarea></div></div>
      <template slot="footer"><button class="btn primary" @click="save">{{ form.inquiryId ? '수정' : '저장' }}</button><button class="btn" @click="form = null">취소</button></template>
    </Modal>
  </div>
</template>

<script>
import Modal from '../../components/Modal.vue';
import Paging from '../../components/Paging.vue';
import { auth } from '../../store/auth';
import { get, post, put } from '../../api';
import { day } from '../../utils/format';

export default {
  name: 'Inquiry',
  components: { Modal, Paging },
  data() { return { page: { list: [], page: 1, size: 10, total: 0 }, view: null, form: null }; },
  created() { this.load(1); },
  methods: {
    day,
    load(p) { get('/inquiries', { page: p, size: 10 }).then(d => { this.page = d; }).catch(e => alert(e.message)); },
    needLogin() {
      if (auth.user) return false;
      if (confirm('로그인이 필요합니다. 로그인 페이지로 이동할까요?')) this.$router.push({ path: '/login', query: { redirect: '/inquiry' } });
      return true;
    },
    write() { if (!this.needLogin()) this.form = { title: '', content: '' }; },
    open(q) {
      if (!q.mine) { alert('본인이 작성한 문의만 조회할 수 있습니다.'); return; }
      get('/inquiries/' + q.inquiryId).then(d => { this.view = d; }).catch(e => alert(e.message));
    },
    edit(v) { this.form = { inquiryId: v.inquiryId, title: v.title, content: v.content }; this.view = null; },
    save() {
      const f = this.form;
      if (!f.title) return alert('제목을 입력하세요.');
      if (!f.content.trim()) return alert('내용을 입력하세요.');
      const req = f.inquiryId ? put('/inquiries/' + f.inquiryId, f) : post('/inquiries', f);
      req.then(() => { alert(f.inquiryId ? '수정되었습니다.' : '문의가 등록되었습니다.'); this.form = null; this.load(f.inquiryId ? this.page.page : 1); })
        .catch(e => alert(e.message));
    }
  }
};
</script>

<style scoped>
.ans {
  margin-top: 18px;
  padding: 14px;
  background: #f3f6fc;
  border-radius: 8px;
}
</style>