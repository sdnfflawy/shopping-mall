<template>
  <div>
    <div class="gap" style="margin-bottom:14px"><h2 class="title" style="margin:0">상품 목록</h2><span class="spacer"></span><button class="btn primary" @click="openNew">상품등록</button></div>
    <div class="card" style="padding:12px 18px">
      <a class="link" @click="setStatus('')">전체 {{ counts.total }}건</a> &nbsp;|&nbsp;
      <a class="link" @click="setStatus('ON')">판매함 {{ counts.on }}건</a> &nbsp;|&nbsp;
      <a class="link" @click="setStatus('SOLDOUT')">판매안함 {{ counts.soldout }}건</a> &nbsp;|&nbsp;
      <a class="link" @click="setStatus('HIDDEN')">진열안함 {{ counts.hidden }}건</a>
      <span v-if="q.status" class="badge blue" style="margin-left:10px">{{ names[q.status] }} 상품만 보는 중</span>
    </div>
    <div class="filter">
      <span>상품등록일</span><input v-model="q.from" type="date" /> ~ <input v-model="q.to" type="date" />
      <select v-model="q.qtype"><option value="name">상품명</option><option value="code">상품코드</option></select>
      <input v-model.trim="q.q" type="text" placeholder="검색어" @keyup.enter="load(1)" />
      <button class="btn primary" @click="load(1)">검색</button><button class="btn" @click="reset">초기화</button>
    </div>
    <div class="gap excel-bar">
      <span class="spacer"></span>
      <button class="btn sm" @click="excel(false)">검색결과 엑셀 다운로드</button>
      <button class="btn sm" @click="excel(true)">전체 엑셀 다운로드</button>
    </div>
    <table class="tbl">
      <thead><tr><th style="width:40px"><input type="checkbox" :checked="allChecked" @change="toggleAll($event.target.checked)" /></th><th>상품코드</th><th class="left">상품명</th><th>판매가</th><th>상품 상태</th><th>등록일</th></tr></thead>
      <tbody>
        <tr v-for="p in page.list" :key="p.productId">
          <td><input v-model="sel" type="checkbox" :value="p.productId" /></td><td>{{ p.productCode }}</td>
          <td class="left"><a class="link" @click="openEdit(p.productId)">{{ p.name }}</a></td><td>{{ num(p.price) }}</td>
          <td><span class="badge" :class="{ green: p.status === 'ON', orange: p.status === 'SOLDOUT', gray: p.status === 'HIDDEN' }">{{ names[p.status] }}</span></td><td>{{ p.regDt.slice(0, 10) }}</td>
        </tr>
        <tr v-if="!page.list.length"><td colspan="6" class="empty">조회된 상품이 없습니다.</td></tr>
      </tbody>
    </table>
    <div class="gap mt">
      <button class="btn" @click="bulk('ON')">판매함</button><button class="btn" @click="bulk('SOLDOUT')">판매안함</button>
      <button class="btn" @click="bulk('HIDDEN')">진열안함</button><button class="btn danger" @click="remove">삭제</button>
    </div>
    <div class="paging-row">
      <Paging :page="page.page" :size="page.size" :total="page.total" @change="load" />
      <select v-model.number="size" class="size-select" @change="load(1)">
        <option v-for="n in sizes" :key="n" :value="n">{{ n }}개씩 보기</option>
      </select>
    </div>

    <Modal v-if="f" :title="f.productId ? '상품상세정보' : '상품등록'" width="720px" @close="f = null">
      <div class="form-row"><label class="lb">상품명</label><div class="ctl"><input v-model.trim="f.name" type="text" maxlength="200" /></div></div>
      <div class="form-row"><label class="lb">상품코드</label><div class="ctl"><input :value="f.productCode || '(저장하면 자동 부여)'" type="text" disabled /></div></div>
      <div class="form-row"><label class="lb">상품 상태</label><div class="ctl"><select v-model="f.status"><option v-for="(n, k) in names" :key="k" :value="k">{{ n }}</option></select></div></div>
      <div class="form-row"><label class="lb">상품등록일</label><div class="ctl"><input :value="f.regDt || '(자동 입력)'" type="text" disabled /></div></div>
      <div class="form-row"><label class="lb">소비자가</label><div class="ctl"><input v-model.number="f.consumerPrice" type="number" min="0" /></div></div>
      <div class="form-row"><label class="lb">판매가</label><div class="ctl"><input v-model.number="f.price" type="number" min="0" /></div></div>
      <div class="form-row"><label class="lb">상품이미지</label>
        <div class="ctl">
          <div class="tip">이미지는 <b>정사각형(600×600px)</b> 칸에 표시됩니다. <b>권장 크기 600×600px</b>.<br />
            가로나 세로가 긴 이미지는 <b>잘리지 않고 전체가 보이도록</b> 축소되며, 남는 공간은 점무늬로 채워집니다. (jpg/png/gif/webp, 5MB 이하)</div>
          <div class="gap"><input ref="img" type="file" accept="image/*" style="display:none" @change="pickMain" />
            <button class="btn sm" @click="$refs.img.click()">파일올리기</button><button v-if="f.imagePath" class="btn sm danger" @click="f.imagePath = ''; imgNote = ''">삭제</button>
            <span class="muted" style="font-size:12px">{{ imgNote }}</span></div>
          <Thumb :src="f.imagePath" text="미리보기 (600×600)" style="width:180px" /></div></div>
      <div class="form-row"><label class="lb">상품 상세설명</label>
        <div class="ctl"><textarea v-model="f.description" rows="9" placeholder="HTML 로 작성할 수 있습니다. 예) <p>설명</p>"></textarea>
          <div class="gap"><input ref="dimg" type="file" accept="image/*" style="display:none" @change="pickDesc" />
            <button class="btn sm" @click="$refs.dimg.click()">상세 이미지 추가</button><span class="muted">업로드하면 설명 끝에 이미지 태그가 추가됩니다.</span></div></div></div>
      <template slot="footer"><button class="btn primary" @click="save">저장</button><button class="btn" @click="f = null">취소</button></template>
    </Modal>
  </div>
