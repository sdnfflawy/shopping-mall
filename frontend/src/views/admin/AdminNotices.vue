<template>
  <div>
    <div class="gap" style="margin-bottom:14px"><h2 class="title" style="margin:0">공지사항 게시판</h2><span class="spacer"></span><button class="btn primary" @click="f = { title: '', content: '' }">글쓰기</button></div>
    <table class="tbl">
      <thead><tr><th style="width:40px"><input type="checkbox" :checked="page.list.length > 0 && sel.length === page.list.length" @change="sel = $event.target.checked ? page.list.map(n => n.noticeId) : []" /></th>
        <th style="width:80px">No</th><th class="left">제목</th><th style="width:150px">작성시간</th></tr></thead>
      <tbody>
        <tr v-for="n in page.list" :key="n.noticeId">
          <td><input v-model="sel" type="checkbox" :value="n.noticeId" /></td>
          <td><span v-if="n.featuredYn === 'Y'" class="badge blue">대표</span><span v-else>{{ n.seqNo }}</span></td>
          <td class="left"><a class="link" @click="open(n.noticeId)">{{ n.title }}</a></td><td>{{ n.regDt.slice(0, 10) }}</td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="4" class="empty">등록된 공지사항이 없습니다.</td></tr>
      </tbody>
    </table>
    <div class="gap mt"><button class="btn" @click="featured">대표 게시글로 설정</button><button class="btn danger" @click="remove">삭제</button></div>
    <div class="paging-row">
      <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
      <select v-model.number="size" class="size-select" @change="load(1)">
        <option v-for="n in sizes" :key="n" :value="n">{{ n }}개씩 보기</option>
      </select>
    </div>

    <Modal v-if="f" :title="f.noticeId ? '공지사항 수정' : '공지사항 작성'" width="640px" @close="f = null">
      <div class="form-row"><label class="lb">제목</label><div class="ctl"><input v-model.trim="f.title" type="text" maxlength="200" /></div></div>
      <div class="form-row"><label class="lb">내용</label><div class="ctl"><textarea v-model="f.content" rows="12"></textarea></div></div>
      <template slot="footer"><button class="btn primary" @click="save">저장</button><button class="btn" @click="f = null">취소</button></template>
    </Modal>
  </div>
</template>

<script>
import Modal from '../../components/Modal.vue';
import Paging from '../../components/Paging.vue';
import { get, post, put } from '../../api';

export default {
  name: 'AdminNotices',
  components: { Modal, Paging },
  data() { return { size: 10, sizes: [10, 20, 30, 50], page: { list: [], page: 1, size: 10, total: 0 }, sel: [], f: null }; },
  created() { this.load(1); },
  methods: {
    load(p) { get('/admin/notices', { page: p, size: this.size }).then(d => { this.page = d; this.sel = []; }).catch(e => alert(e.message)); },
    open(id) { get('/admin/notices/' + id).then(n => { this.f = { noticeId: n.noticeId, title: n.title, content: n.content }; }).catch(e => alert(e.message)); },
    save() {
      const f = this.f;
      if (!f.title) return alert('제목을 입력하세요.');
      if (!f.content || !f.content.trim()) return alert('내용을 입력하세요.');
      const req = f.noticeId ? put('/admin/notices/' + f.noticeId, f) : post('/admin/notices', f);
      req.then(() => { alert('저장되었습니다.'); this.f = null; this.load(this.page.page); }).catch(e => alert(e.message));
    },
    featured() {
      if (this.sel.length !== 1) return alert('대표로 설정할 게시글을 1개만 선택하세요.');
      post('/admin/notices/' + this.sel[0] + '/featured').then(() => this.load(1)).catch(e => alert(e.message));
    },
    remove() {
      if (!this.sel.length) return alert('삭제할 게시글을 선택하세요.');
      if (!confirm('선택한 게시글 ' + this.sel.length + '개를 삭제하시겠습니까?')) return;
      post('/admin/notices/delete', { ids: this.sel }).then(() => this.load(1)).catch(e => alert(e.message));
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