</template>

<script>
import Modal from '../../components/Modal.vue';
import Paging from '../../components/Paging.vue';
import Thumb from '../../components/Thumb.vue';
import { get, post, put, upload } from '../../api';
import { PRODUCT_STATUS, num } from '../../utils/format';
import { downloadExcel } from '../../utils/excel';
import { readSize, productNote } from '../../utils/imageInfo';

export default {
  name: 'AdminProducts',
  components: { Modal, Paging, Thumb },
  data() {
    return { q: { from: '', to: '', qtype: 'name', q: '', status: this.$route.query.status || '' }, counts: { total: 0, on: 0, soldout: 0, hidden: 0 },
      size: 10, sizes: [10, 20, 30, 50], page: { list: [], page: 1, size: 10, total: 0 }, names: PRODUCT_STATUS, sel: [], f: null, imgNote: '', lastQ: {} };
  },
  computed: { allChecked() { return this.page.list.length > 0 && this.sel.length === this.page.list.length; } },
  created() { this.load(1); },
  methods: {
    num,
    load(p) {
      this.lastQ = Object.assign({}, this.q);   // 엑셀 '검색결과'는 마지막으로 검색한 조건 기준
      get('/admin/products', Object.assign({ page: p, size: this.size }, this.q)).then(d => { this.counts = d.counts; this.page = d.page; this.sel = []; }).catch(e => alert(e.message));
    },
    /** 엑셀 다운로드. all=true 면 검색 조건 없이 전체 상품 (삭제한 상품 제외) */
    excel(all) {
      get('/admin/excel/products', all ? {} : this.lastQ).then(list => {
        if (!list.length) return alert('다운로드할 상품이 없습니다.');
        downloadExcel(all ? '전체상품목록' : '상품목록', [
          { title: '상품코드', width: 16, value: p => p.productCode },
          { title: '상품명', width: 40, value: p => p.name },
          { title: '판매가', width: 12, number: true, value: p => p.price },
          { title: '상품 상태', width: 12, value: p => this.names[p.status] || p.status },
          { title: '등록일', width: 12, value: p => (p.regDt || '').slice(0, 10) }
        ], list);
      }).catch(e => alert(e.message));
    },
    setStatus(s) { this.q.status = s; this.load(1); },
    reset() { this.q = { from: '', to: '', qtype: 'name', q: '', status: '' }; this.load(1); },
    toggleAll(on) { this.sel = on ? this.page.list.map(p => p.productId) : []; },
    openNew() { this.imgNote = ''; this.f = { name: '', status: 'ON', consumerPrice: 0, price: 0, imagePath: '', description: '' }; },
    openEdit(id) { this.imgNote = ''; get('/admin/products/' + id).then(p => { this.f = Object.assign({}, p, { imagePath: p.imagePath || '', description: p.description || '' }); }).catch(e => alert(e.message)); },
    pickMain(e) {
      const file = e.target.files[0]; e.target.value = '';
      if (!file) return;
      readSize(file).then(sz => { this.imgNote = productNote(sz); });
      upload(file).then(u => { this.f.imagePath = u; }).catch(err => alert(err.message));
    },
    pickDesc(e) {
      const file = e.target.files[0]; e.target.value = '';
      if (file) upload(file).then(u => { this.f.description = (this.f.description || '') + '\n<p><img src="' + u + '" alt="" /></p>'; }).catch(err => alert(err.message));
    },
    save() {
      const f = this.f;
      if (!f.name) return alert('상품명을 입력하세요.');
      if (!Number.isInteger(f.consumerPrice) || f.consumerPrice < 0 || f.consumerPrice > 2000000000) return alert('소비자가는 0원 이상의 정수로 입력하세요.');
      if (!Number.isInteger(f.price) || f.price < 0 || f.price > 2000000000) return alert('판매가는 0원 이상의 정수로 입력하세요.');
      const req = f.productId ? put('/admin/products/' + f.productId, f) : post('/admin/products', f);
      req.then(() => { alert('저장되었습니다.'); this.f = null; this.load(this.page.page); }).catch(e => alert(e.message));
    },
    bulk(status) {
      if (!this.sel.length) return alert('상품을 선택하세요.');
      post('/admin/products/status', { ids: this.sel, status }).then(() => this.load(this.page.page)).catch(e => alert(e.message));
    },
    remove() {
      if (!this.sel.length) return alert('상품을 선택하세요.');
      if (!confirm('선택한 상품 ' + this.sel.length + '개를 삭제하시겠습니까?\n삭제한 상품은 쇼핑몰과 관리자 목록에서 사라집니다.')) return;
      post('/admin/products/delete', { ids: this.sel }).then(() => this.load(1)).catch(e => alert(e.message));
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
